package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.data.util.directorySize
import com.nedmah.textlector.di.IosEngineHolder
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperModelPaths
import com.nedmah.textlector.domain.model.PiperStorageUsage
import com.nedmah.textlector.domain.model.PiperVoice
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUserDomainMask
import platform.Foundation.downloadTaskWithURL
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalForeignApi::class)
class IosPiperVoiceRepository : PiperVoiceRepository {

    private val fileManager = NSFileManager.defaultManager
    private val docsDir = fileManager
        .URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
        .first() as NSURL
    private val modelsDir = docsDir.URLByAppendingPathComponent("tts_models")!!
    private val espeakDir = modelsDir.URLByAppendingPathComponent("espeak-ng-data")!!
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val downloadMutex = Mutex() // one download at a time bc voices share espeak-ng-data

    private val stateFlows = PiperVoices.all.associate { model ->
        model.id to MutableStateFlow(resolveInitialState(model.id))
    }

    init {
        fileManager.createDirectoryAtURL(modelsDir, true, null, null)
        scope.launch { deleteSharedDataIfUnused() }
    }

    private fun resolveInitialState(id: String): DownloadState {
        val model = PiperVoices.getById(id)
        val onnxFile = modelsDir
            .URLByAppendingPathComponent(model.modelDirName)!!
            .URLByAppendingPathComponent(model.onnxFileName)!!

        return if (fileManager.fileExistsAtPath(onnxFile.path!!)) DownloadState.Ready
        else DownloadState.NotDownloaded
    }

    override fun getModelState(id: String): Flow<DownloadState> =
        stateFlows.getValue(id).asStateFlow()

    override fun download(id: String) {
        val stateFlow = stateFlows.getValue(id)
        val current = stateFlow.value
        if (current is DownloadState.Downloading || current is DownloadState.Ready) return
        if (!stateFlow.compareAndSet(current, DownloadState.Downloading(0f))) return

        scope.launch {
            downloadMutex.withLock {
                downloadVoice(PiperVoices.getById(id), stateFlow)
            }
        }
    }

    private suspend fun downloadVoice(model: PiperVoice, stateFlow: MutableStateFlow<DownloadState>) {
        try {
            val modelDir = modelsDir.URLByAppendingPathComponent(model.modelDirName)!!
            fileManager.createDirectoryAtURL(modelDir, true, null, null)

            // espeak-ng-data
            if (!fileManager.fileExistsAtPath(espeakDir.path!!)) {
                downloadFile(PiperVoices.ESPEAK_DATA_URL, modelsDir, "espeak-ng-data.tar.bz2")
                val tarPath = modelsDir.URLByAppendingPathComponent("espeak-ng-data.tar.bz2")!!.path!!
                val extracted = IosEngineHolder.tarExtractor?.extractTarBz2(
                    archivePath = tarPath,
                    destPath = modelsDir.path!!
                ) ?: false
                fileManager.removeItemAtPath(tarPath, null)
            }

            val tokensFile = modelDir.URLByAppendingPathComponent("tokens.txt")!!
            if (!fileManager.fileExistsAtPath(tokensFile.path!!)) {
                downloadFile(model.tokensUrl, modelDir, "tokens.txt")
            }

            val onnxFile = modelDir.URLByAppendingPathComponent(model.onnxFileName)!!
            if (!fileManager.fileExistsAtPath(onnxFile.path!!)) {
                stateFlow.value = DownloadState.Downloading(0.1f)
                downloadOnnxWithProgress(
                    url = model.onnxUrl,
                    destPath = onnxFile.path!!
                ) { progress ->
                    stateFlow.value = DownloadState.Downloading(0.1f + progress * 0.9f)
                }
            }

            stateFlow.value = DownloadState.Ready
        } catch (e: CancellationException) {
            stateFlow.value = DownloadState.NotDownloaded
            throw e
        } catch (e: Exception) {
            stateFlow.value = DownloadState.Error(e.message ?: "Download failed")
            CrashReporter.recordException(e, "downloadModel failed: ${model.id}")
        }
    }

    override fun getModelPath(id: String): PiperModelPaths? {
        val model = PiperVoices.getById(id)
        val modelDir = modelsDir.URLByAppendingPathComponent(model.modelDirName)!!
        val onnxFile = modelDir.URLByAppendingPathComponent(model.onnxFileName)!!
        val tokensFile = modelDir.URLByAppendingPathComponent("tokens.txt")!!
        if (!fileManager.fileExistsAtPath(onnxFile.path!!) ||
            !fileManager.fileExistsAtPath(tokensFile.path!!)) return null
        return PiperModelPaths(
            onnxPath = onnxFile.path!!,
            tokensPath = tokensFile.path!!,
            espeakDataPath = espeakBundlePath()
        )
    }

    override fun deleteModel(id: String) {
        scope.launch {
            runCatching {
                val modelDir = modelsDir.URLByAppendingPathComponent(PiperVoices.getById(id).modelDirName)!!
                fileManager.removeItemAtURL(modelDir, null)
                stateFlows.getValue(id).value = DownloadState.NotDownloaded
                deleteSharedDataIfUnused()
            }.onFailure { CrashReporter.recordException(it, "delete piper voice failed: $id") }
        }
    }

    override suspend fun storageUsage(): PiperStorageUsage = withContext(Dispatchers.IO) {
        PiperStorageUsage(
            voices = PiperVoices.all
                .filter { getModelPath(it.id) != null }
                .associate {
                    it.id to fileManager.directorySize((modelsDir.URLByAppendingPathComponent(it.modelDirName)!!.path!!))
                },
            sharedBytes = fileManager.directorySize(espeakDir.path!!),
        )
    }

    override fun isEspeakDataReady(): Boolean = true

    private fun espeakBundlePath(): String =
        modelsDir.URLByAppendingPathComponent("espeak-ng-data")!!.path!!

    private suspend fun downloadFile(
        url: String,
        destDir: NSURL,
        fileName: String,
//        onProgress: ((Float) -> Unit)? = null
    ) = suspendCancellableCoroutine { continuation ->
        val nsUrl = NSURL.URLWithString(url)!!
        val session = NSURLSession.sharedSession

        val task = session.downloadTaskWithURL(nsUrl) { tempUrl, response, error ->
            if (error != null || tempUrl == null) {
                continuation.resumeWithException(
                    Exception(error?.localizedDescription ?: "Download failed")
                )
                return@downloadTaskWithURL
            }
            val destFile = destDir.URLByAppendingPathComponent(fileName)!!
            NSFileManager.defaultManager.moveItemAtURL(tempUrl, destFile, null)
            continuation.resume(Unit)
        }
        task.resume()
        continuation.invokeOnCancellation { task.cancel() }
    }

    private suspend fun downloadOnnxWithProgress(
        url: String,
        destPath: String,
        onProgress : (Float) -> Unit,
    ) = suspendCancellableCoroutine<Unit> { cont ->
        IosEngineHolder.fileDownloader?.downloadFile(
            url = url,
            destPath = destPath,
            onProgress = { progress -> onProgress(progress) },
            onComplete = { success ->
                if (success) cont.resume(Unit)
                else cont.resumeWithException(Exception("Download failed"))
            }
        ) ?: cont.resumeWithException(Exception("FileDownloader not initialized"))
    }

    private suspend fun deleteSharedDataIfUnused() {
        downloadMutex.withLock {
            val inUse = stateFlows.values.any {
                it.value is DownloadState.Ready || it.value is DownloadState.Downloading
            }
            if (!inUse && fileManager.fileExistsAtPath(espeakDir.path!!)) {
                fileManager.removeItemAtURL(espeakDir, null)
            }
        }
    }
}