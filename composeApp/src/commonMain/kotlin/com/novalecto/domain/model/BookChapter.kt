package com.novalecto.domain.model

data class BookChapter(
    val id: Long = 0L,
    val bookId: Long,
    val chapterNumber: Int,
    val title: String,
)
