package com.nedmah.textlector.di

import com.nedmah.textlector.common.platform.file.FileReader
import com.nedmah.textlector.common.platform.info.iosAppInfo
import com.nedmah.textlector.common.platform.ocr.OcrEngine
import com.nedmah.textlector.common.platform.playback.IosNowPlaying
import com.nedmah.textlector.common.platform.playback.IosPlaybackInterruptions
import com.nedmah.textlector.common.platform.review.IosReviewRequester
import com.nedmah.textlector.common.platform.review.ReviewRequester
import com.nedmah.textlector.common.platform.tts.engine.IosTtsEngine
import com.nedmah.textlector.common.platform.tts.sample.IosVoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.sample.VoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeakerImpl
import com.nedmah.textlector.common.platform.update.AppUpdater
import com.nedmah.textlector.common.platform.update.NoAppUpdater
import com.nedmah.textlector.data.db.DatabaseDriverFactory
import com.nedmah.textlector.data.repository.IosOcrDataRepository
import com.nedmah.textlector.data.repository.IosPiperVoiceRepository
import com.nedmah.textlector.domain.repository.OcrDataRepository
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.ObservableSettings
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual val platformModule = module {
    single { DatabaseDriverFactory() }
    single<ObservableSettings> { NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults) }

    single<AppUpdater> { NoAppUpdater() }

    single { iosAppInfo() }

    single { FileReader() }
    single<PiperVoiceRepository> { IosPiperVoiceRepository() }
    single<ReviewRequester> { IosReviewRequester() }
    single(createdAtStart = true) { IosNowPlaying(get()) }
    single(createdAtStart = true) { IosPlaybackInterruptions(get()) }

    single<VoiceSamplePlayer> { IosVoiceSamplePlayer() }
    single<ParagraphSpeaker> {
        ParagraphSpeakerImpl(
            nativeEngine = IosTtsEngine(),
            sherpaEngine = IosEngineHolder.sherpaEngine ?: error("SherpaEngine not initialized"),
            supertonicEngine = IosEngineHolder.supertonicEngine
                ?: error("SupertonicEngine not initialized"),
            preferencesRepository = get(),
            piperVoiceRepository = get(),
            paragraphRepository = get(),
        )
    }
    single<OcrEngine> {
        IosEngineHolder.ocrEngine ?: error("OcrEngine not initialized")
    }
    single<OcrDataRepository> { IosOcrDataRepository() }
    single<SupertonicRepository> {
        IosEngineHolder.supertonicRepository ?: error("SupertonicRepository not initialized")
    }
}