package com.nedmah.textlector.domain.model

sealed class DownloadState {
    data object NotDownloaded : DownloadState()
    data class Downloading(val progress: Float) : DownloadState()  // 0f..1f
    data object Ready : DownloadState()
    data class Error(val message: String) : DownloadState()
}