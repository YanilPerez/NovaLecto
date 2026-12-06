package com.novalecto.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalExtendedColors = staticCompositionLocalOf { NovaLectoExtendedColors() }
private val LocalSpacing = staticCompositionLocalOf { NovaLectoSpacing() }
private val LocalRadius = staticCompositionLocalOf { NovaLectoRadius() }
private val LocalSizes = staticCompositionLocalOf { NovaLectoSizes() }

/**
 * Acceso centralizado a los tokens visuales propios de NovaLecto.
 */
object NovaLectoThemeTokens {
    val colors: NovaLectoExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current

    val spacing: NovaLectoSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val radius: NovaLectoRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalRadius.current

    val sizes: NovaLectoSizes
        @Composable
        @ReadOnlyComposable
        get() = LocalSizes.current
}

@Composable
fun NovaLectoTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalExtendedColors provides NovaLectoExtendedColors(),
        LocalSpacing provides NovaLectoSpacing(),
        LocalRadius provides NovaLectoRadius(),
        LocalSizes provides NovaLectoSizes(),
    ) {
        MaterialTheme(
            colorScheme = NovaLectoLightColorScheme,
            typography = NovaLectoTypography,
            shapes = NovaLectoShapes,
            content = content,
        )
    }
}
