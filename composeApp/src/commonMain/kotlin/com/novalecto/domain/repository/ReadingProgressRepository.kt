package com.novalecto.domain.repository

import com.novalecto.domain.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

interface ReadingProgressRepository {
    fun observeByProfile(profileId: Long): Flow<List<ReadingProgress>>
    suspend fun getByProfileAndBook(profileId: Long, bookId: Long): ReadingProgress?
    suspend fun upsert(progress: ReadingProgress)
    suspend fun markCompleted(profileId: Long, bookId: Long, completedAt: Long)
    suspend fun deleteByProfileAndBook(profileId: Long, bookId: Long)
}
