package com.novalecto.presentation.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Paleta oficial de NovaLecto inspirada en una biblioteca mágica y aventuras de lectura.
 * Diseñada para ofrecer alto contraste, descanso visual y atractivo equilibrado desde los 8 años.
 */
object NovaLectoPalette {
    // Principal: Azul Zafiro Nocturno
    val SapphireBlue = Color(0xFF2B4C9B)
    val SapphireBlueDark = Color(0xFF1A326E)
    val SapphireSoft = Color(0xFFE3EBFF)

    // Secundaria: Esmeralda Aventura
    val AdventureEmerald = Color(0xFF1B8A6B)
    val AdventureEmeraldSoft = Color(0xFFD6F5EA)
    val AdventureEmeraldDark = Color(0xFF0E4F3D)

    // Terciaria / Acento mágico: Ámbar Estelar y Violeta Encantado
    val StarlightAmber = Color(0xFFE08A1E)
    val StarlightGold = Color(0xFFF4B43A)
    val StarlightSoft = Color(0xFFFFF1D6)
    val StarlightDark = Color(0xFF6B3E05)

    val MagicViolet = Color(0xFF6656D6)
    val MagicVioletSoft = Color(0xFFECE9FE)
    val MagicVioletDark = Color(0xFF342785)

    // Superficies tipo pergamino cálido y tinta legible
    val ParchmentBackground = Color(0xFFFAF7F0)
    val CardWhite = Color(0xFFFFFFFF)
    val ParchmentWarm = Color(0xFFF1ECE0)
    val SkyTintSurface = Color(0xFFF4F7FE)

    val InkPrimary = Color(0xFF1A233A)
    val InkSecondary = Color(0xFF4C5873)
    val OutlineSoft = Color(0xFFDCD5C7)

    // Estados amigables
    val CoralError = Color(0xFFD94B4B)
    val CoralErrorSoft = Color(0xFFFDE8E8)
    val CoralErrorDark = Color(0xFF7A1E1E)
}

internal val NovaLectoLightColorScheme = lightColorScheme(
    primary = NovaLectoPalette.SapphireBlue,
    onPrimary = Color.White,
    primaryContainer = NovaLectoPalette.SapphireSoft,
    onPrimaryContainer = NovaLectoPalette.SapphireBlueDark,
    secondary = NovaLectoPalette.AdventureEmerald,
    onSecondary = Color.White,
    secondaryContainer = NovaLectoPalette.AdventureEmeraldSoft,
    onSecondaryContainer = NovaLectoPalette.AdventureEmeraldDark,
    tertiary = NovaLectoPalette.StarlightAmber,
    onTertiary = Color.White,
    tertiaryContainer = NovaLectoPalette.StarlightSoft,
    onTertiaryContainer = NovaLectoPalette.StarlightDark,
    background = NovaLectoPalette.ParchmentBackground,
    onBackground = NovaLectoPalette.InkPrimary,
    surface = NovaLectoPalette.CardWhite,
    onSurface = NovaLectoPalette.InkPrimary,
    surfaceVariant = NovaLectoPalette.ParchmentWarm,
    onSurfaceVariant = NovaLectoPalette.InkSecondary,
    outline = NovaLectoPalette.OutlineSoft,
    error = NovaLectoPalette.CoralError,
    onError = Color.White,
    errorContainer = NovaLectoPalette.CoralErrorSoft,
    onErrorContainer = NovaLectoPalette.CoralErrorDark,
)

@Immutable
data class NovaLectoExtendedColors(
    val magicViolet: Color = NovaLectoPalette.MagicViolet,
    val magicVioletSoft: Color = NovaLectoPalette.MagicVioletSoft,
    val magicVioletDark: Color = NovaLectoPalette.MagicVioletDark,
    val starGold: Color = NovaLectoPalette.StarlightGold,
    val starGoldSoft: Color = NovaLectoPalette.StarlightSoft,
    val skyTint: Color = NovaLectoPalette.SkyTintSurface,
    val heroStart: Color = NovaLectoPalette.SapphireBlue,
    val heroEnd: Color = NovaLectoPalette.MagicViolet,
    val borderSoft: Color = NovaLectoPalette.OutlineSoft,
)
