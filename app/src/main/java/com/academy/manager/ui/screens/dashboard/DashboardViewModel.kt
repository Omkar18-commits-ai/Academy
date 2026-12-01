package com.academy.manager.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.di.AppContainer
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalStudents: Int = 0,
    val activeStudents: Int = 0,
    val todaysCollectionsPaise: Long = 0,
    val overdueCount: Int = 0,
    val todaysAttendancePct: Int = 0,
    val loading: Boolean = true
)

class DashboardViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            container.studentRepository.observeAll().combine(container.studentRepository.observeActiveCount()) { all, active ->
                all.size to active
            }.collect { (total, active) ->
                _state.value = _state.value.copy(totalStudents = total, activeStudents = active)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val today = DateUtil.today()
            val payments = container.database.paymentDao().getAll()
            val reversedIds = container.database.reversalDao().getAll().map { it.paymentId }.toSet()
            val todaysCollections = payments
                .filter { it.dateEpochDay == today && it.id !in reversedIds }
                .sumOf { it.amountPaise }
            val overdue = container.reportsRepository.overdueList()
            val attendance = container.reportsRepository.todaysAttendanceSummary()
            _state.value = _state.value.copy(
                todaysCollectionsPaise = todaysCollections,
                overdueCount = overdue.size,
                todaysAttendancePct = attendance.presentPct,
                loading = false
            )
        }
    }
}
