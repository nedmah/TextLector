package com.nedmah.textlector.common.platform.file

import com.nedmah.textlector.di.IosEngineHolder
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL

actual class FileReader {

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun readPdf(uri: String, onProgress: (Int, Int) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val extractor = IosEngineHolder.pdfExtractor
                    ?: error("PdfTextExtractor not initialized")

                val total = extractor.pageCount(uri)
                if (total == 0) error("Cannot read PDF: $uri")

                val sb = StringBuilder()

                for (i in 0 until total) {
                    val pageText = extractor.extractPage(uri, i)

                    val finalText = if (looksGarbled(pageText))
                        extractor.ocrPage(uri, i)
                    else
                        pageText

                    sb.append(finalText)
                    sb.append("\n\n")
                    onProgress(i + 1, total)
                }

                val result = sb.toString()
                if (result.isBlank()) error("Cannot read PDF: $uri")
                result
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun readBytes(uri: String): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val size = (NSFileManager.defaultManager.attributesOfItemAtPath(uri, null)
                    ?.get(NSFileSize) as? NSNumber)?.longLongValue ?: -1L
                if (size > MAX_IMPORT_FILE_BYTES) throw FileTooLargeException(size)
                val data = NSData.dataWithContentsOfURL(NSURL.fileURLWithPath(uri))
                    ?: error("Cannot read the file")
                data.toByteArray()
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    private fun NSData.toByteArray(): ByteArray =
        ByteArray(length.toInt()).also { bytes ->
            bytes.usePinned { pinned ->
                platform.posix.memcpy(pinned.addressOf(0), this.bytes, this.length)
            }
        }

    /**
     * counts single letters percentage
     */
    private fun looksGarbled(text: String): Boolean {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size < 15) return false  // too few words
        val singleLetterWords = words.count { it.length == 1 && it[0].isLetter() }
        return singleLetterWords.toFloat() / words.size > 0.15f
    }
}