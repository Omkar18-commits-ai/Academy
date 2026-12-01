package com.academy.manager.ui.screens.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.PaymentMode
import com.academy.manager.data.entity.Student
import com.academy.manager.data.repository.ChargeWithStatus
import com.academy.manager.di.AppContainer
import com.academy.manager.session.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecordPaymentUiState(
    val student: Student? = null,
    val outstandingCharges: List<ChargeWithStatus> = emptyList(),
    val amountText: String = "",
    val mode: PaymentMode = PaymentMode.CASH,
    val note: String = "",
    val submitting: Boolean = false,
    val createdPaymentId: Long? = null,
    val error: String? = null
)

/** Allocates a payment across outstanding charges oldest-due-first, so partial payments
 *  always clear the longest-overdue instalments before newer ones — a simple, predictable
 *  rule matching how the original web app's FIFO allocation worked. */
class RecordPaymentViewModel(private val container: AppContainer, private val studentId: Long) : ViewModel() {

    private val _state = MutableStateFlow(RecordPaymentUiState())
    val state: StateFlow<RecordPaymentUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.studentRepository.observeById(studentId).collect { student ->
                _state.value = _state.value.copy(student = student)
            }
        }
        viewModelScope.launch {
            container.ledgerRepository.observeChargesWithStatus(studentId).collect { charges ->
                _state.value = _state.value.copy(outstandingCharges = charges.filter { !it.isFullyPaid })
            }
        }
    }

    fun onAmountChange(value: String) { _state.value = _state.value.copy(amountText = value) }
    fun onModeChange(value: PaymentMode) { _state.value = _state.value.copy(mode = value) }
    fun onNoteChange(value: String) { _state.value = _state.value.copy(note = value) }

    fun submit(session: Session?) {
        val s = _state.value
        val amount = (s.amountText.toDoubleOrNull()?.times(100))?.toLong()
        if (session == null || amount == null || amount <= 0) {
            _state.value = s.copy(error = "Please enter a valid payment amount.")
            return
        }
        _state.value = s.copy(submitting = true, error = null)
        viewModelScope.launch {
            var remaining = amount
            val allocations = mutableListOf<Pair<Long, Long>>()
            for (charge in s.outstandingCharges.sortedBy { it.charge.dueDateEpochDay }) {
                if (remaining <= 0) break
                val take = minOf(remaining, charge.outstandingPaise)
                if (take > 0) {
                    allocations += charge.charge.id to take
                    remaining -= take
                }
            }
            val paymentId = container.ledgerRepository.recordPayment(
                studentId = studentId,
                amountPaise = amount,
                mode = s.mode,
                recordedByUserId = session.userId,
                recordedByRole = session.role,
                note = s.note,
                chargeAllocations = allocations
            )
            _state.value = _state.value.copy(submitting = false, createdPaymentId = paymentId)
        }
    }
}
