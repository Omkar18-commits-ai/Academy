package com.academy.manager.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry

/** iOS-flavoured motion system, picked per pair of routes:
 *  - Push (default): the new screen slides in full-width from the right while the old one
 *    drifts 30% left and dims — UINavigationController's parallax push.
 *  - Sheet (forms & receipt): the new screen rises from the bottom while the screen behind
 *    shrinks back and dims — the iOS card-sheet presentation.
 *  - Launch (splash/login → app): a soft zoom-and-fade, like an app opening from the home
 *    screen. */
object NavTransitions {
    /** Close to iOS's default navigation curve: fast start, long gentle settle. */
    private val IosEase = CubicBezierEasing(0.2f, 0.9f, 0.1f, 1f)
    private const val PUSH = 480
    private const val SHEET = 520
    private const val LAUNCH = 650

    private val sheetRoutes = setOf(Routes.ADD_ADMISSION, Routes.RECORD_PAYMENT, Routes.RECEIPT)
    private val launchRoutes = setOf(Routes.SPLASH, Routes.LOGIN)

    private val NavBackStackEntry.route get() = destination.route

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.isLaunch() =
        initialState.route in launchRoutes || targetState.route == Routes.LOGIN

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when {
            isLaunch() -> fadeIn(tween(LAUNCH, easing = IosEase)) +
                scaleIn(tween(LAUNCH, easing = IosEase), initialScale = 1.08f)
            targetState.route in sheetRoutes -> slideInVertically(tween(SHEET, easing = IosEase)) { it } +
                fadeIn(tween(SHEET / 2))
            else -> slideInHorizontally(tween(PUSH, easing = IosEase)) { it }
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when {
            isLaunch() -> fadeOut(tween(LAUNCH / 2)) +
                scaleOut(tween(LAUNCH, easing = IosEase), targetScale = 0.92f)
            targetState.route in sheetRoutes -> scaleOut(tween(SHEET, easing = IosEase), targetScale = 0.92f) +
                fadeOut(tween(SHEET, easing = IosEase), targetAlpha = 0.55f)
            else -> slideOutHorizontally(tween(PUSH, easing = IosEase)) { -it * 3 / 10 } +
                fadeOut(tween(PUSH, easing = IosEase), targetAlpha = 0.6f)
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when {
            initialState.route in sheetRoutes -> scaleIn(tween(SHEET, easing = IosEase), initialScale = 0.92f) +
                fadeIn(tween(SHEET, easing = IosEase), initialAlpha = 0.55f)
            else -> slideInHorizontally(tween(PUSH, easing = IosEase)) { -it * 3 / 10 } +
                fadeIn(tween(PUSH, easing = IosEase), initialAlpha = 0.6f)
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when {
            initialState.route in sheetRoutes -> slideOutVertically(tween(SHEET, easing = IosEase)) { it } +
                fadeOut(tween(SHEET, easing = IosEase))
            else -> slideOutHorizontally(tween(PUSH, easing = IosEase)) { it }
        }
    }
}
