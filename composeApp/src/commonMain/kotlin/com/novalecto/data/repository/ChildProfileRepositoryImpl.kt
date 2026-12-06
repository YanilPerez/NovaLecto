package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.ChildProfile
import com.novalecto.domain.repository.ChildProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ChildProfileRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : ChildProfileRepository {

    private val queries = database.childProfileQueries

    override fun observeAll(): Flow<List<ChildProfile>> =
        queries.selectAllProfiles()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeActiveProfile(): Flow<ChildProfile?> =
        queries.selectActiveProfile()
            .asFlow()
            .mapToOneOrNull(dispatchers.io)
            .map { it?.toDomain() }

    override suspend fun getById(id: Long): ChildProfile? = withContext(dispatchers.io) {
        queries.selectProfileById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun insert(profile: ChildProfile): Long = withContext(dispatchers.io) {
        queries.transactionWithResult {
            if (profile.isActive) {
                queries.clearActiveProfile(updatedAt = profile.updatedAt)
            }
            queries.insertProfile(
                administratorId = profile.administratorId,
                nickname = profile.nickname,
                age = profile.age.toLong(),
                avatarId = profile.avatarId,
                totalXp = profile.totalXp.toLong(),
                preferredFontSizeSp = profile.preferredFontSizeSp.toLong(),
                lastOpenedBookId = profile.lastOpenedBookId,
                isActive = if (profile.isActive) 1L else 0L,
                createdAt = profile.createdAt,
                updatedAt = profile.updatedAt,
            )
            queries.lastInsertedProfileId().executeAsOne()
        }
    }

    override suspend fun update(profile: ChildProfile) = withContext(dispatchers.io) {
        queries.updateProfile(
            id = profile.id,
            nickname = profile.nickname,
            age = profile.age.toLong(),
            avatarId = profile.avatarId,
            preferredFontSizeSp = profile.preferredFontSizeSp.toLong(),
            updatedAt = profile.updatedAt,
        )
    }

    override suspend fun setActiveProfile(profileId: Long, updatedAt: Long) = withContext(dispatchers.io) {
        queries.transaction {
            queries.clearActiveProfile(updatedAt = updatedAt)
            queries.markProfileActive(updatedAt = updatedAt, id = profileId)
        }
    }

    override suspend fun updatePreferredFontSize(
        profileId: Long,
        fontSizeSp: Int,
        updatedAt: Long,
    ) = withContext(dispatchers.io) {
        queries.updatePreferredFontSize(
            preferredFontSizeSp = fontSizeSp.toLong(),
            updatedAt = updatedAt,
            id = profileId,
        )
    }

    override suspend fun updateLastOpenedBook(
        profileId: Long,
        bookId: Long?,
        updatedAt: Long,
    ) = withContext(dispatchers.io) {
        queries.updateLastOpenedBook(
            lastOpenedBookId = bookId,
            updatedAt = updatedAt,
            id = profileId,
        )
    }

    override suspend fun deleteById(id: Long) = withContext(dispatchers.io) {
        queries.deleteProfileById(id)
    }
}
