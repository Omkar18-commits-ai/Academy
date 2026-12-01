package com.academy.manager.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.academy.manager.R

/** Inter — an open-licence (OFL) typeface that closely matches Apple's SF Pro, which Apple
 *  only licenses for use on Apple platforms. Sizes and tracking follow Apple's text styles
 *  (Large Title 34, Title 28/22/20, Headline 17 semibold, Body 17, Callout 16, Subhead 15,
 *  Footnote 13, Caption 12), with tighter tracking on large sizes like apple.com. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp
)

val AppTypography = Typography(
    displayLarge = style(48, 52, FontWeight.Bold, -1.2),
    displayMedium = style(40, 44, FontWeight.Bold, -1.0),
    displaySmall = style(34, 41, FontWeight.Bold, -0.8),   // iOS Large Title
    headlineLarge = style(34, 41, FontWeight.Bold, -0.8),
    headlineMedium = style(28, 34, FontWeight.Bold, -0.6), // Title 1
    headlineSmall = style(22, 28, FontWeight.Bold, -0.4),  // Title 2
    titleLarge = style(20, 25, FontWeight.SemiBold, -0.4), // Title 3
    titleMedium = style(17, 22, FontWeight.SemiBold, -0.4),// Headline
    titleSmall = style(15, 20, FontWeight.SemiBold, -0.2),
    bodyLarge = style(17, 22, FontWeight.Normal, -0.4),    // Body
    bodyMedium = style(15, 20, FontWeight.Normal, -0.2),   // Subheadline
    bodySmall = style(13, 18, FontWeight.Normal, -0.1),    // Footnote
    labelLarge = style(16, 21, FontWeight.SemiBold, -0.3), // buttons
    labelMedium = style(13, 18, FontWeight.Medium, -0.1),
    labelSmall = style(12, 16, FontWeight.Medium, 0.0)     // Caption
)
