package com.nedmah.textlector.ui.presentation.reader

import com.nedmah.textlector.domain.model.document.Paragraph

/**
 * Part of the document kept in memory, in pages of [PAGE_SIZE] paragraphs.
 * Immutable: [update] returns a new instance.
 */
data class LoadedParagraphs(
    private val pages: Map<Int, List<Paragraph>> = emptyMap()
) {

    operator fun get(index: Int): Paragraph? =
        pages[index / PAGE_SIZE]?.getOrNull(index % PAGE_SIZE)

    fun missingPages(needed: Set<Int>): Set<Int> = needed - pages.keys

    /** Adds [loaded] pages and drops the ones that are no longer [needed]. */
    fun update(needed: Set<Int>, loaded: Map<Int, List<Paragraph>>): LoadedParagraphs =
        LoadedParagraphs((pages + loaded).filterKeys { it in needed })

    companion object {
        const val PAGE_SIZE = 50

        /** Pages around the visible paragraphs and around the current(being played) one, which may be far away */
        fun neededPages(visible: IntRange, currentIndex: Int, paragraphCount: Int): Set<Int> =
            pagesAround(visible, paragraphCount) +
                    pagesAround(currentIndex..currentIndex, paragraphCount)

        fun paragraphsOf(page: Int): IntRange =
            page * PAGE_SIZE until (page + 1) * PAGE_SIZE

        // plus one page on each side so the text is ready before its scrolled to
        private fun pagesAround(paragraphs: IntRange, paragraphCount: Int): Set<Int> {
            if (paragraphCount <= 0) return emptySet()
            val lastPage = (paragraphCount - 1) / PAGE_SIZE
            val from = (paragraphs.first / PAGE_SIZE - 1).coerceAtLeast(0)
            val to = (paragraphs.last / PAGE_SIZE + 1).coerceAtMost(lastPage)
            return (from..to).toSet()
        }
    }

}
