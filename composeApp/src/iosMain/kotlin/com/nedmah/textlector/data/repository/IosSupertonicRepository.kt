@file:OptIn(ExperimentalForeignApi::class)

package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.data.util.directorySize
import com.nedmah.textlector.di.IosEngineHolder
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.SupertonicModel
import com.nedmah.textlector.domain.model.SupertonicModelPaths
import com.nedmah.textlector.domain.repository.SupertonicRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSFileType
import platform.Foundation.NSFileTypeDirectory
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class IosSupertonicRepository : SupertonicRepository {

    private val fileManager = NSFileManager.defaultManager
    // Documents path changes on every reinstall, so it's resolved at runtime, never stored
    private val documentsDir = NSSearchPathForDirectoriesInDomains(
        NSDocumentDirectory, NSUserDomainMask, true
    ).first() as String
    private val modelDir = "$documentsDir/${SupertonicModel.DIR_NAME}"
    private val legacyDir = "$documentsDir/${SupertonicModel.LEGACY_DIR_NAME}"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val filesMutex = Mutex() // delete and download never run at the same time

    private val _downloadState = MutableStateFlow(
        if (isComplete()) DownloadState.Ready else DownloadState.NotDownloaded
    )
    override val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    init {
        // supertonic-kmp model (app <= 1.3.0) is incompatible with sherpa-onnx
        scope.launch {
            if (fileManager.fileExistsAtPath(legacyDir)) fileManager.removeItemAtPath(legacyDir, null)
        }
    }

    override fun download() {
        val current = _downloadState.value
        if (current is DownloadState.Downloading || current is DownloadState.Ready) return
        if (!_downloadState.compareAndSet(current, DownloadState.Downloading(0f))) return

        scope.launch { filesMutex.withLock { downloadFiles() } }
    }

    override suspend fun sizeOnDisk(): Long = withContext(Dispatchers.Default) {
        fileManager.directorySize(modelDir)
    }

    private suspend fun downloadFiles() {
        try {
            fileManager.createDirectoryAtPath(modelDir, true, null, null)
            var completedBytes = 0L
            for (file in SupertonicModel.files) {
                val dest = "$modelDir/${file.name}"
                if (!fileManager.fileExistsAtPath(dest)) {
                    val base = completedBytes
                    downloadFile(file.url, dest) { progress ->
                        _downloadState.value = progressOf(base + (progress * file.approxSizeBytes).toLong())
                    }
                }
                completedBytes += file.approxSizeBytes
            }
            _downloadState.value = DownloadState.Ready
        } catch (e: CancellationException) {
            _downloadState.value = DownloadState.NotDownloaded
            throw e
        } catch (e: Exception) {
            CrashReporter.recordException(e, "Supertonic download failed")
            _downloadState.value = DownloadState.Error(e.message ?: "Download failed")
        }
    }

    override fun deleteModel() {
        _downloadState.value = DownloadState.NotDownloaded // engine stops using the files right away
        scope.launch { filesMutex.withLock { fileManager.removeItemAtPath(modelDir, null) } }
    }

    override fun getModelPaths(): SupertonicModelPaths? =
        if (_downloadState.value is DownloadState.Ready && isComplete()) SupertonicModel.paths(modelDir) else null

    private fun isComplete(): Boolean =
        SupertonicModel.files.all { fileManager.fileExistsAtPath("$modelDir/${it.name}") }

    private suspend fun downloadFile(
        url: String,
        destPath: String,
        onProgress: (Float) -> Unit,
    ) = suspendCancellableCoroutine { cont ->
        val downloader = IosEngineHolder.fileDownloader
        if (downloader == null) {
            cont.resumeWithException(IllegalStateException("FileDownloader not initialized"))
            return@suspendCancellableCoroutine
        }
        downloader.downloadFile(
            url = url,
            destPath = destPath,
            onProgress = onProgress,
            onComplete = { success ->
                if (!cont.isActive) return@downloadFile
                if (success) cont.resume(Unit)
                else cont.resumeWithException(Exception("Download failed: $url"))
            },
        )
    }

    private fun progressOf(bytes: Long) = DownloadState.Downloading(
        (bytes.toFloat() / SupertonicModel.totalBytes).coerceIn(0f, 1f)
    )
}