package com.novalecto.domain.model

enum class BookAgeGroup {
    AGE_8_9,
    AGE_10_11,
    AGE_12_PLUS,
}

enum class BookGenre {
    ADVENTURE,
    FANTASY,
    MYSTERY,
    ANIMALS,
    SCIENCE,
}

enum class BookDifficulty {
    EASY,
    MEDIUM,
    CHALLENGING,
}

enum class BookLength {
    SHORT,
    LONG,
}

enum class PublicationStatus {
    DRAFT,
    REVIEWED,
    PUBLISHED,
    ARCHIVED,
}

data class Book(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val author: String,
    val ageGroup: BookAgeGroup,
    val genre: BookGenre,
    val difficulty: BookDifficulty,
    val lengthCategory: BookLength,
    val coverPath: String? = null,
    val publicationStatus: PublicationStatus = PublicationStatus.DRAFT,
    val isReviewed: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
