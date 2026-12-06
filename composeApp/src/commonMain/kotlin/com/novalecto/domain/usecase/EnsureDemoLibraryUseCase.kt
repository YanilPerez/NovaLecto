package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.DemoLibraryCatalog
import com.novalecto.domain.repository.BookRepository
import kotlinx.coroutines.flow.first

/**
 * Inserta libros originales de demostración junto con sus capítulos y bloques de contenido.
 * Si los libros ya existían sin bloques de contenido (por migración incremental), completa los bloques faltantes.
 */
class EnsureDemoLibraryUseCase(
    private val bookRepository: BookRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke() {
        val existingBooks = bookRepository.observeAllBooks().first()
        val now = timeProvider()
        val entries = DemoLibraryCatalog.createEntries(now)

        if (existingBooks.isEmpty()) {
            entries.forEach { seed ->
                val bookId = bookRepository.insertBook(seed.book)
                seed.chapters.forEachIndexed { chapterIndex, chapterSeed ->
                    val chapterId = bookRepository.insertChapter(
                        BookChapter(
                            bookId = bookId,
                            chapterNumber = chapterIndex + 1,
                            title = chapterSeed.title,
                        ),
                    )
                    insertBlocks(chapterId, chapterSeed.blocks)
                }
            }
            return
        }

        // Si ya existían libros semilla sin bloques de lectura, poblar los capítulos vacíos.
        val existingByTitle = existingBooks.associateBy { it.title }
        entries.forEach { seed ->
            val storedBook = existingByTitle[seed.book.title] ?: return@forEach
            val existingChapters = bookRepository.getChaptersByBook(storedBook.id)
            if (existingChapters.isEmpty()) {
                seed.chapters.forEachIndexed { chapterIndex, chapterSeed ->
                    val chapterId = bookRepository.insertChapter(
                        BookChapter(
                            bookId = storedBook.id,
                            chapterNumber = chapterIndex + 1,
                            title = chapterSeed.title,
                        ),
                    )
                    insertBlocks(chapterId, chapterSeed.blocks)
                }
            } else {
                existingChapters.forEachIndexed { index, storedChapter ->
                    val seedChapter = seed.chapters.getOrNull(index) ?: return@forEachIndexed
                    if (bookRepository.getBlocksByChapter(storedChapter.id).isEmpty()) {
                        insertBlocks(storedChapter.id, seedChapter.blocks)
                    }
                }
            }
        }
    }

    private suspend fun insertBlocks(
        chapterId: Long,
        blocks: List<DemoLibraryCatalog.DemoBlockSeed>,
    ) {
        blocks.forEachIndexed { blockIndex, blockSeed ->
            bookRepository.insertBlock(
                ContentBlock(
                    chapterId = chapterId,
                    blockOrder = blockIndex + 1,
                    blockType = blockSeed.blockType,
                    textContent = blockSeed.textContent,
                    imagePath = blockSeed.imagePath,
                    caption = blockSeed.caption,
                ),
            )
        }
    }
}
