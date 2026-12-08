package com.nedmah.textlector.ui.presentation.settings.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.tts.TtsEngine
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.model.SupertonicModel
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceAvailability
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.UpdatePreferencesUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DeletePiperVoiceUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DownloadPiperVoiceUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VoiceSettingsViewModel(
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val downloadPiperVoiceUseCase: DownloadPiperVoiceUseCase,
    private val deletePiperVoiceUseCase: DeletePiperVoiceUseCase,
    private val piperVoiceRepository: PiperVoiceRepository,
    private val supertonicRepository: SupertonicRepository,
    private val ttsEngine: TtsEngine,
) : ViewModel() {

    private val _state = MutableStateFlow(VoiceSettingsState())
    val state = _state.asStateFlow()

    private val systemLanguages = MutableStateFlow<Set<String>>(emptySet())

    init {
        viewModelScope.launch { systemLanguages.value = ttsEngine.availableLanguages() }
        observeState()
    }

    fun onIntent(intent: VoiceSettingsIntent) {
        when (intent) {
            is VoiceSettingsIntent.SelectVoice -> selectVoice(intent.voice)
            is VoiceSettingsIntent.SetLanguage -> setLanguage(intent.language)
            is VoiceSettingsIntent.Download -> download(intent.voice)
            is VoiceSettingsIntent.Delete -> delete(intent.voice)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeState() {
        viewModelScope.launch {
            combine(getPreferencesUseCase(), systemLanguages, ::Pair)
                .flatMapLatest { (prefs, system) ->
                    voiceItems(prefs.language, system)
                        .map { items ->
                            buildState(prefs, system, items)
                        }
                }
                .collect { _state.value = it }
        }
    }

    private fun voiceItems(language: String, system: Set<String>): Flow<List<VoiceItem>> {
        val flows = VoiceAvailability(systemLanguages = system).voicesFor(language)
            .map { voice ->
                downloadStateOf(voice).map {
                    VoiceItem(voice, it, sizeOf(voice))
                }
            }
        return if (flows.isEmpty()) flowOf(emptyList()) else combine(flows) { it.toList() }
    }

    private fun buildState(
        prefs: UserPreferences,
        system: Set<String>,
        items: List<VoiceItem>,
    ): VoiceSettingsState {
        val availability = VoiceAvailability(
            systemLanguages = system,
            downloadedPiperIds = items.mapNotNullTo(mutableSetOf()) { item ->
                (item.voice as? VoiceChoice.Piper)?.modelId
                    ?.takeIf { item.downloadState is DownloadState.Ready }
            },
            supertonicReady = supertonicRepository.downloadState.value is DownloadState.Ready,
        )
        return VoiceSettingsState(
            language = prefs.language,
            selected = prefs.voice,
            voices = items,
            languages = (availability.readingLanguages() + prefs.language).distinct().sorted(),
            needsVoice = !availability.canSpeak(prefs.voice, prefs.language),
        )
    }

    private fun selectVoice(voice: VoiceChoice) {
        val item = _state.value.voices.firstOrNull { it.voice == voice } ?: return
        if (item.downloadState !is DownloadState.Ready) return // the row offers a download instead
        viewModelScope.launch {
            updatePreferencesUseCase.setVoiceChoice(
                _state.value.language,
                voice
            )
        }
    }

    // the only place where a voice is picked automatically: deleting a model must not switch voices
    private fun setLanguage(language: String) {
        viewModelScope.launch {
            updatePreferencesUseCase.setLanguage(language)
            val prefs = getPreferencesUseCase().first { it.language == language }
            val availability = withContext(Dispatchers.IO) { availabilitySnapshot() }
            val picked = availability.pickVoice(
                language = language,
                current = prefs.voice,
                preferredGender = prefs.speechVoice,
            ) ?: return@launch
            if (picked != prefs.voice) updatePreferencesUseCase.setVoiceChoice(language, picked)
        }
    }

    private fun availabilitySnapshot() = VoiceAvailability(
        systemLanguages = systemLanguages.value,
        downloadedPiperIds = PiperVoices.all.mapNotNullTo(mutableSetOf()) { voice ->
            voice.id.takeIf { piperVoiceRepository.getModelPath(it) != null }
        },
        supertonicReady = supertonicRepository.getModelPaths() != null,
    )

    private fun download(voice: VoiceChoice) {
        when (voice) {
            VoiceChoice.System -> Unit
            is VoiceChoice.Piper -> downloadPiperVoiceUseCase(voice.modelId)
            is VoiceChoice.Supertonic -> supertonicRepository.download()
        }
    }

    private fun delete(voice: VoiceChoice) {
        when (voice) {
            VoiceChoice.System -> Unit
            is VoiceChoice.Piper -> viewModelScope.launch {
                deletePiperVoiceUseCase(voice.modelId).onFailure {
                    CrashReporter.recordException(it, "delete piper voice failed: ${voice.modelId}")
                }
            }

            is VoiceChoice.Supertonic -> supertonicRepository.deleteModel()
        }
    }

    private fun downloadStateOf(voice: VoiceChoice): Flow<DownloadState> = when (voice) {
        VoiceChoice.System -> flowOf(DownloadState.Ready)
        is VoiceChoice.Piper -> piperVoiceRepository.getModelState(voice.modelId)
        is VoiceChoice.Supertonic -> supertonicRepository.downloadState
    }

    private fun sizeOf(voice: VoiceChoice): Long? = when (voice) {
        VoiceChoice.System -> null
        is VoiceChoice.Piper -> PiperVoices.findById(voice.modelId)?.sizeBytes
        is VoiceChoice.Supertonic -> SupertonicModel.totalBytes
    }
}