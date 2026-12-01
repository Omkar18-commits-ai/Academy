package com.academy.manager.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Stable
private class SegmentState {
    var targetX by mutableFloatStateOf(-1f)
    var targetW by mutableFloatStateOf(0f)
}

private val LocalSegmentState = staticCompositionLocalOf { SegmentState() }

/** iOS-style segmented control — a drop-in for Material's TabRow (imported `as TabRow`).
 *  A raised pill springs between segments. Segments share the width equally when they fit;
 *  otherwise the control scrolls horizontally and keeps the selected segment in view. */
@Composable
fun AppleTabRow(
    @Suppress("UNUSED_PARAMETER") selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit
) {
    val state = remember { SegmentState() }
    val dark = isSystemInDarkTheme()
    val trackColor = if (dark) Color(0x3D767680) else Color(0x1F767680)
    val pillColor = if (dark) Color(0xFF636366) else Color.White
    val shadowColor = Color.Black.copy(alpha = if (dark) 0.25f else 0.08f)

    val x = remember { Animatable(0f) }
    val w = remember { Animatable(0f) }
    val scroll = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        val available = constraints.maxWidth
        val pad = with(androidx.compose.ui.platform.LocalDensity.current) { 2.dp.toPx() }

        LaunchedEffect(state.targetX, state.targetW) {
            if (state.targetX < 0f) return@LaunchedEffect
            if (w.value == 0f) {
                x.snapTo(state.targetX); w.snapTo(state.targetW)
            } else {
                val spec = spring<Float>(dampingRatio = 0.78f, stiffness = 420f)
                launch { x.animateTo(state.targetX, spec) }
                launch { w.animateTo(state.targetW, spec) }
            }
            // Keep the selected segment comfortably in view when scrollable.
            val desired = (state.targetX - available / 3f).toInt().coerceAtLeast(0)
            if (scroll.maxValue > 0) scroll.animateScrollTo(desired.coerceAtMost(scroll.maxValue))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(trackColor)
                .horizontalScroll(scroll)
                .drawBehind {
                    if (w.value > 0f) {
                        val r = CornerRadius(8.dp.toPx())
                        // Soft shadow, then the pill itself.
                        drawRoundRect(
                            color = shadowColor,
                            topLeft = Offset(x.value + pad, pad + 1.dp.toPx()),
                            size = Size(w.value, size.height - pad * 2),
                            cornerRadius = r
                        )
                        drawRoundRect(
                            color = pillColor,
                            topLeft = Offset(x.value + pad, pad),
                            size = Size(w.value, size.height - pad * 2),
                            cornerRadius = r
                        )
                    }
                }
        ) {
            CompositionLocalProvider(LocalSegmentState provides state) {
                SegmentLayout(availableWidth = available - (pad * 2).toInt(), modifier = Modifier.padding(2.dp), content = tabs)
            }
        }
    }
}

@Composable
private fun SegmentLayout(availableWidth: Int, modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val n = measurables.size.coerceAtLeast(1)
        val natural = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val sum = natural.sum()
        val widths = when {
            sum > availableWidth -> natural
            natural.all { it <= availableWidth / n } -> List(measurables.size) { availableWidth / n }
            else -> { val extra = (availableWidth - sum) / n; natural.map { it + extra } }
        }
        val placeables = measurables.mapIndexed { i, m ->
            m.measure(Constraints(minWidth = widths[i], maxWidth = widths[i], minHeight = 0, maxHeight = constraints.maxHeight))
        }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        layout(widths.sum(), height) {
            var cursor = 0
            placeables.forEach { p -> p.placeRelative(cursor, (height - p.height) / 2); cursor += p.width }
        }
    }
}

/** A single segment — drop-in for Material's Tab (imported `as Tab`). */
@Composable
fun AppleTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: @Composable (() -> Unit)? = null
) {
    val state = LocalSegmentState.current
    val color by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "segmentColor"
    )
    var bounds by remember { androidx.compose.runtime.mutableStateOf<Pair<Float, Float>?>(null) }
    LaunchedEffect(selected, bounds) {
        val b = bounds
        if (selected && b != null) {
            state.targetX = b.first
            state.targetW = b.second
        }
    }
    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                bounds = coords.positionInParent().x to coords.size.width.toFloat()
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            ProvideTextStyle(
                MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            ) { text?.invoke() }
        }
    }
}

/** Swaps tab content with a direction-aware slide + fade, so moving right slides content
 *  in from the right and vice versa. */
@Composable
fun TabContent(selected: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val ease = CubicBezierEasing(0.2f, 0.9f, 0.1f, 1f)
    AnimatedContent(
        targetState = selected,
        modifier = modifier,
        transitionSpec = {
            val forward = targetState > initialState
            (slideInHorizontally(tween(380, easing = ease)) { if (forward) it / 5 else -it / 5 } + fadeIn(tween(260)))
                .togetherWith(slideOutHorizontally(tween(380, easing = ease)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(180)))
        },
        label = "tabContent"
    ) { index -> content(index) }
}
