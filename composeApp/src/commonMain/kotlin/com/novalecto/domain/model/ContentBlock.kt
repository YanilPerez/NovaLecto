package com.novalecto.domain.model

enum class ContentBlockType {
    TEXT,
    IMAGE,
    SUBTITLE,
}

data class ContentBlock(
    val id: Long = 0L,
    val chapterId: Long,
    val blockOrder: Int,
    val blockType: ContentBlockType,
    val textContent: String? = null,
    val imagePath: String? = null,
    val caption: String? = null,
)
