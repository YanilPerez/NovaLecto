package com.novalecto.domain.model

data class ChapterWithBlocks(
    val chapter: BookChapter,
    val blocks: List<ContentBlock>,
)

data class ReadingPreferences(
    val fontSizeSp: Int,
    val lastOpenedBookId: Long?,
)

data class OpenedBookSession(
    val book: Book,
    val chapters: List<ChapterWithBlocks>,
    val initialChapterIndex: Int,
    val initialBlockId: Long?,
    val progress: ReadingProgress?,
    val preferences: ReadingPreferences,
)

object ReadingProgressCalculator {
    const val MIN_FONT_SIZE_SP = 14
    const val MAX_FONT_SIZE_SP = 28
    const val FONT_STEP_SP = 2
    const val DEFAULT_FONT_SIZE_SP = 18

    fun clampFontSize(fontSizeSp: Int): Int =
        fontSizeSp.coerceIn(MIN_FONT_SIZE_SP, MAX_FONT_SIZE_SP)

    fun computePercent(
        chapters: List<ChapterWithBlocks>,
        chapterIndex: Int,
        blockId: Long?,
    ): Double {
        if (chapters.isEmpty()) return 0.0
        val totalBlocks = chapters.sumOf { it.blocks.size.coerceAtLeast(1) }
        if (totalBlocks <= 0) return 0.0

        val safeChapterIndex = chapterIndex.coerceIn(0, chapters.lastIndex)
        var visitedBlocks = 0
        for (i in 0 until safeChapterIndex) {
            visitedBlocks += chapters[i].blocks.size.coerceAtLeast(1)
        }

        val currentChapter = chapters[safeChapterIndex]
        val blockIndexInChapter = if (blockId != null && currentChapter.blocks.isNotEmpty()) {
            currentChapter.blocks.indexOfFirst { it.id == blockId }.coerceAtLeast(0)
        } else {
            0
        }
        visitedBlocks += (blockIndexInChapter + 1)
        return ((visitedBlocks.toDouble() / totalBlocks.toDouble()) * 100.0).coerceIn(1.0, 100.0)
    }
}
