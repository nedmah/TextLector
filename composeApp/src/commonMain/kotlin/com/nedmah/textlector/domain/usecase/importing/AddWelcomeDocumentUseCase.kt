package com.nedmah.textlector.domain.usecase.importing

import com.benasher44.uuid.uuid4
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.document.ProcessedDocument
import com.nedmah.textlector.domain.model.document.SourceType
import com.nedmah.textlector.domain.repository.DocumentRepository
import com.nedmah.textlector.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import textlector.composeapp.generated.resources.Res
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

class AddWelcomeDocumentUseCase(
    private val preferencesRepository: PreferencesRepository,
    private val documentRepository: DocumentRepository,
    private val saveDocumentUseCase: SaveDocumentUseCase,
) {

    private companion object {
        val WELCOME_LANGUAGES =
            setOf("en", "ru", "de", "es", "fr", "it", "pt", "uk", "pl", "tr", "nl", "zh", "ja")
        const val DEFAULT_LANGUAGE = "en"
    }

    suspend operator fun invoke() {
        if (!preferencesRepository.claimWelcomeDocument()) return
        if (documentRepository.getAllDocuments().first().isNotEmpty()) return
        try {
            val language = preferencesRepository.getPreferences().first().language
            val processed = buildWelcomeDocument(readWelcomeText(language))
            saveDocumentUseCase(processed.document, processed.paragraphs).getOrThrow()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            CrashReporter.recordException(e, "Welcome document was not added")
        }
    }

    private suspend fun readWelcomeText(language: String): String {
        val fileLanguage = language.takeIf { it in WELCOME_LANGUAGES } ?: DEFAULT_LANGUAGE
        return Res.readBytes("files/welcome_$fileLanguage.txt").decodeToString()
    }

}

internal fun buildWelcomeDocument(text: String): ProcessedDocument {
    val blocks = text.replace("\r\n", "\n")
        .split("\n\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val title = blocks.first()
    val body = blocks.drop(1)
    val wordCount = body.sumOf { it.split(Regex("\\s+")).size }
    val now = Clock.System.now().toEpochMilliseconds()
    val documentId = uuid4().toString()

    val document = Document(
        id = documentId,
        title = title,
        sourceType = SourceType.Manual,
        createdAt = now,
        lastOpenedAt = now,
        isFavorite = false,
        wordCount = wordCount,
        estimatedReadingMinutes = wordCount / 200,
        totalParagraphs = body.size,
        lastParagraphIndex = 0,
    )
    val paragraphs = body.mapIndexed { index, paragraphText ->
        Paragraph(
            id = uuid4().toString(),
            documentId = documentId,
            index = index,
            text = paragraphText,
        )
    }
    return ProcessedDocument(document, paragraphs)
}