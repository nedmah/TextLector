package com.nedmah.textlector.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.nedmah.textlector.db.LectorDatabase
import com.nedmah.textlector.domain.model.document.Paragraph
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParagraphRepositoryImplTest {

    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private lateinit var repository: ParagraphRepositoryImpl

    @BeforeTest
    fun createDatabase() {
        LectorDatabase.Schema.create(driver)
        repository = ParagraphRepositoryImpl(LectorDatabase(driver).paragraphQueries)

        runBlocking {
            repository.saveParagraphs(paragraphs("first", count = 3)).getOrThrow()
            repository.saveParagraphs(paragraphs("second", count = 2)).getOrThrow()
        }
    }

    @AfterTest
    fun closeDatabase() {
        driver.close()
    }

    @Test
    fun countsOnlyParagraphsOfTheDocument() = runBlocking<Unit> {
        assertEquals(3, repository.countParagraphs("first"))
        assertEquals(2, repository.countParagraphs("second"))
        assertEquals(0, repository.countParagraphs("unknown"))
    }

    @Test
    fun returnsTextByDocumentAndIndex() = runBlocking<Unit> {
        assertEquals("first 0", repository.getParagraphText("first", 0))
        assertEquals("first 2", repository.getParagraphText("first", 2))
        assertEquals("second 1", repository.getParagraphText("second", 1))
    }

    @Test
    fun returnsNullOutsideTheDocument() = runBlocking<Unit> {
        assertNull(repository.getParagraphText("first", 3))
        assertNull(repository.getParagraphText("first", -1))
        assertNull(repository.getParagraphText("unknown", 0))
    }

    @Test
    fun returnsParagraphsInRange() = runBlocking<Unit> {
        assertEquals(listOf("first 0", "first 1"), repository.getParagraphs("first", 0..1).map { it.text })
        assertEquals(listOf("first 2"), repository.getParagraphs("first", 2..10).map { it.text })
        assertEquals(emptyList(), repository.getParagraphs("unknown", 0..10))
    }

    private fun paragraphs(documentId: String, count: Int): List<Paragraph> =
        List(count) { index ->
            Paragraph(
                id = "$documentId-$index",
                documentId = documentId,
                index = index,
                text = "$documentId $index"
            )
        }
}