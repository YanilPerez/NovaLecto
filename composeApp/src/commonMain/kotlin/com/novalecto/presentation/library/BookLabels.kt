package com.novalecto.presentation.library

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.BookLength
import com.novalecto.presentation.theme.NovaLectoPalette

@Immutable
data class GenreVisualStyle(
    val containerColor: Color,
    val contentColor: Color,
    val coverStart: Color,
    val coverEnd: Color,
    val accentColor: Color,
)

fun BookAgeGroup.displayLabel(): String = when (this) {
    BookAgeGroup.AGE_8_9 -> "8 a 9 años"
    BookAgeGroup.AGE_10_11 -> "10 a 11 años"
    BookAgeGroup.AGE_12_PLUS -> "12 años o más"
}

fun BookGenre.displayLabel(): String = when (this) {
    BookGenre.ADVENTURE -> "Aventura"
    BookGenre.FANTASY -> "Fantasía"
    BookGenre.MYSTERY -> "Misterio"
    BookGenre.ANIMALS -> "Animales"
    BookGenre.SCIENCE -> "Ciencia"
}

fun BookDifficulty.displayLabel(): String = when (this) {
    BookDifficulty.EASY -> "Fácil"
    BookDifficulty.MEDIUM -> "Media"
    BookDifficulty.CHALLENGING -> "Desafiante"
}

fun BookLength.displayLabel(): String = when (this) {
    BookLength.SHORT -> "Lectura corta"
    BookLength.LONG -> "Lectura larga"
}

fun BookGenre.visualStyle(): GenreVisualStyle = when (this) {
    BookGenre.ADVENTURE -> GenreVisualStyle(
        containerColor = NovaLectoPalette.AdventureEmeraldSoft,
        contentColor = NovaLectoPalette.AdventureEmeraldDark,
        coverStart = Color(0xFF157A5E),
        coverEnd = Color(0xFF2B4C9B),
        accentColor = NovaLectoPalette.StarlightGold,
    )
    BookGenre.FANTASY -> GenreVisualStyle(
        containerColor = NovaLectoPalette.MagicVioletSoft,
        contentColor = NovaLectoPalette.MagicVioletDark,
        coverStart = Color(0xFF3E2D9C),
        coverEnd = Color(0xFF7B68EE),
        accentColor = NovaLectoPalette.StarlightGold,
    )
    BookGenre.MYSTERY -> GenreVisualStyle(
        containerColor = NovaLectoPalette.SapphireSoft,
        contentColor = NovaLectoPalette.SapphireBlueDark,
        coverStart = Color(0xFF1A2854),
        coverEnd = Color(0xFF3A5BA0),
        accentColor = NovaLectoPalette.StarlightAmber,
    )
    BookGenre.ANIMALS -> GenreVisualStyle(
        containerColor = NovaLectoPalette.StarlightSoft,
        contentColor = NovaLectoPalette.StarlightDark,
        coverStart = Color(0xFF236E52),
        coverEnd = Color(0xFF569E67),
        accentColor = NovaLectoPalette.StarlightSoft,
    )
    BookGenre.SCIENCE -> GenreVisualStyle(
        containerColor = NovaLectoPalette.SkyTintSurface,
        contentColor = NovaLectoPalette.SapphireBlue,
        coverStart = Color(0xFF142459),
        coverEnd = Color(0xFF493BA8),
        accentColor = Color(0xFF7AE5D8),
    )
}
