package com.novalecto.domain.model

/**
 * Catálogo inicial de avatares infantiles precargados localmente.
 */
object DefaultAvatarCatalog {
    val entries: List<Avatar> = listOf(
        Avatar(code = "owl", displayName = "Búho Sabio", assetKey = "avatar_owl", sortOrder = 1),
        Avatar(code = "fox", displayName = "Zorro Explorador", assetKey = "avatar_fox", sortOrder = 2),
        Avatar(code = "cat", displayName = "Gato Estelar", assetKey = "avatar_cat", sortOrder = 3),
        Avatar(code = "dragon", displayName = "Dragón Amigo", assetKey = "avatar_dragon", sortOrder = 4),
        Avatar(code = "astronaut", displayName = "Viajero Espacial", assetKey = "avatar_astronaut", sortOrder = 5),
        Avatar(code = "compass", displayName = "Guardián del Mapa", assetKey = "avatar_compass", sortOrder = 6),
    )
}
