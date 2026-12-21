package com.nedmah.textlector.common.share

import com.nedmah.textlector.common.platform.share.SharedContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SharedContentTest {

    @Test
    fun bareUrlIsALink() {
        assertEquals(
            SharedContent.Link("https://example.com/article"),
            SharedContent.fromSharedText("https://example.com/article"),
        )
    }

    @Test
    fun titleAroundUrlIsStillALink() {
        assertEquals(
            SharedContent.Link("https://example.com/a?b=1"),
            SharedContent.fromSharedText("Great article\nhttps://example.com/a?b=1"),
        )
    }

    @Test
    fun trailingPunctuationIsNotPartOfTheUrl() {
        assertEquals(
            SharedContent.Link("https://example.com/a"),
            SharedContent.fromSharedText("Read this: https://example.com/a."),
        )
    }

    @Test
    fun longTextWithALinkInsideIsText() {
        val text = "word ".repeat(60) + "https://example.com"
        assertEquals(SharedContent.Text(text.trim()), SharedContent.fromSharedText(text))
    }

    @Test
    fun textWithoutUrlIsText() {
        assertEquals(SharedContent.Text("Hello there"), SharedContent.fromSharedText("  Hello there "))
    }

    @Test
    fun blankTextIsIgnored() {
        assertNull(SharedContent.fromSharedText("   "))
    }
}