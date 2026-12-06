package com.novalecto.domain.model

data class Administrator(
    val id: Long = 1L,
    val pinHash: String,
    val pinSalt: String,
    val hashAlgorithm: String,
    val createdAt: Long,
    val updatedAt: Long,
)
