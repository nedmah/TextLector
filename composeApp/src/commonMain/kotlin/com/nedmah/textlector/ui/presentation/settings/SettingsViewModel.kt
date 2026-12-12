package com.nedmah.textlector.ui.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.domain.usecase.preferences.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.preferences.UpdatePreferencesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        observePreferences()
    }

    fun onIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.SetSpeed -> updatePreferencesUseCase.setSpeed(intent.speed)
                is SettingsIntent.SetParagraphPause -> updatePreferencesUseCase.setParagraphPause(intent.pauseMs)
                is SettingsIntent.SetFollowText -> updatePreferencesUseCase.setFollowText(intent.enabled)
                is SettingsIntent.SetKeepScreenOn -> updatePreferencesUseCase.setKeepScreenOn(intent.enabled)
                is SettingsIntent.SetFontSize -> updatePreferencesUseCase.setFontSize(intent.size)
                is SettingsIntent.SetThemeMode -> updatePreferencesUseCase.setThemeMode(intent.mode)
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getPreferencesUseCase().collect { prefs ->
                _state.update { it.copy(preferences = prefs) }
            }
        }
    }

}