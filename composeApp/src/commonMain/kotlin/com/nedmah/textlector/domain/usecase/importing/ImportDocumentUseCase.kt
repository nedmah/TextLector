package com.nedmah.textlector.domain.usecase.importing

import com.benasher44.uuid.uuid4
import com.fleeksoft.io.exception.OutOfMemoryError
import com.nedmah.textlector.common.platform.file.FileReader
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.model.document.ImportProgress
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.document.ProcessedDocument
import com.nedmah.textlector.domain.model.document.SourceType
import com.nedmah.textlector.domain.parser.EpubParser
import com.nedmah.textlector.domain.parser.Fb2Parser
import com.nedmah.textlector.domain.parser.TextDecoder
import com.nedmah.textlector.domain.parser.TextSegmenter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class ImportDocumentUseCase(
    private val fileReader: FileReader,
) {

    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke(
        uri: String,
        title: String,
        type: SourceType
    ): Flow<ImportProgress> = callbackFlow {
        val typeName = type::class.simpleName
        try {
            val text: String
            val resolvedTitle: String

            when (type) {
                is SourceType.Pdf -> {
                    resolvedTitle = title
                    text = fileReader.readPdf(uri) { current, total ->
                        trySend(ImportProgress.Processing(current, total))
                    }.getOrThrow()
                }

                is SourceType.Txt -> {
                    text = TextDecoder.decode(fileReader.readBytes(uri).getOrThrow())
                    resolvedTitle = title
                }

                is SourceType.Fb2 -> {
                    val bytes = fileReader.readBytes(uri).getOrThrow()
                    trySend(ImportProgress.Segmenting)
                    val result = Fb2Parser.parse(bytes)
                    resolvedTitle = result.title
                    text = result.text
                }

                is SourceType.Epub -> {
                    val bytes = fileReader.readBytes(uri).getOrThrow()
                    trySend(ImportProgress.Segmenting)
                    val result = EpubParser.parse(bytes)
                    resolvedTitle = result.title
                    text = result.text
                }

                else -> error("Unsupported type: $type")
            }

            val segments = TextSegmenter.segment(text)
            val documentId = uuid4().toString()

            val document = Document(
                id = documentId,
                title = resolvedTitle,
                sourceType = type,
                createdAt = Clock.System.now().toEpochMilliseconds(),
                lastOpenedAt = Clock.System.now().toEpochMilliseconds(),
                isFavorite = false,
                wordCount = text.split(Regex("\\s+")).size,
                estimatedReadingMinutes = text.split(Regex("\\s+")).size / 200,
                totalParagraphs = segments.size,
                lastParagraphIndex = 0
            )

            val paragraphs = segments.mapIndexed { index, paragraphText ->
                Paragraph(
                    id = uuid4().toString(),
                    documentId = documentId,
                    index = index,
                    text = paragraphText
                )
            }

            send(ImportProgress.Success(ProcessedDocument(document, paragraphs)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            // getOrThrow() rethrows it from the reader; without this the app crashed
            CrashReporter.recordException(e, "Import out of memory: type=$typeName")
            send(ImportProgress.Error("The file is too large to import"))
        } catch (e: Exception) {
            CrashReporter.recordException(e, "Import failed: type=$typeName")
            send(ImportProgress.Error(e.message ?: "Import failed"))
        }
        close()
    }.flowOn(Dispatchers.Default)
}