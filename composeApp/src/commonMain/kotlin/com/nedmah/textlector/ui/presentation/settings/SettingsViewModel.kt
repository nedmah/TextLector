package com.nedmah.textlector.ui.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.UpdatePreferencesUseCase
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
        when (intent) {
            is SettingsIntent.SetSpeed ->
                viewModelScope.launch { updatePreferencesUseCase.setSpeed(intent.speed) }

            is SettingsIntent.SetFontSize ->
                viewModelScope.launch { updatePreferencesUseCase.setFontSize(intent.size) }

            is SettingsIntent.SetDarkMode ->
                viewModelScope.launch { updatePreferencesUseCase.setDarkMode(intent.enabled) }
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