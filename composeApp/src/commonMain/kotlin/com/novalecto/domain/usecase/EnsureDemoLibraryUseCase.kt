package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.DemoLibraryCatalog
import com.novalecto.domain.repository.BookRepository
import kotlinx.coroutines.flow.first

/**
 * Inserta libros originales de demostración únicamente si la biblioteca está vacía.
 */
class EnsureDemoLibraryUseCase(
    private val bookRepository: BookRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke() {
        if (bookRepository.observeAllBooks().first().isNotEmpty()) return

        val now = timeProvider()
        DemoLibraryCatalog.createEntries(now).forEach { seed ->
            val bookId = bookRepository.insertBook(seed.book)
            seed.chapters.forEachIndexed { index, chapterTitle ->
                bookRepository.insertChapter(
                    BookChapter(
                        bookId = bookId,
                        chapterNumber = index + 1,
                        title = chapterTitle,
                    ),
                )
            }
        }
    }
}
