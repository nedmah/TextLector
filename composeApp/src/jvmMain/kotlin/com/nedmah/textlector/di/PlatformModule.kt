package com.nedmah.textlector.di

import com.nedmah.textlector.common.platform.file.AppDirs
import com.nedmah.textlector.common.platform.file.FileReader
import com.nedmah.textlector.common.platform.info.desktopAppInfo
import com.nedmah.textlector.common.platform.ocr.OcrEngine
import com.nedmah.textlector.common.platform.review.DesktopReviewRequester
import com.nedmah.textlector.common.platform.review.ReviewRequester
import com.nedmah.textlector.common.platform.tts.engine.DesktopPiperTtsEngine
import com.nedmah.textlector.common.platform.tts.engine.DesktopSupertonicTtsEngine
import com.nedmah.textlector.common.platform.tts.sample.DesktopVoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.sample.VoiceSamplePlayer
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeakerImpl
import com.nedmah.textlector.common.platform.update.AppUpdater
import com.nedmah.textlector.common.platform.update.NoAppUpdater
import com.nedmah.textlector.data.db.DatabaseDriverFactory
import com.nedmah.textlector.data.repository.FilePiperVoiceRepository
import com.nedmah.textlector.data.repository.FileSupertonicRepository
import com.nedmah.textlector.domain.repository.OcrDataRepository
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.SupertonicRepository
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.PreferencesSettings
import org.koin.dsl.module
import java.util.prefs.Preferences

actual val platformModule = module {
    single { DatabaseDriverFactory() }
    single<ObservableSettings> {
        PreferencesSettings(Preferences.userRoot().node("com/nedmah/textlector"))
    }
    single<AppUpdater> { NoAppUpdater() }

    single { desktopAppInfo() }

    single { FileReader() }

    single<OcrEngine> { StubOcrEngine() }
    single<ReviewRequester> { DesktopReviewRequester() }

    // repository
    single<OcrDataRepository> { StubOcrDataRepository() }
    single<PiperVoiceRepository> { FilePiperVoiceRepository(AppDirs.dataDir) }
    single<SupertonicRepository> { FileSupertonicRepository(AppDirs.dataDir) }

    // TTS engines
    single<VoiceSamplePlayer> { DesktopVoiceSamplePlayer() }
    single { DesktopPiperTtsEngine(get()) }
    single { DesktopSupertonicTtsEngine(get()) }
    single<ParagraphSpeaker> {
        ParagraphSpeakerImpl(
            nativeEngine = SilentTtsEngine(),
            sherpaEngine = get<DesktopPiperTtsEngine>(),
            supertonicEngine = get<DesktopSupertonicTtsEngine>(),
            preferencesRepository = get(),
            piperVoiceRepository = get(),
            paragraphRepository = get(),
        )
    }
}