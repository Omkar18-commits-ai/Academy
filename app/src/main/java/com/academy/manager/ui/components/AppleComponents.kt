@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------------------------
// Motion helpers
// ---------------------------------------------------------------------------------------------

/** Springs content into place the first time it is composed: fades in, rises and scales up
 *  slightly — the "cards settling in" motion seen across iOS. [index] staggers siblings. */
fun Modifier.springEntrance(index: Int = 0, enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val progress = remember { Animatable(0f) }
    val rise = with(LocalDensity.current) { 28.dp.toPx() }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(10) * 45L))
        progress.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 260f))
    }
    graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * rise
        val s = 0.94f + 0.06f * p
        scaleX = s
        scaleY = s
    }
}

/** Shrinks slightly while pressed and springs back on release, like iOS buttons and cells. */
fun Modifier.pressScale(interactionSource: MutableInteractionSource, pressedScale: Float = 0.96f): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

// ---------------------------------------------------------------------------------------------
// Cards — drop-in replacements for Material's Card (imported with `as Card` in screens).
// ---------------------------------------------------------------------------------------------

@Composable
fun AppleCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    @Suppress("UNUSED_PARAMETER") elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.springEntrance(),
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = border
    ) {
        Column(content = content)
    }
}

@Composable
fun AppleCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    @Suppress("UNUSED_PARAMETER") elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.springEntrance().pressScale(interaction),
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = border,
        interactionSource = interaction
    ) {
        Column(content = content)
    }
}

// ---------------------------------------------------------------------------------------------
// Navigation bar — drop-in replacement for Material's TopAppBar (imported `as TopAppBar`).
// ---------------------------------------------------------------------------------------------

@Composable
fun AppleTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    @Suppress("UNUSED_PARAMETER") colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                androidx.compose.material3.ProvideTextStyle(
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                ) { title() }
            }
        },
        navigationIcon = { CompositionLocalProvider(LocalContentColor provides accent) { navigationIcon() } },
        actions = { CompositionLocalProvider(LocalContentColor provides accent) { actions() } },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
            navigationIconContentColor = accent,
            actionIconContentColor = accent
        ),
        scrollBehavior = scrollBehavior
    )
}

/** The colored rounded-square glyph used in iOS Settings rows. */
@Composable
fun IconTile(icon: ImageVector, tint: Color, size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.62f))
    }
}
