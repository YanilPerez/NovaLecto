package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.ChapterWithBlocks
import com.novalecto.domain.model.OpenedBookSession
import com.novalecto.domain.model.ReadingPreferences
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.model.ReadingProgressCalculator
import com.novalecto.domain.repository.BookRepository
import com.novalecto.domain.repository.ChildProfileRepository
import com.novalecto.domain.repository.ReadingProgressRepository

/**
 * Abre un libro publicado desde SQLDelight para el perfil infantil activo,
 * guarda el último libro abierto en sus preferencias y restaura capítulo/bloque previo.
 */
class OpenBookForReadingUseCase(
    private val bookRepository: BookRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val childProfileRepository: ChildProfileRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        bookId: Long,
    ): Result<OpenedBookSession> {
        if (profileId <= 0L) {
            return Result.failure(IllegalArgumentException("Perfil infantil inválido."))
        }
        val profile = childProfileRepository.getById(profileId)
            ?: return Result.failure(IllegalArgumentException("El perfil infantil no existe."))
        val book = bookRepository.getBookById(bookId)
            ?.takeIf { it.isPublishedAndReviewed() }
            ?: return Result.failure(IllegalArgumentException("El libro no está disponible para lectura."))

        val chapters = bookRepository.getChaptersByBook(book.id).map { chapter ->
            ChapterWithBlocks(
                chapter = chapter,
                blocks = bookRepository.getBlocksByChapter(chapter.id),
            )
        }

        val now = timeProvider()
        childProfileRepository.updateLastOpenedBook(
            profileId = profileId,
            bookId = book.id,
            updatedAt = now,
        )

        val existingProgress = readingProgressRepository.getByProfileAndBook(profileId, book.id)
        val initialChapterIndex = existingProgress?.currentChapterId?.let { savedChapterId ->
            chapters.indexOfFirst { it.chapter.id == savedChapterId }.takeIf { it >= 0 }
        } ?: 0

        val targetChapter = chapters.getOrNull(initialChapterIndex)
        val initialBlockId = existingProgress?.currentBlockId?.takeIf { savedBlockId ->
            targetChapter?.blocks?.any { it.id == savedBlockId } == true
        } ?: targetChapter?.blocks?.firstOrNull()?.id

        val resolvedProgress = if (existingProgress == null) {
            val initialPercent = ReadingProgressCalculator.computePercent(
                chapters = chapters,
                chapterIndex = initialChapterIndex,
                blockId = initialBlockId,
            )
            val created = ReadingProgress(
                profileId = profileId,
                bookId = book.id,
                currentChapterId = targetChapter?.chapter?.id,
                currentBlockId = initialBlockId,
                progressPercent = initialPercent,
                readingSeconds = 0L,
                isCompleted = false,
                lastReadAt = now,
                completedAt = null,
            )
            readingProgressRepository.upsert(created)
            readingProgressRepository.getByProfileAndBook(profileId, book.id) ?: created
        } else {
            val refreshed = existingProgress.copy(
                currentChapterId = targetChapter?.chapter?.id ?: existingProgress.currentChapterId,
                currentBlockId = initialBlockId ?: existingProgress.currentBlockId,
                lastReadAt = now,
            )
            readingProgressRepository.upsert(refreshed)
            readingProgressRepository.getByProfileAndBook(profileId, book.id) ?: refreshed
        }

        val preferences = ReadingPreferences(
            fontSizeSp = ReadingProgressCalculator.clampFontSize(profile.preferredFontSizeSp),
            lastOpenedBookId = book.id,
        )

        return Result.success(
            OpenedBookSession(
                book = book,
                chapters = chapters,
                initialChapterIndex = initialChapterIndex,
                initialBlockId = initialBlockId,
                progress = resolvedProgress,
                preferences = preferences,
            ),
        )
    }
}

/**
 * Guarda automáticamente la posición de lectura (capítulo, bloque y avance porcentual) del perfil.
 */
class SaveReadingPositionUseCase(
    private val readingProgressRepository: ReadingProgressRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        bookId: Long,
        chapters: List<ChapterWithBlocks>,
        chapterIndex: Int,
        blockId: Long?,
    ): ReadingProgress? {
        if (profileId <= 0L || bookId <= 0L || chapters.isEmpty()) return null
        val safeIndex = chapterIndex.coerceIn(0, chapters.lastIndex)
        val chapter = chapters[safeIndex]
        val resolvedBlockId = blockId ?: chapter.blocks.firstOrNull()?.id
        val existing = readingProgressRepository.getByProfileAndBook(profileId, bookId)
        val now = timeProvider()
        val computedPercent = ReadingProgressCalculator.computePercent(
            chapters = chapters,
            chapterIndex = safeIndex,
            blockId = resolvedBlockId,
        )

        val wasCompleted = existing?.isCompleted == true
        val updated = ReadingProgress(
            id = existing?.id ?: 0L,
            profileId = profileId,
            bookId = bookId,
            currentChapterId = chapter.chapter.id,
            currentBlockId = resolvedBlockId,
            progressPercent = if (wasCompleted) 100.0 else computedPercent,
            readingSeconds = existing?.readingSeconds ?: 0L,
            isCompleted = wasCompleted,
            lastReadAt = now,
            completedAt = existing?.completedAt,
        )
        readingProgressRepository.upsert(updated)
        return readingProgressRepository.getByProfileAndBook(profileId, bookId) ?: updated
    }
}

/**
 * Marca un libro como completado al finalizar el último capítulo.
 */
class MarkBookCompletedUseCase(
    private val readingProgressRepository: ReadingProgressRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        bookId: Long,
        lastChapterId: Long?,
        lastBlockId: Long?,
    ): ReadingProgress? {
        if (profileId <= 0L || bookId <= 0L) return null
        val now = timeProvider()
        val existing = readingProgressRepository.getByProfileAndBook(profileId, bookId)
        val completed = ReadingProgress(
            id = existing?.id ?: 0L,
            profileId = profileId,
            bookId = bookId,
            currentChapterId = lastChapterId ?: existing?.currentChapterId,
            currentBlockId = lastBlockId ?: existing?.currentBlockId,
            progressPercent = 100.0,
            readingSeconds = existing?.readingSeconds ?: 0L,
            isCompleted = true,
            lastReadAt = now,
            completedAt = existing?.completedAt ?: now,
        )
        readingProgressRepository.upsert(completed)
        return readingProgressRepository.getByProfileAndBook(profileId, bookId) ?: completed
    }
}

/**
 * Persiste el tamaño de letra preferido para el perfil infantil activo.
 */
class UpdateReadingFontSizeUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        fontSizeSp: Int,
    ): Result<Int> {
        if (profileId <= 0L) {
            return Result.failure(IllegalArgumentException("Perfil infantil inválido."))
        }
        val clamped = ReadingProgressCalculator.clampFontSize(fontSizeSp)
        childProfileRepository.updatePreferredFontSize(
            profileId = profileId,
            fontSizeSp = clamped,
            updatedAt = timeProvider(),
        )
        return Result.success(clamped)
    }
}
