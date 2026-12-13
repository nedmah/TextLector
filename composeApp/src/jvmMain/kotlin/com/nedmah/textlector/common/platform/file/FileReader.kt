package com.nedmah.textlector.common.platform.file

import com.nedmah.textlector.common.platform.logging.CrashReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.text.PDFTextStripper
import java.io.File

actual class FileReader {

    actual suspend fun readPdf(
        uri: String,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(File(uri), MemoryUsageSetting.setupTempFileOnly()).use { document ->
                val totalPages = document.numberOfPages
                val stripper = PDFTextStripper()
                buildString {
                    for (page in 1..totalPages) {
                        stripper.startPage = page
                        stripper.endPage = page
                        append(stripper.getText(document))
                        onProgress(page, totalPages)
                    }
                }
            }
        }
    }

    actual suspend fun readBytes(uri: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(uri)
            if (file.length() > MAX_IMPORT_FILE_BYTES) throw FileTooLargeException(file.length())
            file.readBytes()
        }
    }
}