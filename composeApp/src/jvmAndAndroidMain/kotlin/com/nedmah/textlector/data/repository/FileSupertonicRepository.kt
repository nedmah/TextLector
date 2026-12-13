package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.data.download.HttpFileDownloader
import com.nedmah.textlector.data.download.reportDownloadFailure
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.SupertonicModel
import com.nedmah.textlector.domain.model.SupertonicModelPaths
import com.nedmah.textlector.domain.repository.SupertonicRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

class FileSupertonicRepository(
    filesDir: File
) : SupertonicRepository {

    private val modelDir = File(filesDir, SupertonicModel.DIR_NAME)
    private val legacyDir = File(filesDir, SupertonicModel.LEGACY_DIR_NAME)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val filesMutex = Mutex() // delete and download never run at the same time

    private val _downloadState = MutableStateFlow<DownloadState>(
        if (isComplete()) DownloadState.Ready else DownloadState.NotDownloaded
    )

    override val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    init {
        // supertonic-kmp model (app <= 1.3.0) is incompatible with sherpa-onnx
        scope.launch { if (legacyDir.exists()) legacyDir.deleteRecursively() }
    }

    override fun download() {
        val current = _downloadState.value
        if (current is DownloadState.Downloading || current is DownloadState.Ready) return
        if (!_downloadState.compareAndSet(current, DownloadState.Downloading(0f))) return

        scope.launch { filesMutex.withLock { downloadFiles() } }
    }

    override suspend fun sizeOnDisk(): Long = withContext(Dispatchers.IO) {
        if (!modelDir.exists()) 0L
        else modelDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private suspend fun downloadFiles() {
        try {
            modelDir.mkdirs()
            var completedBytes = 0L
            for (file in SupertonicModel.files) {
                val dest = File(modelDir, file.name)
                if (!dest.exists()) {
                    HttpFileDownloader.download(file.url, dest) { downloaded, _ ->
                        _downloadState.value = progressOf(completedBytes + downloaded)
                    }
                }
                completedBytes += dest.length()
            }
            _downloadState.value = DownloadState.Ready
        } catch (e: CancellationException) {
            _downloadState.value = DownloadState.NotDownloaded
            throw e
        } catch (e: Exception) {
            reportDownloadFailure(e, "Supertonic download failed")
            _downloadState.value = DownloadState.Error(e.message ?: "Download failed")
        }
    }

    override fun deleteModel() {
        _downloadState.value = DownloadState.NotDownloaded // engine stops using the files right away
        scope.launch { filesMutex.withLock { modelDir.deleteRecursively() } }
    }

    override fun getModelPaths(): SupertonicModelPaths? =
        if (_downloadState.value is DownloadState.Ready && isComplete()) SupertonicModel.paths(modelDir.absolutePath) else null

    private fun progressOf(bytes: Long) = DownloadState.Downloading(
        (bytes.toFloat() / SupertonicModel.totalBytes).coerceIn(0f, 1f)
    )

    private fun isComplete(): Boolean =
        SupertonicModel.files.all { File(modelDir, it.name).exists() }

}