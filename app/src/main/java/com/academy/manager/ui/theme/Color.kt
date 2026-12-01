package com.academy.manager.ui.theme

import androidx.compose.ui.graphics.Color

// Apple-inspired system palette (iOS "system colors" + apple.com neutrals).

// Accents — light / dark variants, as iOS adapts them per appearance.
val AppleBlue = Color(0xFF007AFF)
val AppleBlueDark = Color(0xFF0A84FF)
val AppleGreen = Color(0xFF34C759)
val AppleGreenDark = Color(0xFF30D158)
val AppleOrange = Color(0xFFFF9500)
val AppleOrangeDark = Color(0xFFFF9F0A)
val AppleRed = Color(0xFFFF3B30)
val AppleRedDark = Color(0xFFFF453A)
val AppleIndigo = Color(0xFF5856D6)
val ApplePurple = Color(0xFFAF52DE)
val ApplePink = Color(0xFFFF2D55)
val AppleTeal = Color(0xFF30B0C7)
val AppleYellow = Color(0xFFFFCC00)
val AppleGray = Color(0xFF8E8E93)

// Neutrals — light
val LabelLight = Color(0xFF1D1D1F)          // apple.com body text
val SecondaryLabelLight = Color(0xFF6E6E73) // apple.com secondary text
val GroupedBackgroundLight = Color(0xFFF2F2F7)
val SurfaceLight = Color(0xFFFFFFFF)
val FillLight = Color(0xFFE5E5EA)
val SeparatorLight = Color(0xFFC6C6C8)

// Neutrals — dark
val LabelDark = Color(0xFFF5F5F7)
val SecondaryLabelDark = Color(0xFF98989D)
val GroupedBackgroundDark = Color(0xFF000000)
val SurfaceDark = Color(0xFF1C1C1E)
val Surface2Dark = Color(0xFF2C2C2E)
val SeparatorDark = Color(0xFF38383A)

// Semantic aliases kept for existing call sites.
val SuccessGreen = AppleGreen
val WarningAmber = AppleOrange
val ErrorRed = AppleRed
val NeutralGrey = AppleGray
