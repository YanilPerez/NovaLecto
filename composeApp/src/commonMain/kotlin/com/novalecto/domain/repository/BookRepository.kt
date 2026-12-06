package com.novalecto.domain.repository

import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.PublicationStatus
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAllBooks(): Flow<List<Book>>
    fun observePublishedBooks(): Flow<List<Book>>
    fun searchPublishedByTitle(query: String): Flow<List<Book>>
    suspend fun getBookById(id: Long): Book?
    suspend fun insertBook(book: Book): Long
    suspend fun updateBook(book: Book)
    suspend fun updatePublicationStatus(
        bookId: Long,
        status: PublicationStatus,
        isReviewed: Boolean,
        updatedAt: Long,
    )
    suspend fun deleteBookById(id: Long)

    suspend fun getChaptersByBook(bookId: Long): List<BookChapter>
    suspend fun insertChapter(chapter: BookChapter): Long
    suspend fun updateChapter(chapter: BookChapter)
    suspend fun deleteChapterById(id: Long)

    suspend fun getBlocksByChapter(chapterId: Long): List<ContentBlock>
    suspend fun insertBlock(block: ContentBlock): Long
    suspend fun updateBlock(block: ContentBlock)
    suspend fun deleteBlockById(id: Long)
}
