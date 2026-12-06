package com.novalecto.domain.repository

import com.novalecto.domain.model.Administrator

interface AdministratorRepository {
    suspend fun exists(): Boolean
    suspend fun get(): Administrator?
    suspend fun save(
        pinHash: String,
        pinSalt: String,
        hashAlgorithm: String,
        timestamp: Long,
    ): Administrator
    suspend fun updatePin(
        pinHash: String,
        pinSalt: String,
        hashAlgorithm: String,
        updatedAt: Long,
    )
    suspend fun delete()
}
