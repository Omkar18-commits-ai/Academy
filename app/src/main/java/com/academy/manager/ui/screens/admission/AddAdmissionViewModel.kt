package com.academy.manager.ui.screens.admission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.PlanType
import com.academy.manager.data.entity.ServiceType
import com.academy.manager.di.AppContainer
import com.academy.manager.session.Session
import com.academy.manager.util.Money
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdmissionFormState(
    val step: Int = 0,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val address: String = "",
    val course: String = "NDA Foundation",
    val batch: String = "",
    val totalFeeRupees: String = "90000",
    val planType: PlanType = PlanType.FOUR_PART,
    val customInstalmentCount: Int = 2,
    val selectedServices: Set<ServiceType> = emptySet(),
    val submitting: Boolean = false,
    val createdStudentId: Long? = null,
    val error: String? = null
)

class AddAdmissionViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(AdmissionFormState())
    val state: StateFlow<AdmissionFormState> = _state.asStateFlow()

    val courses = com.academy.manager.data.seed.NameData.courses

    fun update(transform: (AdmissionFormState) -> AdmissionFormState) {
        _state.value = transform(_state.value)
    }

    fun nextStep() {
        val validationError = validateStep(_state.value)
        if (validationError != null) {
            _state.value = _state.value.copy(error = validationError)
            return
        }
        _state.value = _state.value.copy(step = (_state.value.step + 1).coerceAtMost(3), error = null)
    }

    fun previousStep() {
        _state.value = _state.value.copy(step = (_state.value.step - 1).coerceAtLeast(0), error = null)
    }

    private fun validateStep(s: AdmissionFormState): String? = when (s.step) {
        0 -> if (s.name.isBlank() || s.phone.length < 10) "Please enter the student's name and a valid 10-digit phone number." else null
        1 -> {
            val rupees = s.totalFeeRupees.toLongOrNull()
            if (s.batch.isBlank()) "Please enter a batch name." else if (rupees == null || rupees <= 0) "Please enter a valid total fee amount." else null
        }
        else -> null
    }

    fun submit(session: Session?, onSuccess: (Long) -> Unit) {
        val s = _state.value
        val rupees = s.totalFeeRupees.toLongOrNull() ?: return
        if (session == null) return
        _state.value = s.copy(submitting = true, error = null)
        viewModelScope.launch {
            val services = s.selectedServices.map { type ->
                val monthly = when (type) {
                    ServiceType.FOOD -> 3500L
                    ServiceType.HOSTEL -> 6000L
                    ServiceType.TRANSPORT -> 1800L
                }
                type to Money.rupeesToPaise(monthly)
            }
            val studentId = container.studentRepository.createAdmission(
                name = s.name,
                course = s.course,
                batch = s.batch,
                phone = s.phone,
                email = s.email.ifBlank { "${s.name.lowercase().replace(" ", ".")}@example.com" },
                guardianName = s.guardianName.ifBlank { "Guardian of ${s.name}" },
                guardianPhone = s.guardianPhone.ifBlank { s.phone },
                address = s.address,
                totalFeePaise = Money.rupeesToPaise(rupees),
                planType = s.planType,
                customInstalmentCount = s.customInstalmentCount,
                services = services,
                createdByUserId = session.userId,
                createdByRole = session.role
            )
            _state.value = _state.value.copy(submitting = false, createdStudentId = studentId)
            onSuccess(studentId)
        }
    }
}
