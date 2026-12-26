package com.nedmah.textlector.ui.presentation.reader

import com.nedmah.textlector.domain.model.document.Paragraph
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LoadedParagraphsTest {

    private fun neededPages(visible: IntRange, currentIndex: Int): Set<Int> =
        LoadedParagraphs.neededPages(visible, currentIndex, paragraphCount = 1000)

    private fun page(number: Int): List<Paragraph> =
        LoadedParagraphs.paragraphsOf(number).map { index ->
            Paragraph(id = "$index", documentId = "doc", index = index, text = "text $index")
        }

    @Test
    fun returnsParagraphByItsIndexInTheDocument() {
        val loaded = LoadedParagraphs().update(needed = setOf(2), loaded = mapOf(2 to page(2)))

        assertNull(loaded[99])
        assertEquals("text 100", loaded[100]?.text)
        assertEquals("text 149", loaded[149]?.text)
        assertNull(loaded[150])
    }

    @Test
    fun lastPageMayBeIncomplete() {
        val loaded = LoadedParagraphs().update(needed = setOf(1), loaded = mapOf(1 to page(1).take(10)))

        assertEquals("text 59", loaded[59]?.text)
        assertNull(loaded[60])
    }

    @Test
    fun updateKeepsNeededPagesAndDropsTheRest() {
        val loaded = LoadedParagraphs()
            .update(needed = setOf(1, 2), loaded = mapOf(1 to page(1), 2 to page(2)))
            .update(needed = setOf(2, 3), loaded = mapOf(3 to page(3)))

        assertNull(loaded[50])
        assertEquals("text 100", loaded[100]?.text)
        assertEquals("text 150", loaded[150]?.text)
    }

    @Test
    fun missingPagesSkipsLoadedOnes() {
        val loaded = LoadedParagraphs().update(needed = setOf(1), loaded = mapOf(1 to page(1)))

        assertEquals(setOf(0, 2), loaded.missingPages(setOf(0, 1, 2)))
    }

    @Test
    fun neededPagesCoverOnePageOnEachSide() {
        assertEquals(setOf(1, 2, 3), neededPages(visible = 120..130, currentIndex = 125))
        assertEquals(setOf(1, 2, 3, 4), neededPages(visible = 140..160, currentIndex = 145))
    }

    @Test
    fun neededPagesStayInsideTheDocument() {
        assertEquals(setOf(0, 1), neededPages(visible = 0..10, currentIndex = 0))
        assertEquals(setOf(18, 19), neededPages(visible = 990..999, currentIndex = 999))
        assertEquals(emptySet(), LoadedParagraphs.neededPages(0..0, currentIndex = 0, paragraphCount = 0))
    }

    @Test
    fun neededPagesIncludeTheCurrentParagraphFarAway() {
        assertEquals(setOf(0, 1, 17, 18, 19), neededPages(visible = 0..10, currentIndex = 900))
    }
}