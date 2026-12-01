package com.academy.manager.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.User
import com.academy.manager.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LoginViewModel(private val container: AppContainer) : ViewModel() {

    val demoUsers: StateFlow<List<User>> = container.database.userDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun logIn(user: User, onDone: () -> Unit) {
        viewModelScope.launch {
            container.sessionManager.logIn(user.id, user.displayName, user.role)
            onDone()
        }
    }
}
