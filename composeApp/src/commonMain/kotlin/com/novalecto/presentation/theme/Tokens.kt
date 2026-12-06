package com.novalecto.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NovaLectoSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
)

@Immutable
data class NovaLectoRadius(
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 22.dp,
    val xl: Dp = 28.dp,
    val pill: Dp = 999.dp,
)

@Immutable
data class NovaLectoSizes(
    val buttonHeight: Dp = 52.dp,
    val compactButtonHeight: Dp = 44.dp,
    val minTouchTarget: Dp = 48.dp,
    val iconSm: Dp = 18.dp,
    val iconMd: Dp = 24.dp,
    val iconLg: Dp = 32.dp,
    val borderThin: Dp = 1.dp,
    val borderMedium: Dp = 1.5.dp,
)
