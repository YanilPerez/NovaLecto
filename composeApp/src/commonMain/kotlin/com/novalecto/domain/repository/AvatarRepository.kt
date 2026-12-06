package com.novalecto.domain.repository

import com.novalecto.domain.model.Avatar
import kotlinx.coroutines.flow.Flow

interface AvatarRepository {
    fun observeAll(): Flow<List<Avatar>>
    suspend fun getById(id: Long): Avatar?
    suspend fun getByCode(code: String): Avatar?
    suspend fun insert(avatar: Avatar): Long
    suspend fun update(avatar: Avatar)
    suspend fun deleteById(id: Long)
}
