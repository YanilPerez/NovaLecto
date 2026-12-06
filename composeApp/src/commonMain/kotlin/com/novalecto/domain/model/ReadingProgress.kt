package com.novalecto.domain.model

data class ReadingProgress(
    val id: Long = 0L,
    val profileId: Long,
    val bookId: Long,
    val currentChapterId: Long? = null,
    val currentBlockId: Long? = null,
    val progressPercent: Double = 0.0,
    val readingSeconds: Long = 0L,
    val isCompleted: Boolean = false,
    val lastReadAt: Long,
    val completedAt: Long? = null,
)
