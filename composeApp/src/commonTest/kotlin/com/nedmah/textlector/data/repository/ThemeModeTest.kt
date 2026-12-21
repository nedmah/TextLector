package com.nedmah.textlector.data.repository

import com.nedmah.textlector.domain.model.preferences.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeModeTest {

    @Test
    fun savedModeWins() {
        assertEquals(ThemeMode.LIGHT, themeModeOf(savedKey = "light", legacyDarkMode = true))
        assertEquals(ThemeMode.SYSTEM, themeModeOf(savedKey = "system", legacyDarkMode = false))
    }

    @Test
    fun legacyDarkModeIsMigrated() {
        assertEquals(ThemeMode.DARK, themeModeOf(savedKey = null, legacyDarkMode = true))
        assertEquals(ThemeMode.LIGHT, themeModeOf(savedKey = null, legacyDarkMode = false))
    }

    @Test
    fun nothingSavedFollowsSystem() {
        assertEquals(ThemeMode.SYSTEM, themeModeOf(savedKey = null, legacyDarkMode = null))
    }

    @Test
    fun unknownKeyFallsBackToLegacy() {
        assertEquals(ThemeMode.DARK, themeModeOf(savedKey = "sepia", legacyDarkMode = true))
    }
}