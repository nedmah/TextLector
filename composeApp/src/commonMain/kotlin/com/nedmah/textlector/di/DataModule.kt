package com.nedmah.textlector.di

import com.nedmah.textlector.common.platform.tts.SwitchableTtsEngine
import com.nedmah.textlector.common.platform.tts.TtsEngine
import com.nedmah.textlector.common.playback.PlaybackController
import com.nedmah.textlector.data.db.DatabaseDriverFactory
import com.nedmah.textlector.data.repository.DocumentRepositoryImpl
import com.nedmah.textlector.data.repository.ParagraphRepositoryImpl
import com.nedmah.textlector.data.repository.PreferencesRepositoryImpl
import com.nedmah.textlector.data.source.UrlContentFetcher
import com.nedmah.textlector.db.LectorDatabase
import com.nedmah.textlector.domain.repository.DocumentRepository
import com.nedmah.textlector.domain.repository.ParagraphRepository
import com.nedmah.textlector.domain.repository.PreferencesRepository
import com.nedmah.textlector.domain.usecase.DeleteDocumentUseCase
import com.nedmah.textlector.domain.usecase.DownloadOcrDataUseCase
import com.nedmah.textlector.domain.usecase.GetDocumentUseCase
import com.nedmah.textlector.domain.usecase.GetDocumentsUseCase
import com.nedmah.textlector.domain.usecase.GetFavoritesUseCase
import com.nedmah.textlector.domain.usecase.GetParagraphsUseCase
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.GetRecentDocumentsUseCase
import com.nedmah.textlector.domain.usecase.ImportDocumentUseCase
import com.nedmah.textlector.domain.usecase.InputTextManuallyUseCase
import com.nedmah.textlector.domain.usecase.RenameDocumentUseCase
import com.nedmah.textlector.domain.usecase.RequestReviewIfEligibleUseCase
import com.nedmah.textlector.domain.usecase.SaveDocumentUseCase
import com.nedmah.textlector.domain.usecase.SaveProgressUseCase
import com.nedmah.textlector.domain.usecase.ToggleFavoriteUseCase
import com.nedmah.textlector.domain.usecase.UpdateLastOpenedUseCase
import com.nedmah.textlector.domain.usecase.UpdatePreferencesUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DeletePiperVoiceUseCase
import com.nedmah.textlector.domain.usecase.voice_model.DownloadPiperVoiceUseCase
import com.nedmah.textlector.ui.presentation.import_from.ImportViewModel
import com.nedmah.textlector.ui.presentation.library.LibraryViewModel
import com.nedmah.textlector.ui.presentation.player.PlayerViewModel
import com.nedmah.textlector.ui.presentation.reader.ReaderViewModel
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.storage.StorageSettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {

    single { get<DatabaseDriverFactory>().createDriver() }

    single { LectorDatabase(get()) }

    single { get<LectorDatabase>().documentQueries }
    single { get<LectorDatabase>().paragraphQueries }

    single<DocumentRepository> { DocumentRepositoryImpl(get()) }
    single<ParagraphRepository> { ParagraphRepositoryImpl(get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(get()) }

    factory { UrlContentFetcher() }

    // Playback
    single {
        val engine = get<TtsEngine>()
        PlaybackController(
            getDocumentUseCase = get(),
            getParagraphsUseCase = get(),
            saveProgressUseCase = get(),
            updateLastOpenedUseCase = get(),
            getPreferencesUseCase = get(),
            requestReviewIfEligibleUseCase = get(),
            ttsEngine = engine,
            isBufferingFlow = (engine as SwitchableTtsEngine).isBuffering
        )
    }

    // UseCases
    factory { GetDocumentsUseCase(get()) }
    factory { GetDocumentUseCase(get()) }
    factory { GetFavoritesUseCase(get()) }
    factory { GetRecentDocumentsUseCase(get()) }
    factory { GetParagraphsUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { DeleteDocumentUseCase(get()) }
    factory { SaveProgressUseCase(get()) }
    factory { UpdateLastOpenedUseCase(get()) }
    factory { GetPreferencesUseCase(get()) }
    factory { UpdatePreferencesUseCase(get()) }
    factory { InputTextManuallyUseCase() }
    factory { ImportDocumentUseCase(get()) }
    factory { SaveDocumentUseCase(get(), get()) }
    factory { DownloadPiperVoiceUseCase(get()) }
    factory { DeletePiperVoiceUseCase(get()) }
    factory { DownloadOcrDataUseCase(get()) }
    factory { RenameDocumentUseCase(get()) }
    factory { RequestReviewIfEligibleUseCase(get(), get()) }

    // ViewModels
    single { PlayerViewModel(get()) }
    viewModel {
        LibraryViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
    factory {
        ReaderViewModel(
            get(),
            get(),
            get(),
            get()
        )
    }
    factory {
        ImportViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
    viewModel {
        SettingsViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
    viewModel {
        VoiceSettingsViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }

    viewModel {
        StorageSettingsViewModel(
            get(),
            get(),
            get(),
            get()
        )
    }
}