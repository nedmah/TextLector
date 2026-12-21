package com.nedmah.textlector.data.repository

import com.nedmah.textlector.domain.model.voice.TtsEngineType
import kotlin.test.Test
import kotlin.test.assertEquals

class InitialLanguageTest {

    @Test
    fun newUserGetsSystemLanguage() {
        assertEquals("ru", initialLanguage(isExistingUser = false, TtsEngineType.SYSTEM, "ru"))
        assertEquals("ru", initialLanguage(isExistingUser = false, TtsEngineType.PIPER, "ru"))
    }

    @Test
    fun existingSystemTtsUserKeepsDeviceLanguage() {
        assertEquals("ru", initialLanguage(isExistingUser = true, TtsEngineType.SYSTEM, "ru"))
    }

    @Test
    fun existingNeuralUserKeepsEnglish() {
        assertEquals("en", initialLanguage(isExistingUser = true, TtsEngineType.PIPER, "ru"))
        assertEquals("en", initialLanguage(isExistingUser = true, TtsEngineType.SUPERTONIC, "ru"))
    }
}