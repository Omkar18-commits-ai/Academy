package com.academy.manager.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.repository.AttendanceSummary
import com.academy.manager.data.repository.CollectionPoint
import com.academy.manager.data.repository.OutstandingByBatch
import com.academy.manager.data.repository.OverdueStudentRow
import com.academy.manager.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReportsUiState(
    val collections: List<CollectionPoint> = emptyList(),
    val outstandingByBatch: List<OutstandingByBatch> = emptyList(),
    val overdue: List<OverdueStudentRow> = emptyList(),
    val attendanceSummary: AttendanceSummary = AttendanceSummary(0, 0, 0, 0, 0),
    val loading: Boolean = true
)

class ReportsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ReportsUiState())
    val state: StateFlow<ReportsUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val collections = container.reportsRepository.collectionsOverLast30Days()
            val byBatch = container.reportsRepository.outstandingByBatch()
            val overdue = container.reportsRepository.overdueList()
            val attendance = container.reportsRepository.todaysAttendanceSummary()
            _state.value = ReportsUiState(collections, byBatch, overdue, attendance, loading = false)
        }
    }
}
