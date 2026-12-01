package com.academy.manager.ui.screens.duefollowup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.data.repository.OverdueStudentRow
import com.academy.manager.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DueFollowUpViewModel(private val container: AppContainer) : ViewModel() {

    private val _overdue = MutableStateFlow<List<OverdueStudentRow>>(emptyList())
    val overdue: StateFlow<List<OverdueStudentRow>> = _overdue.asStateFlow()

    val openPromises: StateFlow<List<PromiseToPay>> = container.promiseRepository.observeAllOpen()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _overdue.value = container.reportsRepository.overdueList()
        }
    }

    fun resolvePromise(promise: PromiseToPay) {
        viewModelScope.launch { container.promiseRepository.markResolved(promise) }
    }
}
