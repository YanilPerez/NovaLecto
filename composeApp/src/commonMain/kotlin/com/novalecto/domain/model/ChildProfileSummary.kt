package com.novalecto.domain.model

/**
 * Perfil infantil acompañado de su avatar resuelto para mostrarse en la interfaz.
 */
data class ChildProfileWithAvatar(
    val profile: ChildProfile,
    val avatar: Avatar?,
)

/**
 * Resumen aislado de un perfil infantil específico (sin exponer datos de otros perfiles).
 */
data class ChildIsolatedSummary(
    val profile: ChildProfile,
    val avatar: Avatar?,
    val startedBooksCount: Int,
    val completedBooksCount: Int,
    val favoriteBooksCount: Int,
)
