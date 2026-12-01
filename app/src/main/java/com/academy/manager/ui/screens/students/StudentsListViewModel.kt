package com.academy.manager.ui.screens.students

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.Student
import com.academy.manager.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class StudentsListViewModel(private val container: AppContainer) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _batchFilter = MutableStateFlow("")
    val batchFilter: StateFlow<String> = _batchFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow("")
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    val batches: StateFlow<List<String>> = container.studentRepository.observeBatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<Student>> = combine(_query, _batchFilter, _statusFilter) { q, b, s -> Triple(q, b, s) }
        .flatMapLatest { (q, b, s) -> container.studentRepository.search(q, b, s) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(value: String) { _query.value = value }
    fun onBatchFilterChange(value: String) { _batchFilter.value = value }
    fun onStatusFilterChange(value: String) { _statusFilter.value = value }
}
