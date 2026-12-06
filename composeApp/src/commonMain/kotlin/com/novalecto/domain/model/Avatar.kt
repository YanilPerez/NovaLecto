package com.novalecto.domain.model

data class Avatar(
    val id: Long = 0L,
    val code: String,
    val displayName: String,
    val assetKey: String,
    val sortOrder: Int = 0,
)
