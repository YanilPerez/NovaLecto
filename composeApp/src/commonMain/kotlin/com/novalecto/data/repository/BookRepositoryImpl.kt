package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BookRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : BookRepository {

    private val bookQueries = database.bookQueries
    private val chapterQueries = database.bookChapterQueries
    private val blockQueries = database.contentBlockQueries

    override fun observeAllBooks(): Flow<List<Book>> =
        bookQueries.selectAllBooks()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observePublishedBooks(): Flow<List<Book>> =
        bookQueries.selectPublishedBooks()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun searchPublishedByTitle(query: String): Flow<List<Book>> =
        bookQueries.searchPublishedBooksByTitle(query)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getBookById(id: Long): Book? = withContext(dispatchers.io) {
        bookQueries.selectBookById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun insertBook(book: Book): Long = withContext(dispatchers.io) {
        bookQueries.transactionWithResult {
            bookQueries.insertBook(
                title = book.title,
                description = book.description,
                author = book.author,
                ageGroup = book.ageGroup.name,
                genre = book.genre.name,
                difficulty = book.difficulty.name,
                lengthCategory = book.lengthCategory.name,
                coverPath = book.coverPath,
                publicationStatus = book.publicationStatus.name,
                isReviewed = if (book.isReviewed) 1L else 0L,
                createdAt = book.createdAt,
                updatedAt = book.updatedAt,
            )
            bookQueries.lastInsertedBookId().executeAsOne()
        }
    }

    override suspend fun updateBook(book: Book) = withContext(dispatchers.io) {
        bookQueries.updateBook(
            id = book.id,
            title = book.title,
            description = book.description,
            author = book.author,
            ageGroup = book.ageGroup.name,
            genre = book.genre.name,
            difficulty = book.difficulty.name,
            lengthCategory = book.lengthCategory.name,
            coverPath = book.coverPath,
            updatedAt = book.updatedAt,
        )
    }

    override suspend fun updatePublicationStatus(
        bookId: Long,
        status: PublicationStatus,
        isReviewed: Boolean,
        updatedAt: Long,
    ) = withContext(dispatchers.io) {
        bookQueries.updateBookPublicationStatus(
            id = bookId,
            publicationStatus = status.name,
            isReviewed = if (isReviewed) 1L else 0L,
            updatedAt = updatedAt,
        )
    }

    override suspend fun deleteBookById(id: Long) = withContext(dispatchers.io) {
        bookQueries.deleteBookById(id)
    }

    override suspend fun getChaptersByBook(bookId: Long): List<BookChapter> =
        withContext(dispatchers.io) {
            chapterQueries.selectChaptersByBook(bookId).executeAsList().map { it.toDomain() }
        }

    override suspend fun insertChapter(chapter: BookChapter): Long = withContext(dispatchers.io) {
        chapterQueries.transactionWithResult {
            chapterQueries.insertChapter(
                bookId = chapter.bookId,
                chapterNumber = chapter.chapterNumber.toLong(),
                title = chapter.title,
            )
            chapterQueries.lastInsertedChapterId().executeAsOne()
        }
    }

    override suspend fun updateChapter(chapter: BookChapter) = withContext(dispatchers.io) {
        chapterQueries.updateChapter(
            id = chapter.id,
            chapterNumber = chapter.chapterNumber.toLong(),
            title = chapter.title,
        )
    }

    override suspend fun deleteChapterById(id: Long) = withContext(dispatchers.io) {
        chapterQueries.deleteChapterById(id)
    }

    override suspend fun getBlocksByChapter(chapterId: Long): List<ContentBlock> =
        withContext(dispatchers.io) {
            blockQueries.selectBlocksByChapter(chapterId).executeAsList().map { it.toDomain() }
        }

    override suspend fun insertBlock(block: ContentBlock): Long = withContext(dispatchers.io) {
        blockQueries.transactionWithResult {
            blockQueries.insertBlock(
                chapterId = block.chapterId,
                blockOrder = block.blockOrder.toLong(),
                blockType = block.blockType.name,
                textContent = block.textContent,
                imagePath = block.imagePath,
                caption = block.caption,
            )
            blockQueries.lastInsertedBlockId().executeAsOne()
        }
    }

    override suspend fun updateBlock(block: ContentBlock) = withContext(dispatchers.io) {
        blockQueries.updateBlock(
            id = block.id,
            blockOrder = block.blockOrder.toLong(),
            blockType = block.blockType.name,
            textContent = block.textContent,
            imagePath = block.imagePath,
            caption = block.caption,
        )
    }

    override suspend fun deleteBlockById(id: Long) = withContext(dispatchers.io) {
        blockQueries.deleteBlockById(id)
    }
}
