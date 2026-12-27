package com.nedmah.textlector.di

import com.nedmah.textlector.domain.model.RateTarget
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun dataAndDesktopModulesResolve() {
        module { includes(platformModule, dataModule) }.verify(
            // PlaybackController.isBufferingFlow is taken from ParagraphSpeakerImpl inside its definition
            extraTypes = listOf(Flow::class, RateTarget::class),
        )
    }
}