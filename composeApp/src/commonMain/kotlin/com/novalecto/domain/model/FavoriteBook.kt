package com.novalecto.domain.model

data class FavoriteBook(
    val profileId: Long,
    val bookId: Long,
    val addedAt: Long,
)
