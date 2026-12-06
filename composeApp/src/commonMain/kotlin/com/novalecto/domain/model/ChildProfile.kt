package com.novalecto.domain.model

data class ChildProfile(
    val id: Long = 0L,
    val administratorId: Long = 1L,
    val nickname: String,
    val age: Int,
    val avatarId: Long? = null,
    val totalXp: Int = 0,
    val preferredFontSizeSp: Int = 18,
    val lastOpenedBookId: Long? = null,
    val isActive: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
