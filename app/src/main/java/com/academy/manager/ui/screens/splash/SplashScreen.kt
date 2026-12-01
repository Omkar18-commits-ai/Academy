package com.academy.manager.ui.screens.splash

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academy.manager.ui.LocalAppContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** A short, branded in-Compose splash shown right after the system SplashScreen API splash
 *  (see Theme.AcademyManager.Splash) hands off to the Activity's content — a gentle scale and
 *  fade of the shield emblem, then it routes to Login or straight to the Dashboard depending
 *  on whether a demo user session is already remembered. */
@Composable
fun SplashScreen(
    onFinishedLoggedIn: () -> Unit,
    onFinishedLoggedOut: () -> Unit
) {
    val sessionManager = LocalAppContainer.current.sessionManager
    var startAnimation by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "splashAlpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(1100)
        // Read the persisted session directly: LocalSession starts as null until DataStore
        // emits, so capturing it at first composition would always route to Login.
        val session = sessionManager.session.first()
        if (session != null) onFinishedLoggedIn() else onFinishedLoggedOut()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(0.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale),
                contentAlignment = Alignment.Center
            ) {
                ShieldEmblem()
            }
            Text(
                text = "Academy Manager",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 20.dp).scale(scale)
            )
            Text(
                text = "Army Academy Coaching Suite",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ShieldEmblem() {
    val gold = Color(0xFFD4AF37)
    val navy = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(100.dp)) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.95f, h * 0.2f)
            lineTo(w * 0.95f, h * 0.55f)
            cubicTo(w * 0.95f, h * 0.85f, w * 0.72f, h * 0.98f, w * 0.5f, h.toFloat())
            cubicTo(w * 0.28f, h * 0.98f, w * 0.05f, h * 0.85f, w * 0.05f, h * 0.55f)
            lineTo(w * 0.05f, h * 0.2f)
            close()
        }
        drawPath(shield, color = gold)
        val inner = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.53f)
            cubicTo(w * 0.86f, h * 0.76f, w * 0.68f, h * 0.88f, w * 0.5f, h * 0.93f)
            cubicTo(w * 0.32f, h * 0.88f, w * 0.14f, h * 0.76f, w * 0.14f, h * 0.53f)
            lineTo(w * 0.14f, h * 0.24f)
            close()
        }
        drawPath(inner, color = navy)
        val chevron = Path().apply {
            moveTo(w * 0.5f, h * 0.26f)
            lineTo(w * 0.34f, h * 0.58f)
            lineTo(w * 0.44f, h * 0.58f)
            lineTo(w * 0.38f, h * 0.78f)
            lineTo(w * 0.62f, h * 0.48f)
            lineTo(w * 0.52f, h * 0.48f)
            lineTo(w * 0.58f, h * 0.26f)
            close()
        }
        drawPath(chevron, color = gold)
    }
}
