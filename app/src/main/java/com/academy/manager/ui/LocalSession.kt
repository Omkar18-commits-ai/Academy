package com.academy.manager.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.academy.manager.session.Session

/** The currently logged-in demo user, made available to every screen without threading it
 *  through every single composable parameter list. Role-gating checks read this. */
val LocalSession = staticCompositionLocalOf<Session?> { null }
