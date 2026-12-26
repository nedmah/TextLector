package com.nedmah.textlector.di

import com.nedmah.textlector.common.platform.share.IncomingShares
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeakerImpl
import com.nedmah.textlector.common.playback.PlaybackController
import com.nedmah.textlector.data.db.DatabaseDriverFactory
import com.nedmah.textlector.data.repository.DocumentRepositoryImpl
import com.nedmah.textlector.data.repository.ParagraphRepositoryImpl
import com.nedmah.textlector.data.repository.PreferencesRepositoryImpl
import com.nedmah.textlector.data.repository.WebPageRepositoryImpl
import com.nedmah.textlector.db.LectorDatabase
import com.nedmah.textlector.domain.repository.DocumentRepository
import com.nedmah.textlector.domain.repository.ParagraphRepository
import com.nedmah.textlector.domain.repository.PreferencesRepository
import com.nedmah.textlector.domain.repository.WebPageRepository
import com.nedmah.textlector.domain.usecase.document.DeleteDocumentUseCase
import com.nedmah.textlector.domain.usecase.document.GetDocumentUseCase
import com.nedmah.textlector.domain.usecase.document.GetDocumentsUseCase
import com.nedmah.textlector.domain.usecase.document.GetFavoritesUseCase
import com.nedmah.textlector.domain.usecase.document.GetParagraphCountUseCase
import com.nedmah.textlector.domain.usecase.document.GetParagraphsUseCase
import com.nedmah.textlector.domain.usecase.document.GetRecentDocumentsUseCase
import com.nedmah.textlector.domain.usecase.document.RenameDocumentUseCase
import com.nedmah.textlector.domain.usecase.document.SaveProgressUseCase
import com.nedmah.textlector.domain.usecase.document.ToggleFavoriteUseCase
import com.nedmah.textlector.domain.usecase.document.UpdateLastOpenedUseCase
import com.nedmah.textlector.domain.usecase.importing.AddWelcomeDocumentUseCase
import com.nedmah.textlector.domain.usecase.importing.DownloadOcrDataUseCase
import com.nedmah.textlector.domain.usecase.importing.ImportDocumentUseCase
import com.nedmah.textlector.domain.usecase.importing.ImportFromUrlUseCase
import com.nedmah.textlector.domain.usecase.importing.InputTextManuallyUseCase
import com.nedmah.textlector.domain.usecase.importing.SaveDocumentUseCase
import com.nedmah.textlector.domain.usecase.preferences.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.preferences.UpdatePreferencesUseCase
import com.nedmah.textlector.domain.usecase.review.RequestReviewIfEligibleUseCase
import com.nedmah.textlector.domain.usecase.voice.DeletePiperVoiceUseCase
import com.nedmah.textlector.domain.usecase.voice.DownloadPiperVoiceUseCase
import com.nedmah.textlector.ui.presentation.import_from.ImportViewModel
import com.nedmah.textlector.ui.presentation.library.LibraryViewModel
import com.nedmah.textlector.ui.presentation.player.PlayerViewModel
import com.nedmah.textlector.ui.presentation.reader.ReaderViewModel
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.storage.StorageSettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dataModule = module {

    single { get<DatabaseDriverFactory>().createDriver() }

    single { LectorDatabase(get()) }

    single { get<LectorDatabase>().documentQueries }
    single { get<LectorDatabase>().paragraphQueries }

    // Repositories
    singleOf(::DocumentRepositoryImpl) { bind<DocumentRepository>() }
    singleOf(::ParagraphRepositoryImpl) { bind<ParagraphRepository>() }
    singleOf(::PreferencesRepositoryImpl) { bind<PreferencesRepository>() }
    factoryOf(::WebPageRepositoryImpl) { bind<WebPageRepository>() }
    singleOf(::IncomingShares)

    // Playback
    single {
        val engine = get<ParagraphSpeaker>()
        PlaybackController(
            getDocumentUseCase = get(),
            getParagraphCountUseCase = get(),
            saveProgressUseCase = get(),
            updateLastOpenedUseCase = get(),
            getPreferencesUseCase = get(),
            requestReviewIfEligibleUseCase = get(),
            paragraphSpeaker = engine,
            isBufferingFlow = (engine as ParagraphSpeakerImpl).isBuffering
        )
    }

    // Use cases: documents
    factoryOf(::GetDocumentsUseCase)
    factoryOf(::GetDocumentUseCase)
    factoryOf(::GetFavoritesUseCase)
    factoryOf(::GetRecentDocumentsUseCase)
    factoryOf(::GetParagraphsUseCase)
    factoryOf(::ToggleFavoriteUseCase)
    factoryOf(::RenameDocumentUseCase)
    factoryOf(::DeleteDocumentUseCase)
    factoryOf(::SaveProgressUseCase)
    factoryOf(::UpdateLastOpenedUseCase)
    factoryOf(::GetParagraphCountUseCase)

    // Use cases: import
    factoryOf(::ImportDocumentUseCase)
    factoryOf(::InputTextManuallyUseCase)
    factoryOf(::ImportFromUrlUseCase)
    factoryOf(::SaveDocumentUseCase)
    factoryOf(::DownloadOcrDataUseCase)
    factoryOf(::AddWelcomeDocumentUseCase)

    // Use cases: preferences, voices, review
    factoryOf(::GetPreferencesUseCase)
    factoryOf(::UpdatePreferencesUseCase)
    factoryOf(::DownloadPiperVoiceUseCase)
    factoryOf(::DeletePiperVoiceUseCase)
    factoryOf(::RequestReviewIfEligibleUseCase)

    // ViewModels; PlayerViewModel is shared by the reader and the mini player
    singleOf(::PlayerViewModel)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::ReaderViewModel)
    viewModelOf(::ImportViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::VoiceSettingsViewModel)
    viewModelOf(::StorageSettingsViewModel)
}