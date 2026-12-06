package com.novalecto.domain.repository

import com.novalecto.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface FavoriteBookRepository {
    fun observeFavoriteBooks(profileId: Long): Flow<List<Book>>
    fun isFavorite(profileId: Long, bookId: Long): Flow<Boolean>
    suspend fun addFavorite(profileId: Long, bookId: Long, addedAt: Long)
    suspend fun removeFavorite(profileId: Long, bookId: Long)
}
