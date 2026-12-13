package com.nedmah.textlector.common.platform.file

import android.content.Context
import androidx.core.net.toUri
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

actual class FileReader(private val context: Context) {

    actual suspend fun readPdf(uri: String, onProgress: (Int, Int) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                PDFBoxResourceLoader.init(context)
                openStream(uri).use { input ->
                    // scratch data goes to a temp file instead of the heap
                    PDDocument.load(input, pdfMemoryUsage()).use { document ->
                        extractText(document, onProgress)
                    }
                }
            }
        }

    actual suspend fun readBytes(uri: String): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val size = fileSize(uri)
                if (size > MAX_IMPORT_FILE_BYTES) throw FileTooLargeException(size)
                openStream(uri).use { it.readBytes() }
            }
        }

    private fun extractText(document: PDDocument, onProgress: (Int, Int) -> Unit): String {
        val totalPages = document.numberOfPages
        val stripper = PDFTextStripper()
        return buildString {
            for (page in 1..totalPages) {
                stripper.startPage = page
                stripper.endPage = page
                append(stripper.getText(document))
                onProgress(page, totalPages)
            }
        }
    }

    private fun openStream(uri: String): InputStream =
        context.contentResolver.openInputStream(uri.toUri()) ?: error("Cannot open the file")

    // -1 when the provider doesn't report a size; the read is attempted then
    private fun fileSize(uri: String): Long =
        runCatching {
            context.contentResolver.openAssetFileDescriptor(uri.toUri(), "r")?.use { it.length }
        }.getOrNull() ?: -1L

    private fun pdfMemoryUsage(): MemoryUsageSetting =
        MemoryUsageSetting.setupTempFileOnly().setTempDir(context.cacheDir)

}