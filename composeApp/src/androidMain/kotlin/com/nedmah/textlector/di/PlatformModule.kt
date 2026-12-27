package com.nedmah.textlector.di

import android.content.Context
import com.nedmah.textlector.common.platform.activity.CurrentActivityHolder
import com.nedmah.textlector.common.platform.file.FileReader
import com.nedmah.textlector.common.platform.info.androidAppInfo
import com.nedmah.textlector.common.platform.ocr.AndroidOcrEngine
import com.nedmah.textlector.common.platform.ocr.OcrEngine
import com.nedmah.textlector.common.platform.review.ReviewRequester
import com.nedmah.textlector.common.platform.review.StoreReviewRequester
import com.nedmah.textlector.common.platform.tts.engine.AndroidPiperTtsEngine
import com.nedmah.textlector.common.platform.tts.engine.AndroidSupertonicTtsEngine
import com.nedmah.textlector.common.platform.tts.engine.AndroidTtsEngine
import com.nedmah.textlector.common.platform.tts.sample.AndroidVoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.sample.VoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeakerImpl
import com.nedmah.textlector.common.platform.update.AndroidAppUpdater
import com.nedmah.textlector.common.platform.update.AppUpdater
import com.nedmah.textlector.common.platform.update.StoreAppUpdater
import com.nedmah.textlector.data.db.DatabaseDriverFactory
import com.nedmah.textlector.data.repository.AndroidOcrDataRepository
import com.nedmah.textlector.data.repository.FilePiperVoiceRepository
import com.nedmah.textlector.data.repository.FileSupertonicRepository
import com.nedmah.textlector.domain.repository.OcrDataRepository
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {
    single { DatabaseDriverFactory(androidContext()) }

    single<ObservableSettings>{
        val prefs = androidContext().getSharedPreferences("lector_prefs", Context.MODE_PRIVATE)
        SharedPreferencesSettings(prefs)
    }

    single { androidAppInfo() }

    single(createdAtStart = true) { CurrentActivityHolder(androidApplication()) }
    single<ReviewRequester> { StoreReviewRequester(androidContext(), get()) }
    single<AndroidAppUpdater> { StoreAppUpdater(androidContext(), get()) }
    single<AppUpdater> { get<AndroidAppUpdater>() }

    single { FileReader(androidContext()) }
    single<OcrEngine> { AndroidOcrEngine(get(), get(), get()) }

    // repository
    single<OcrDataRepository> { AndroidOcrDataRepository(get()) }
    single<PiperVoiceRepository> { FilePiperVoiceRepository(androidContext().filesDir) }
    single<SupertonicRepository> { FileSupertonicRepository(androidContext().filesDir) }

    // TTS engines
    single<VoiceSamplePlayer> { AndroidVoiceSamplePlayer() }
    single { AndroidTtsEngine(androidContext()) }
    single { AndroidPiperTtsEngine(get()) }
    single { AndroidSupertonicTtsEngine(get()) }
    single<ParagraphSpeaker> {
        ParagraphSpeakerImpl(
            nativeEngine = get<AndroidTtsEngine>(),
            sherpaEngine = get<AndroidPiperTtsEngine>(),
            supertonicEngine = get<AndroidSupertonicTtsEngine>(),
            preferencesRepository = get(),
            piperVoiceRepository = get(),
            paragraphRepository = get(),
        )
    }

}