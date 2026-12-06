package com.novalecto.data.repository

import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.Administrator
import com.novalecto.domain.repository.AdministratorRepository
import kotlinx.coroutines.withContext

class AdministratorRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : AdministratorRepository {

    private val queries = database.administratorQueries

    override suspend fun exists(): Boolean = withContext(dispatchers.io) {
        queries.existsAdministrator().executeAsOne()
    }

    override suspend fun get(): Administrator? = withContext(dispatchers.io) {
        queries.selectAdministrator().executeAsOneOrNull()?.toDomain()
    }

    override suspend fun save(
        pinHash: String,
        pinSalt: String,
        hashAlgorithm: String,
        timestamp: Long,
    ): Administrator = withContext(dispatchers.io) {
        queries.insertAdministrator(
            pinHash = pinHash,
            pinSalt = pinSalt,
            hashAlgorithm = hashAlgorithm,
            createdAt = timestamp,
            updatedAt = timestamp,
        )
        queries.selectAdministrator().executeAsOne().toDomain()
    }

    override suspend fun updatePin(
        pinHash: String,
        pinSalt: String,
        hashAlgorithm: String,
        updatedAt: Long,
    ) = withContext(dispatchers.io) {
        queries.updateAdministratorPin(
            pinHash = pinHash,
            pinSalt = pinSalt,
            hashAlgorithm = hashAlgorithm,
            updatedAt = updatedAt,
        )
    }

    override suspend fun delete() = withContext(dispatchers.io) {
        queries.deleteAdministrator()
    }
}
