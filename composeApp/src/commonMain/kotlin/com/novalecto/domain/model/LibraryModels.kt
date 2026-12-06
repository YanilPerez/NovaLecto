package com.novalecto.domain.model

enum class LibrarySection {
    ALL,
    FAVORITES,
    RECENT,
}

data class LibraryFilter(
    val query: String = "",
    val ageGroup: BookAgeGroup? = null,
    val genre: BookGenre? = null,
    val difficulty: BookDifficulty? = null,
    val section: LibrarySection = LibrarySection.ALL,
) {
    val hasActiveCatalogFilters: Boolean
        get() = query.isNotBlank() || ageGroup != null || genre != null || difficulty != null

    val hasAnyFilter: Boolean
        get() = hasActiveCatalogFilters || section != LibrarySection.ALL
}

data class LibraryBookItem(
    val book: Book,
    val isFavorite: Boolean,
    val readingProgress: ReadingProgress? = null,
) {
    val canContinueReading: Boolean
        get() = readingProgress != null && !readingProgress.isCompleted && readingProgress.progressPercent > 0.0
}

data class LibraryCatalogSnapshot(
    val books: List<LibraryBookItem>,
    val favoriteBooks: List<LibraryBookItem>,
    val recentBooks: List<LibraryBookItem>,
    val totalPublishedCount: Int,
)

data class BookDetailInfo(
    val book: Book,
    val chapters: List<BookChapter>,
    val isFavorite: Boolean,
    val readingProgress: ReadingProgress?,
) {
    val currentChapter: BookChapter?
        get() = readingProgress?.currentChapterId?.let { chapterId ->
            chapters.firstOrNull { it.id == chapterId }
        } ?: chapters.firstOrNull()
}

data class ResumeReadingResult(
    val book: Book,
    val chapter: BookChapter?,
    val progress: ReadingProgress,
    val wasAlreadyStarted: Boolean,
)
