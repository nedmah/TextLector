package com.nedmah.textlector.ui.presentation.import_from

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.document.ImportProgress
import com.nedmah.textlector.domain.model.document.ProcessedDocument

data class ImportState(
    val manualText: String = "",
    val urlText: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val urlError: String? = null,
    val showUrlSheet: Boolean = false,
    val importProgress: ImportProgress? = null,
    val processedDocument: ProcessedDocument? = null,
    val shouldLaunchCamera: Boolean = false,
    val showOcrDownloadDialog: Boolean = false,
    val ocrDataState: DownloadState = DownloadState.NotDownloaded,
) {
}
