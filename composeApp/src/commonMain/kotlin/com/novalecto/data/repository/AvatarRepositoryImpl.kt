package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.Avatar
import com.novalecto.domain.repository.AvatarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AvatarRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : AvatarRepository {

    private val queries = database.avatarQueries

    override fun observeAll(): Flow<List<Avatar>> =
        queries.selectAllAvatars()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getById(id: Long): Avatar? = withContext(dispatchers.io) {
        queries.selectAvatarById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getByCode(code: String): Avatar? = withContext(dispatchers.io) {
        queries.selectAvatarByCode(code).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun insert(avatar: Avatar): Long = withContext(dispatchers.io) {
        queries.transactionWithResult {
            queries.insertAvatar(
                code = avatar.code,
                displayName = avatar.displayName,
                assetKey = avatar.assetKey,
                sortOrder = avatar.sortOrder.toLong(),
            )
            queries.lastInsertedAvatarId().executeAsOne()
        }
    }

    override suspend fun update(avatar: Avatar) = withContext(dispatchers.io) {
        queries.updateAvatar(
            id = avatar.id,
            code = avatar.code,
            displayName = avatar.displayName,
            assetKey = avatar.assetKey,
            sortOrder = avatar.sortOrder.toLong(),
        )
    }

    override suspend fun deleteById(id: Long) = withContext(dispatchers.io) {
        queries.deleteAvatarById(id)
    }
}
