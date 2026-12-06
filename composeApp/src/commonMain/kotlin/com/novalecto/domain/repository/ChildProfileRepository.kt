package com.novalecto.domain.repository

import com.novalecto.domain.model.ChildProfile
import kotlinx.coroutines.flow.Flow

interface ChildProfileRepository {
    fun observeAll(): Flow<List<ChildProfile>>
    fun observeActiveProfile(): Flow<ChildProfile?>
    suspend fun getById(id: Long): ChildProfile?
    suspend fun insert(profile: ChildProfile): Long
    suspend fun update(profile: ChildProfile)
    suspend fun setActiveProfile(profileId: Long, updatedAt: Long)
    suspend fun updatePreferredFontSize(profileId: Long, fontSizeSp: Int, updatedAt: Long)
    suspend fun updateLastOpenedBook(profileId: Long, bookId: Long?, updatedAt: Long)
    suspend fun deleteById(id: Long)
}
