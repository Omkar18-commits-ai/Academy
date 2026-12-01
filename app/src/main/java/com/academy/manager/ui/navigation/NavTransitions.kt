package com.academy.manager.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

/** One shared set of slide+fade transitions applied to every route, so navigating through
 *  the app feels like one consistent, polished motion system rather than ad hoc per-screen
 *  animations. */
object NavTransitions {
    private const val DURATION = 320

    val enter: AnimatedContentTransitionScope<*>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = tween(DURATION), initialOffsetX = { it / 4 }) +
            fadeIn(animationSpec = tween(DURATION))
    }

    val exit: AnimatedContentTransitionScope<*>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = tween(DURATION), targetOffsetX = { -it / 4 }) +
            fadeOut(animationSpec = tween(DURATION))
    }

    val popEnter: AnimatedContentTransitionScope<*>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = tween(DURATION), initialOffsetX = { -it / 4 }) +
            fadeIn(animationSpec = tween(DURATION))
    }

    val popExit: AnimatedContentTransitionScope<*>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = tween(DURATION), targetOffsetX = { it / 4 }) +
            fadeOut(animationSpec = tween(DURATION))
    }
}
