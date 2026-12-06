package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.repository.ReadingProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ReadingProgressRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : ReadingProgressRepository {

    private val queries = database.readingProgressQueries

    override fun observeByProfile(profileId: Long): Flow<List<ReadingProgress>> =
        queries.selectProgressByProfile(profileId)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getByProfileAndBook(
        profileId: Long,
        bookId: Long,
    ): ReadingProgress? = withContext(dispatchers.io) {
        queries.selectProgressByProfileAndBook(profileId, bookId).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun upsert(progress: ReadingProgress) = withContext(dispatchers.io) {
        queries.upsertReadingProgress(
            profileId = progress.profileId,
            bookId = progress.bookId,
            currentChapterId = progress.currentChapterId,
            currentBlockId = progress.currentBlockId,
            progressPercent = progress.progressPercent,
            readingSeconds = progress.readingSeconds,
            isCompleted = if (progress.isCompleted) 1L else 0L,
            lastReadAt = progress.lastReadAt,
            completedAt = progress.completedAt,
        )
    }

    override suspend fun markCompleted(
        profileId: Long,
        bookId: Long,
        completedAt: Long,
    ) = withContext(dispatchers.io) {
        queries.markReadingCompleted(
            completedAt = completedAt,
            profileId = profileId,
            bookId = bookId,
        )
    }

    override suspend fun deleteByProfileAndBook(
        profileId: Long,
        bookId: Long,
    ) = withContext(dispatchers.io) {
        queries.deleteProgressByProfileAndBook(profileId, bookId)
    }
}
