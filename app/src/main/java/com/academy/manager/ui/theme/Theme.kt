package com.academy.manager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = AppleBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5F1FF),
    onPrimaryContainer = Color(0xFF00418A),
    secondary = AppleIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBEBFA),
    onSecondaryContainer = Color(0xFF2B2A7A),
    tertiary = AppleOrange,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF1DE),
    onTertiaryContainer = Color(0xFF7A4700),
    background = GroupedBackgroundLight,
    onBackground = LabelLight,
    surface = SurfaceLight,
    onSurface = LabelLight,
    surfaceVariant = FillLight,
    onSurfaceVariant = SecondaryLabelLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = SurfaceLight,
    surfaceContainerHighest = SurfaceLight,
    surfaceTint = Color.Transparent,
    outline = SeparatorLight,
    outlineVariant = Color(0xFFE5E5EA),
    error = AppleRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E3),
    onErrorContainer = Color(0xFF8A1A13)
)

private val DarkColors = darkColorScheme(
    primary = AppleBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A4D),
    onPrimaryContainer = Color(0xFFB8DAFF),
    secondary = Color(0xFF5E5CE6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF26254D),
    onSecondaryContainer = Color(0xFFD1D0FF),
    tertiary = AppleOrangeDark,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF4A2E00),
    onTertiaryContainer = Color(0xFFFFD9A8),
    background = GroupedBackgroundDark,
    onBackground = LabelDark,
    surface = SurfaceDark,
    onSurface = LabelDark,
    surfaceVariant = Surface2Dark,
    onSurfaceVariant = SecondaryLabelDark,
    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = Surface2Dark,
    surfaceContainerHighest = Surface2Dark,
    surfaceTint = Color.Transparent,
    outline = SeparatorDark,
    outlineVariant = Color(0xFF2C2C2E),
    error = AppleRedDark,
    onError = Color.White,
    errorContainer = Color(0xFF4D1512),
    onErrorContainer = Color(0xFFFFB4AE)
)

/** Generous, iOS-like corner radii. Buttons use [Shapes.extraLarge]-style pills by default. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AcademyManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = AppShapes
    ) {
        // Default text/icon color for content not wrapped in a Surface (e.g. large titles
        // drawn straight on the background) — otherwise it falls back to black in dark mode.
        CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
    }
}

/** Extra semantic colors that don't exist in Material's scheme. */
object AppleColors {
    val green @Composable get() = if (isSystemInDarkTheme()) AppleGreenDark else AppleGreen
    val orange @Composable get() = if (isSystemInDarkTheme()) AppleOrangeDark else AppleOrange
    val red @Composable get() = if (isSystemInDarkTheme()) AppleRedDark else AppleRed
    val blue @Composable get() = if (isSystemInDarkTheme()) AppleBlueDark else AppleBlue
}
