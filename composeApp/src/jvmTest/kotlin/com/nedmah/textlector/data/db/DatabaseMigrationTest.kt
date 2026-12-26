package com.nedmah.textlector.data.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.nedmah.textlector.db.LectorDatabase
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val SchemaV1 = "src/commonMain/sqldelight/databases/1.db"

class DatabaseMigrationTest {

    private lateinit var dbFile: File
    private val url get() = "jdbc:sqlite:${dbFile.absolutePath}"

    @BeforeTest
    fun createVersion1Database() {
        dbFile = File.createTempFile("lector", ".db")
        File(SchemaV1).copyTo(dbFile, overwrite = true)

        connect { connection ->
            connection.execute("PRAGMA user_version = 1")
            connection.insertDocument("first", lastParagraphIndex = 2)
            connection.insertDocument("second", lastParagraphIndex = 0)
            connection.insertParagraphs("first", count = 3)
            connection.insertParagraphs("second", count = 2)
            connection.insertParagraphs("deleted", count = 4)
        }
    }

    @AfterTest
    fun deleteDatabase() {
        dbFile.delete()
    }

    @Test
    fun migrationKeepsDocumentsAndTheirParagraphs() = withDatabase { database ->
        val first = database.documentQueries.selectById("first").executeAsOne()

        assertEquals(2, database.documentQueries.selectAll().executeAsList().size)
        assertEquals(2L, first.last_paragraph_index)
        assertEquals(1L, first.is_favorite)
        assertEquals(listOf("first 0", "first 1", "first 2"), database.paragraphTexts("first"))
        assertEquals(listOf("second 0", "second 1"), database.paragraphTexts("second"))
    }

    @Test
    fun migrationRemovesParagraphsOfDeletedDocuments() = withDatabase { database ->
        assertEquals(emptyList(), database.paragraphTexts("deleted"))
    }

    @Test
    fun migrationReplacesParagraphIndex() {
        withDatabase { }

        connect { connection ->
            val sql = "SELECT name FROM sqlite_master " +
                    "WHERE type = 'index' AND tbl_name = 'paragraph' AND name LIKE 'idx_%'"
            val indexes = connection.createStatement().use { statement ->
                val rows = statement.executeQuery(sql)
                buildList { while (rows.next()) add(rows.getString(1)) }
            }
            assertEquals(listOf("idx_paragraph_document_index"), indexes)
        }
    }

    @Test
    fun deletingDocumentRemovesOnlyItsParagraphs() = withDatabase { database ->
        database.documentQueries.deleteById("first")

        assertEquals(emptyList(), database.paragraphTexts("first"))
        assertEquals(2, database.paragraphTexts("second").size)
    }

    private fun withDatabase(block: (LectorDatabase) -> Unit) {
        val driver = JdbcSqliteDriver(url = url, properties = Properties(), schema = LectorDatabase.Schema)
        driver.use { driver ->
            block(LectorDatabase(driver))
        }
    }

    private fun connect(block: (Connection) -> Unit) {
        DriverManager.getConnection(url).use(block)
    }

    private fun LectorDatabase.paragraphTexts(documentId: String): List<String> =
        paragraphQueries.selectRange(documentId, 0, 100).executeAsList().map { it.text }

    private fun Connection.insertDocument(id: String, lastParagraphIndex: Int) = execute(
        "INSERT INTO document(id, title, source_type, created_at, is_favorite, word_count, " +
                "estimated_reading_minutes, last_opened_at, total_paragraphs, last_paragraph_index) " +
                "VALUES ('$id', '$id', 'MANUAL', 1, 1, 10, 1, 1, 3, $lastParagraphIndex)"
    )

    private fun Connection.insertParagraphs(documentId: String, count: Int) = repeat(count) { index ->
        execute(
            "INSERT INTO paragraph(id, document_id, index_in_doc, text) " +
                    "VALUES ('$documentId-$index', '$documentId', $index, '$documentId $index')"
        )
    }

    private fun Connection.execute(sql: String) {
        createStatement().use { it.executeUpdate(sql) }
    }
}