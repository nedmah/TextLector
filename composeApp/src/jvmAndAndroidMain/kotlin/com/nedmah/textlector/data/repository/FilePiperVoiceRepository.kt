package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.data.download.HttpFileDownloader
import com.nedmah.textlector.data.download.reportDownloadFailure
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.voice.PiperModelPaths
import com.nedmah.textlector.domain.model.voice.PiperStorageUsage
import com.nedmah.textlector.domain.model.voice.PiperVoice
import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.coroutines.cancellation.CancellationException

class FilePiperVoiceRepository(
    filesDir: File
) : PiperVoiceRepository {

    private val modelsDir = File(filesDir, "tts_models").also { it.mkdirs() }
    private val espeakDir = File(modelsDir, "espeak-ng-data")  // keep this file separately bc it duplicates in models
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val downloadMutex = Mutex() // one download at a time bc voices share espeak-ng-data

    private val modelDownloadStateFlows = PiperVoices.all.associate { model ->
        model.id to MutableStateFlow(resolveInitialState(model.id))
    }

    init {
        scope.launch { deleteSharedDataIfUnused() }
    }

    private fun resolveInitialState(id: String): DownloadState {
        val model = PiperVoices.getById(id)
        val onnxFile = File(modelsDir, "${model.modelDirName}/${model.onnxFileName}")
        return if (onnxFile.exists() && espeakDir.exists()) DownloadState.Ready
        else DownloadState.NotDownloaded
    }

    override fun getModelState(id: String): Flow<DownloadState> =
        modelDownloadStateFlows.getValue(id).asStateFlow()

    override fun download(id: String) {
        val stateFlow = modelDownloadStateFlows.getValue(id)
        val current = stateFlow.value
        if (current is DownloadState.Downloading || current is DownloadState.Ready) return
        if (!stateFlow.compareAndSet(current, DownloadState.Downloading(0f))) return

        scope.launch {
            downloadMutex.withLock {
                downloadVoice(PiperVoices.getById(id), stateFlow)
            }
        }
    }

    override fun getModelPath(id: String): PiperModelPaths? {
        val model = PiperVoices.getById(id)
        val modelDir = File(modelsDir, model.modelDirName)
        val onnxFile = File(modelDir, model.onnxFileName)
        val tokensFile = File(modelDir, "tokens.txt")
        if (!onnxFile.exists() || !tokensFile.exists() || !espeakDir.exists()) return null
        return PiperModelPaths(
            onnxPath = onnxFile.absolutePath,
            tokensPath = tokensFile.absolutePath,
            espeakDataPath = espeakDir.absolutePath
        )
    }

    override fun deleteModel(id: String) {
        scope.launch {
            runCatching {
                File(modelsDir, PiperVoices.getById(id).modelDirName).deleteRecursively()
                modelDownloadStateFlows.getValue(id).value = DownloadState.NotDownloaded
                deleteSharedDataIfUnused()
            }.onFailure { CrashReporter.recordException(it, "delete piper voice failed: $id") }
        }
    }

    override suspend fun storageUsage(): PiperStorageUsage = withContext(Dispatchers.IO) {
        PiperStorageUsage(
            voices = PiperVoices.all
                .filter { getModelPath(it.id) != null }
                .associate { it.id to File(modelsDir, it.modelDirName).sizeOnDisk() },
            sharedBytes = espeakDir.sizeOnDisk(),
        )
    }

    override fun isEspeakDataReady(): Boolean = espeakDir.exists()

    private suspend fun downloadVoice(model: PiperVoice, stateFlow: MutableStateFlow<DownloadState>) {
        try {
            val modelDir = File(modelsDir, model.modelDirName).also { it.mkdirs() }

            // espeak-ng-data
            if (!espeakDir.exists()) downloadAndExtractEspeak()

            // tokens.txt (~1KB)
            val tokensFile = File(modelDir, "tokens.txt")
            if (!tokensFile.exists()) {
                HttpFileDownloader.download(model.tokensUrl, tokensFile)
            }

            // .onnx (~63MB)
            val onnxFile = File(modelDir, model.onnxFileName)
            if (!onnxFile.exists()) {
                HttpFileDownloader.download(model.onnxUrl, onnxFile) { downloaded, total ->
                    val expected = if (total > 0) total else model.sizeBytes
                    val fraction = (downloaded.toFloat() / expected).coerceIn(0f, 1f)
                    stateFlow.value = DownloadState.Downloading(0.1f + fraction * 0.9f)
                }
            }

            stateFlow.value = DownloadState.Ready
        } catch (e: CancellationException) {
            stateFlow.value = DownloadState.NotDownloaded
            throw e
        } catch (e: Exception) {
            stateFlow.value = DownloadState.Error(e.message ?: "Download failed")
            reportDownloadFailure(e, "downloadModel failed: ${model.id}")
        }
    }

    private suspend fun downloadAndExtractEspeak() {
        val tarFile = File(modelsDir, "espeak-ng-data.tar.bz2")
        try {
            HttpFileDownloader.download(PiperVoices.ESPEAK_DATA_URL, tarFile)
            extractTarBz2(tarFile, modelsDir)
        } finally {
            tarFile.delete() // no need for that archive now
        }
    }

    private fun extractTarBz2(archive: File, destDir: File) {
        TarArchiveInputStream(
            BZip2CompressorInputStream(
                BufferedInputStream(
                    FileInputStream(archive)
                )
            )
        ).use { tar ->
            var entry = tar.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { tar.copyTo(it) }
                }
                entry = tar.nextEntry
            }
        }
    }

    // espeak-ng-data is shared by all voices and deletes with the last one
    private suspend fun deleteSharedDataIfUnused() {
        downloadMutex.withLock {
            val inUse = modelDownloadStateFlows.values.any {
                it.value is DownloadState.Ready || it.value is DownloadState.Downloading
            }
            if (!inUse && espeakDir.exists()) espeakDir.deleteRecursively()
        }
    }

    private fun File.sizeOnDisk(): Long =
        if (!exists()) 0L else walkTopDown().filter { it.isFile }.sumOf { it.length() }
}