package com.academy.manager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.academy.manager.di.AppContainer

/** Tiny helper so every screen's `viewModel(factory = ...)` call reads as one line instead of
 *  repeating the Jetpack `viewModelFactory { initializer { ... } }` boilerplate everywhere. */
inline fun <reified VM : ViewModel> appViewModelFactory(
    container: AppContainer,
    crossinline create: (AppContainer) -> VM
) = viewModelFactory {
    initializer { create(container) }
}
