package com.academy.manager.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.academy.manager.ui.LocalAppContainer
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Branded in-Compose splash shown after the system splash hands off: the app badge springs
 *  in with a soft glow behind it, then the wordmark rises into place, then it routes to Login
 *  or straight to the Dashboard depending on whether a session is remembered. */
@Composable
fun SplashScreen(
    onFinishedLoggedIn: () -> Unit,
    onFinishedLoggedOut: () -> Unit
) {
    val sessionManager = LocalAppContainer.current.sessionManager
    val badge = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val ease = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { badge.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 180f)) }
            launch { glow.animateTo(1f, tween(900, easing = ease)) }
            launch { delay(250); title.animateTo(1f, tween(700, easing = ease)) }
            delay(1200)
        }
        // Read the persisted session directly: LocalSession starts as null until DataStore
        // emits, so capturing it at first composition would always route to Login.
        val session = sessionManager.session.first()
        if (session != null) onFinishedLoggedIn() else onFinishedLoggedOut()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                // Soft colored glow that blooms out behind the badge.
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            val g = glow.value
                            alpha = 0.45f * g
                            scaleX = 0.6f + 0.6f * g
                            scaleY = 0.6f + 0.6f * g
                        }
                        .background(
                            Brush.radialGradient(
                                0f to Color(0xFF0A84FF),
                                0.45f to Color(0x995E5CE6),
                                1f to Color.Transparent
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .graphicsLayer {
                            val b = badge.value
                            scaleX = 0.4f + 0.6f * b
                            scaleY = 0.4f + 0.6f * b
                            alpha = b.coerceIn(0f, 1f)
                            rotationZ = (1f - b) * -12f
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 28.dp)
                    .graphicsLayer {
                        val t = title.value
                        alpha = t
                        translationY = (1f - t) * 40f
                    }
            ) {
                Text("Academy Manager", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Coaching, organised.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
