package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookDetailInfo
import com.novalecto.domain.model.LibraryBookItem
import com.novalecto.domain.model.LibraryCatalogSnapshot
import com.novalecto.domain.model.LibraryFilter
import com.novalecto.domain.model.LibrarySection
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.model.ResumeReadingResult
import com.novalecto.domain.repository.BookRepository
import com.novalecto.domain.repository.FavoriteBookRepository
import com.novalecto.domain.repository.ReadingProgressRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

internal fun Book.isPublishedAndReviewed(): Boolean =
    publicationStatus == PublicationStatus.PUBLISHED && isReviewed

/**
 * Observa el catálogo publicado de la biblioteca adaptado al perfil infantil activo,
 * combinando búsqueda por título desde SQLDelight, filtros por edad/género/dificultad,
 * favoritos del perfil y lecturas recientes.
 */
class ObserveLibraryCatalogUseCase(
    private val bookRepository: BookRepository,
    private val favoriteBookRepository: FavoriteBookRepository,
    private val readingProgressRepository: ReadingProgressRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        profileId: Long,
        filterFlow: Flow<LibraryFilter>,
    ): Flow<LibraryCatalogSnapshot> {
        if (profileId <= 0L) {
            return flowOf(
                LibraryCatalogSnapshot(
                    books = emptyList(),
                    favoriteBooks = emptyList(),
                    recentBooks = emptyList(),
                    totalPublishedCount = 0,
                ),
            )
        }

        val searchedPublishedBooksFlow = filterFlow
            .map { it.query.trim() }
            .flatMapLatest { query ->
                if (query.isEmpty()) {
                    bookRepository.observePublishedBooks()
                } else {
                    bookRepository.searchPublishedByTitle(query).flatMapLatest { sqlMatches ->
                        if (sqlMatches.isNotEmpty()) {
                            flowOf(sqlMatches)
                        } else {
                            val normalizedQuery = normalizeForSearch(query)
                            bookRepository.observePublishedBooks().map { all ->
                                all.filter { normalizeForSearch(it.title).contains(normalizedQuery) }
                            }
                        }
                    }
                }
            }

        return combine(
            bookRepository.observePublishedBooks(),
            searchedPublishedBooksFlow,
            favoriteBookRepository.observeFavoriteBooks(profileId),
            readingProgressRepository.observeByProfile(profileId),
            filterFlow,
        ) { allPublishedRaw, searchedRaw, favoritesRaw, progressList, filter ->
            val publishedBooks = allPublishedRaw.filter { it.isPublishedAndReviewed() }
            val publishedById = publishedBooks.associateBy { it.id }
            val favoriteIds = favoritesRaw.asSequence()
                .filter { it.isPublishedAndReviewed() }
                .map { it.id }
                .toSet()
            val progressByBookId = progressList.associateBy { it.bookId }

            fun Book.toItem(): LibraryBookItem = LibraryBookItem(
                book = this,
                isFavorite = id in favoriteIds,
                readingProgress = progressByBookId[id],
            )

            val favoriteItems = favoritesRaw
                .filter { it.isPublishedAndReviewed() }
                .map { it.toItem() }

            val recentItems = progressList
                .sortedByDescending { it.lastReadAt }
                .mapNotNull { progress ->
                    publishedById[progress.bookId]?.let { book ->
                        LibraryBookItem(
                            book = book,
                            isFavorite = book.id in favoriteIds,
                            readingProgress = progress,
                        )
                    }
                }

            val baseSource: List<LibraryBookItem> = when (filter.section) {
                LibrarySection.ALL -> searchedRaw
                    .filter { it.isPublishedAndReviewed() }
                    .map { it.toItem() }

                LibrarySection.FAVORITES -> {
                    val trimmedQuery = normalizeForSearch(filter.query.trim())
                    favoriteItems.filter { item ->
                        trimmedQuery.isEmpty() || normalizeForSearch(item.book.title).contains(trimmedQuery)
                    }
                }

                LibrarySection.RECENT -> {
                    val trimmedQuery = normalizeForSearch(filter.query.trim())
                    recentItems.filter { item ->
                        trimmedQuery.isEmpty() || normalizeForSearch(item.book.title).contains(trimmedQuery)
                    }
                }
            }

            val filteredItems = baseSource.filter { item ->
                val matchesAge = filter.ageGroup == null || item.book.ageGroup == filter.ageGroup
                val matchesGenre = filter.genre == null || item.book.genre == filter.genre
                val matchesDifficulty = filter.difficulty == null || item.book.difficulty == filter.difficulty
                matchesAge && matchesGenre && matchesDifficulty
            }

            LibraryCatalogSnapshot(
                books = filteredItems,
                favoriteBooks = favoriteItems,
                recentBooks = recentItems,
                totalPublishedCount = publishedBooks.size,
            )
        }
    }
}

/**
 * Observa el detalle completo de un libro publicado (capítulos, estado favorito y progreso del perfil).
 * Devuelve null si el libro no existe o permanece en borrador / pendiente de revisión.
 */
class ObserveBookDetailUseCase(
    private val bookRepository: BookRepository,
    private val favoriteBookRepository: FavoriteBookRepository,
    private val readingProgressRepository: ReadingProgressRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        profileId: Long,
        bookId: Long,
    ): Flow<BookDetailInfo?> {
        if (profileId <= 0L || bookId <= 0L) return flowOf(null)

        return combine(
            bookRepository.observePublishedBooks(),
            favoriteBookRepository.isFavorite(profileId, bookId),
            readingProgressRepository.observeByProfile(profileId),
        ) { publishedBooks, isFavorite, progressList ->
            val book = publishedBooks.firstOrNull { it.id == bookId && it.isPublishedAndReviewed() }
                ?: return@combine null
            Triple(book, isFavorite, progressList.firstOrNull { it.bookId == bookId })
        }.flatMapLatest { triple ->
            if (triple == null) {
                flowOf(null)
            } else {
                val (book, isFavorite, progress) = triple
                val chapters = bookRepository.getChaptersByBook(book.id)
                flowOf(
                    BookDetailInfo(
                        book = book,
                        chapters = chapters,
                        isFavorite = isFavorite,
                        readingProgress = progress,
                    ),
                )
            }
        }
    }
}

/**
 * Agrega o quita un libro publicado de los favoritos del perfil infantil activo.
 * Retorna `true` si quedó marcado como favorito o `false` si fue retirado.
 */
class ToggleFavoriteBookUseCase(
    private val favoriteBookRepository: FavoriteBookRepository,
    private val bookRepository: BookRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        bookId: Long,
    ): Result<Boolean> {
        if (profileId <= 0L) {
            return Result.failure(IllegalArgumentException("Perfil infantil inválido."))
        }
        val book = bookRepository.getBookById(bookId)
            ?.takeIf { it.isPublishedAndReviewed() }
            ?: return Result.failure(IllegalArgumentException("El libro no está disponible en la biblioteca."))

        val currentlyFavorite = favoriteBookRepository.isFavorite(profileId, book.id).first()
        return if (currentlyFavorite) {
            favoriteBookRepository.removeFavorite(profileId, book.id)
            Result.success(false)
        } else {
            favoriteBookRepository.addFavorite(profileId, book.id, addedAt = timeProvider())
            Result.success(true)
        }
    }
}

/**
 * Registra o retoma el punto de lectura de un libro para el perfil activo en SQLDelight,
 * preparando la continuidad sin implementar todavía la pantalla completa del lector.
 */
class ContinueReadingBookUseCase(
    private val bookRepository: BookRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        bookId: Long,
    ): Result<ResumeReadingResult> {
        if (profileId <= 0L) {
            return Result.failure(IllegalArgumentException("Perfil infantil inválido."))
        }
        val book = bookRepository.getBookById(bookId)
            ?.takeIf { it.isPublishedAndReviewed() }
            ?: return Result.failure(IllegalArgumentException("El libro no está disponible para lectura."))

        val chapters = bookRepository.getChaptersByBook(book.id)
        val existing = readingProgressRepository.getByProfileAndBook(profileId, book.id)
        val now = timeProvider()

        val targetChapter = existing?.currentChapterId?.let { id ->
            chapters.firstOrNull { it.id == id }
        } ?: chapters.firstOrNull()

        val updatedProgress = if (existing == null) {
            ReadingProgress(
                profileId = profileId,
                bookId = book.id,
                currentChapterId = targetChapter?.id,
                currentBlockId = null,
                progressPercent = INITIAL_READING_PERCENT,
                readingSeconds = 0L,
                isCompleted = false,
                lastReadAt = now,
                completedAt = null,
            )
        } else {
            existing.copy(
                currentChapterId = targetChapter?.id,
                progressPercent = if (existing.progressPercent <= 0.0 && !existing.isCompleted) {
                    INITIAL_READING_PERCENT
                } else {
                    existing.progressPercent
                },
                lastReadAt = now,
            )
        }

        readingProgressRepository.upsert(updatedProgress)
        val saved = readingProgressRepository.getByProfileAndBook(profileId, book.id) ?: updatedProgress

        return Result.success(
            ResumeReadingResult(
                book = book,
                chapter = targetChapter,
                progress = saved,
                wasAlreadyStarted = existing != null,
            ),
        )
    }

    private companion object {
        const val INITIAL_READING_PERCENT = 10.0
    }
}

private fun normalizeForSearch(raw: String): String = buildString(raw.length) {
    raw.lowercase().forEach { ch ->
        append(
            when (ch) {
                'á', 'à', 'ä', 'â' -> 'a'
                'é', 'è', 'ë', 'ê' -> 'e'
                'í', 'ì', 'ï', 'î' -> 'i'
                'ó', 'ò', 'ö', 'ô' -> 'o'
                'ú', 'ù', 'ü', 'û' -> 'u'
                'ñ' -> 'n'
                else -> ch
            },
        )
    }
}
