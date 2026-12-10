package com.nedmah.textlector.ui.presentation.settings.storage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DeletePiperVoiceUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StorageSettingsViewModel(
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val deletePiperVoiceUseCase: DeletePiperVoiceUseCase,
    private val piperVoiceRepository: PiperVoiceRepository,
    private val supertonicRepository: SupertonicRepository,
) : ViewModel() {

    private data class StorageSnapshot(
        val downloadedPiperIds: Set<String>,
        val isSupertonicDownloaded: Boolean,
        val voice: VoiceChoice,
    )

    private val _state = MutableStateFlow(StorageSettingsState())
    val state = _state.asStateFlow()

    private val piperOrder = compareBy<StorageItem.Piper>(
        { PiperVoices.findById(it.voiceId)?.language },
        { it.voiceId },
    )

    init {
        observeStorage()
    }

    fun onIntent(intent: StorageSettingsIntent) {
        when (intent) {
            is StorageSettingsIntent.RequestDelete -> _state.update { it.copy(pendingDelete = intent.item) }
            StorageSettingsIntent.CancelDelete -> _state.update { it.copy(pendingDelete = null) }
            StorageSettingsIntent.ConfirmDelete -> confirmDelete()
        }
    }

    // sizes are recomputed when the downloaded models or the selected voice change, not on download progress
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeStorage() {
        combine(downloadedPiperIds(), isSupertonicDownloaded(), selectedVoice(), ::StorageSnapshot)
            .mapLatest(::loadState)
            .onEach { loaded -> _state.update { loaded.copy(pendingDelete = it.pendingDelete) } }
            .launchIn(viewModelScope)
    }

    private suspend fun loadState(snapshot: StorageSnapshot): StorageSettingsState {
        val supertonic = loadSupertonic(snapshot)
        val usage = piperVoiceRepository.storageUsage()
        return StorageSettingsState(
            isLoading = false,
            supertonic = supertonic,
            piperVoices = loadPiperVoices(usage.voices, snapshot.voice),
            supertonicBytes = supertonic?.bytes ?: 0L,
            piperBytes = usage.totalBytes,
        )
    }

    private suspend fun loadSupertonic(snapshot: StorageSnapshot): StorageItem.Supertonic? {
        if (!snapshot.isSupertonicDownloaded) return null
        return StorageItem.Supertonic(
            bytes = supertonicRepository.sizeOnDisk(),
            inUse = snapshot.voice is VoiceChoice.Supertonic,
        )
    }

    private fun loadPiperVoices(sizes: Map<String, Long>, voice: VoiceChoice): List<StorageItem.Piper> {
        val selectedId = (voice as? VoiceChoice.Piper)?.modelId
        return sizes
            .map { (id, bytes) -> StorageItem.Piper(voiceId = id, bytes = bytes, inUse = id == selectedId) }
            .sortedWith(piperOrder)
    }

    private fun confirmDelete() {
        val item = _state.value.pendingDelete ?: return
        _state.update { it.copy(pendingDelete = null) }
        when (item) {
            is StorageItem.Supertonic -> supertonicRepository.deleteModel()
            is StorageItem.Piper -> deletePiperVoiceUseCase(item.voiceId)
        }
    }

    private fun downloadedPiperIds(): Flow<Set<String>> {
        val idsIfReady = PiperVoices.all.map { voice ->
            piperVoiceRepository.getModelState(voice.id)
                .map { state ->
                    voice.id.takeIf { state is DownloadState.Ready }
                }
        }
        return combine(idsIfReady) { ids -> ids.filterNotNull().toSet() }.distinctUntilChanged()
    }

    private fun isSupertonicDownloaded(): Flow<Boolean> =
        supertonicRepository.downloadState
            .map { it is DownloadState.Ready }
            .distinctUntilChanged()

    private fun selectedVoice(): Flow<VoiceChoice> =
        getPreferencesUseCase()
            .map { it.voice }
            .distinctUntilChanged()
}