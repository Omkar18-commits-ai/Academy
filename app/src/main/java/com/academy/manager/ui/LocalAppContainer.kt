package com.academy.manager.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.academy.manager.di.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided — wrap content in CompositionLocalProvider from MainActivity")
}
