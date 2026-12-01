package com.academy.manager.ui.screens.studentdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.AttendanceRecord
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.data.entity.Student
import com.academy.manager.data.entity.StudentService
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.data.entity.UserRole
import com.academy.manager.data.repository.ChargeWithStatus
import com.academy.manager.di.AppContainer
import com.academy.manager.session.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentDetailViewModel(private val container: AppContainer, private val studentId: Long) : ViewModel() {

    val student: StateFlow<Student?> = container.studentRepository.observeById(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val outstandingBalance: StateFlow<Long> = container.ledgerRepository.observeOutstandingBalance(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val charges: StateFlow<List<ChargeWithStatus>> = container.ledgerRepository.observeChargesWithStatus(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = container.ledgerRepository.observePayments(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reversedPaymentIds: StateFlow<Set<Long>> = container.ledgerRepository.observeReversedPaymentIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val services: StateFlow<List<StudentService>> = container.studentRepository.observeServices(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val promises: StateFlow<List<PromiseToPay>> = container.promiseRepository.observeForStudent(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<AttendanceRecord>> = container.attendanceRepository.observeForStudent(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = container.database.auditLogDao().observeForStudent(studentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearMessage() { _actionMessage.value = null }

    fun reversePayment(paymentId: Long, reason: String, session: Session?) {
        if (session == null) return
        viewModelScope.launch {
            container.ledgerRepository.reversePayment(paymentId, studentId, reason, session.userId, session.role)
            _actionMessage.value = "Payment reversed."
        }
    }

    fun applyAdjustment(amountPaise: Long, reason: String, session: Session?) {
        if (session == null) return
        viewModelScope.launch {
            container.ledgerRepository.applyAdjustment(studentId, amountPaise, reason, session.userId, session.role)
            _actionMessage.value = "Discount applied."
        }
    }

    fun logPromise(note: String, promisedDateEpochDay: Long, session: Session?) {
        if (session == null) return
        viewModelScope.launch {
            container.promiseRepository.addPromise(studentId, note, promisedDateEpochDay, session.userId)
            _actionMessage.value = "Promise to pay logged."
        }
    }

    fun changeStatus(newStatus: StudentStatus, session: Session?) {
        val current = student.value ?: return
        if (session == null) return
        viewModelScope.launch {
            container.studentRepository.updateStatus(current, newStatus, session.userId, session.role)
        }
    }
}
