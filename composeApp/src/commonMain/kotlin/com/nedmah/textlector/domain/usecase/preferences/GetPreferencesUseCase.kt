package com.nedmah.textlector.domain.usecase.preferences

import com.nedmah.textlector.domain.model.preferences.UserPreferences
import com.nedmah.textlector.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class GetPreferencesUseCase(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> =
        repository.getPreferences()
}