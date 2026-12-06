package com.novalecto.presentation.reader

import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.ChapterWithBlocks
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.ContentBlockType
import com.novalecto.domain.model.ReadingProgressCalculator
import com.novalecto.domain.model.SpanishWordNormalizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WordSelectionAndProgressTest {

    @Test
    fun extractWordAtHandlesAccentsAndAdjacentPunctuation() {
        val sample = "Las constelaciones, al caer el crepúsculo, brillaban."
        val indexInConstelaciones = sample.indexOf("constelaciones") + 4
        val extracted = extractWordAt(sample, indexInConstelaciones)
        assertNotNull(extracted)
        assertEquals("constelaciones", extracted.first)

        val commaIndex = sample.indexOf(",")
        val nearPunctuation = extractWordAt(sample, commaIndex)
        assertNotNull(nearPunctuation)
        assertEquals("constelaciones", nearPunctuation.first)

        val crepusculoIdx = sample.indexOf("crepúsculo") + 3
        val accentExtracted = extractWordAt(sample, crepusculoIdx)
        assertNotNull(accentExtracted)
        assertEquals("crepúsculo", accentExtracted.first)
        assertEquals("crepusculo", SpanishWordNormalizer.normalize(accentExtracted.first))

        assertNull(extractWordAt("   ", 1))
    }

    @Test
    fun readingProgressCalculatorAdaptsToBlocksAndClampsFontSize() {
        val chapters = listOf(
            ChapterWithBlocks(
                chapter = BookChapter(id = 1L, bookId = 1L, chapterNumber = 1, title = "Cap 1"),
                blocks = listOf(
                    ContentBlock(id = 10L, chapterId = 1L, blockOrder = 1, blockType = ContentBlockType.SUBTITLE, textContent = "Sub"),
                    ContentBlock(id = 11L, chapterId = 1L, blockOrder = 2, blockType = ContentBlockType.TEXT, textContent = "Texto 1"),
                ),
            ),
            ChapterWithBlocks(
                chapter = BookChapter(id = 2L, bookId = 1L, chapterNumber = 2, title = "Cap 2"),
                blocks = listOf(
                    ContentBlock(id = 20L, chapterId = 2L, blockOrder = 1, blockType = ContentBlockType.TEXT, textContent = "Texto 2"),
                    ContentBlock(id = 21L, chapterId = 2L, blockOrder = 2, blockType = ContentBlockType.IMAGE, imagePath = "img"),
                ),
            ),
        )

        assertEquals(25.0, ReadingProgressCalculator.computePercent(chapters, 0, 10L))
        assertEquals(50.0, ReadingProgressCalculator.computePercent(chapters, 0, 11L))
        assertEquals(75.0, ReadingProgressCalculator.computePercent(chapters, 1, 20L))
        assertEquals(100.0, ReadingProgressCalculator.computePercent(chapters, 1, 21L))

        assertEquals(ReadingProgressCalculator.MIN_FONT_SIZE_SP, ReadingProgressCalculator.clampFontSize(8))
        assertEquals(ReadingProgressCalculator.MAX_FONT_SIZE_SP, ReadingProgressCalculator.clampFontSize(40))
        assertTrue(ReadingProgressCalculator.clampFontSize(20) == 20)
    }
}
