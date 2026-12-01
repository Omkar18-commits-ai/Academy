package com.academy.manager.ui.screens.receipt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.PaymentAllocation
import com.academy.manager.data.entity.Student
import com.academy.manager.di.AppContainer
import com.academy.manager.util.DateUtil
import com.academy.manager.util.Money
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReceiptUiState(
    val payment: Payment? = null,
    val student: Student? = null,
    val allocations: List<PaymentAllocation> = emptyList(),
    val isReversed: Boolean = false
) {
    val shareText: String
        get() {
            if (payment == null || student == null) return ""
            return buildString {
                appendLine("ACADEMY MANAGER - PAYMENT RECEIPT")
                appendLine("--------------------------------")
                appendLine("Receipt #: ${payment.id}")
                appendLine("Date: ${DateUtil.format(payment.dateEpochDay)}")
                appendLine("Student: ${student.name}")
                appendLine("Course/Batch: ${student.course} / ${student.batch}")
                appendLine("Amount: ${Money.format(payment.amountPaise)}")
                appendLine("Mode: ${payment.mode}")
                if (isReversed) appendLine("STATUS: REVERSED / VOIDED")
                if (payment.note.isNotBlank()) appendLine("Note: ${payment.note}")
                appendLine("--------------------------------")
                appendLine("Thank you.")
            }
        }
}

class ReceiptViewModel(private val container: AppContainer, private val paymentId: Long) : ViewModel() {

    private val _state = MutableStateFlow(ReceiptUiState())
    val state: StateFlow<ReceiptUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val payment = container.database.paymentDao().getById(paymentId)
            val student = payment?.let { container.database.studentDao().getById(it.studentId) }
            val allocations = container.ledgerRepository.getAllocationsForPayment(paymentId)
            val reversal = container.ledgerRepository.getReversalForPayment(paymentId)
            _state.value = ReceiptUiState(payment, student, allocations, reversal != null)
        }
    }
}
