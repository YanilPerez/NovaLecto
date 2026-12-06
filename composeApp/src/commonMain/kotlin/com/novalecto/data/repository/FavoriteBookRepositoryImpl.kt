package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.Book
import com.novalecto.domain.repository.FavoriteBookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FavoriteBookRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : FavoriteBookRepository {

    private val queries = database.favoriteBookQueries

    override fun observeFavoriteBooks(profileId: Long): Flow<List<Book>> =
        queries.selectFavoriteBooksByProfile(profileId)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun isFavorite(profileId: Long, bookId: Long): Flow<Boolean> =
        queries.isBookFavorite(profileId, bookId)
            .asFlow()
            .mapToOne(dispatchers.io)

    override suspend fun addFavorite(
        profileId: Long,
        bookId: Long,
        addedAt: Long,
    ) = withContext(dispatchers.io) {
        queries.insertFavoriteBook(
            profileId = profileId,
            bookId = bookId,
            addedAt = addedAt,
        )
    }

    override suspend fun removeFavorite(
        profileId: Long,
        bookId: Long,
    ) = withContext(dispatchers.io) {
        queries.deleteFavoriteBook(
            profileId = profileId,
            bookId = bookId,
        )
    }
}
