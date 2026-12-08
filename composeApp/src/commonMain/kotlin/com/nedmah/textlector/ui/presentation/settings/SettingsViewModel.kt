package com.nedmah.textlector.ui.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.common.platform.tts.TtsEngine
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.UpdatePreferencesUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DeletePiperVoiceUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DownloadPiperVoiceUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val downloadPiperVoiceUseCase: DownloadPiperVoiceUseCase,
    private val deletePiperVoiceUseCase: DeletePiperVoiceUseCase,
    private val modelRepository: PiperVoiceRepository,
    private val supertonicRepository: SupertonicRepository,
    private val ttsEngine: TtsEngine
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    private var voiceStateJob: Job? = null

    init {
        observePreferences()
        observeSupertonicState()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetSpeed ->
                viewModelScope.launch { updatePreferencesUseCase.setSpeed(intent.speed) }

            is SettingsIntent.SetFontSize ->
                viewModelScope.launch { updatePreferencesUseCase.setFontSize(intent.size) }

            is SettingsIntent.SetDarkMode ->
                viewModelScope.launch { updatePreferencesUseCase.setDarkMode(intent.enabled) }

            is SettingsIntent.SetVoice ->
                viewModelScope.launch { updatePreferencesUseCase.setVoice(intent.gender) }

            is SettingsIntent.SetLanguage ->
                viewModelScope.launch { updatePreferencesUseCase.setLanguage(intent.language) }

            is SettingsIntent.SetAudioEngine ->
                viewModelScope.launch { updatePreferencesUseCase.setEngineType(intent.type) }

            is SettingsIntent.DownloadSherpaVoice -> downloadPiperVoiceUseCase(currentVoiceId())
            is SettingsIntent.DeleteSherpaVoice -> deleteSherpaVoice()
            is SettingsIntent.DownloadSupertonic -> supertonicRepository.download()
            is SettingsIntent.DeleteSupertonic -> deleteSupertonic()
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getPreferencesUseCase().collect { prefs ->
                _state.update { it.copy(preferences = prefs) }
                observeVoiceState(prefs.resolveVoiceId())
            }
        }
    }

    private fun observeSupertonicState() {
        viewModelScope.launch {
            supertonicRepository.downloadState.collect { downloadState ->
                _state.update { it.copy(supertonicDownloadState = downloadState) }
            }
        }
    }

    private fun observeVoiceState(id: String) {
        voiceStateJob?.cancel()
        voiceStateJob = viewModelScope.launch {
            var previous: DownloadState? = null
            modelRepository.getModelState(id).collect { modelState ->
                _state.update { it.copy(currentVoiceState = modelState) }
                if (previous is DownloadState.Downloading && modelState is DownloadState.Ready) {
                    ttsEngine.loadVoice(_state.value.preferences.voiceRequest())
                }
                previous = modelState
            }
        }
    }

    private fun deleteSherpaVoice() {
        viewModelScope.launch {
            deletePiperVoiceUseCase(currentVoiceId())
        }
    }

    private fun deleteSupertonic() {
        viewModelScope.launch {
            supertonicRepository.deleteModel()
        }
    }

    private fun currentVoiceId(): String = _state.value.preferences.resolveVoiceId()

}