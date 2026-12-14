package com.nedmah.textlector.common.navigation

import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.nedmah.textlector.ui.presentation.components.ReadableWidthBox
import com.nedmah.textlector.ui.presentation.settings.SettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.about.AboutSettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.appearance.AppearanceSettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.reading.ReadingSettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.storage.StorageSettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsScreenRoot
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.voice.language.LanguagePickerScreenRoot
import org.koin.compose.viewmodel.koinViewModel

internal fun NavGraphBuilder.settingsGraph(navController: NavController) {
    navigation<SettingsGraph>(startDestination = SettingsRoute) {
        composable<SettingsRoute> {
            ReadableWidthBox {
                SettingsScreenRoot(
                    onOpenVoice = { navController.navigate(VoiceSettingsRoute) },
                    onOpenReading = { navController.navigate(ReadingSettingsRoute) },
                    onOpenAppearance = { navController.navigate(AppearanceSettingsRoute) },
                    onOpenStorage = { navController.navigate(StorageSettingsRoute) },
                    onOpenAbout = { navController.navigate(AboutSettingsRoute) },
                )
            }
        }
        detailScreen<VoiceSettingsRoute> {
            ReadableWidthBox {
                VoiceSettingsScreenRoot(
                    onBack = navController::popBackStack,
                    onOpenLanguages = { navController.navigate(LanguagePickerRoute) },
                )
            }
        }
        detailScreen<LanguagePickerRoute> { entry ->
            // shares the voice screen's view model: the picked language shows up there immediately
            val voiceEntry = remember(entry) { navController.getBackStackEntry(VoiceSettingsRoute) }
            ReadableWidthBox {
                LanguagePickerScreenRoot(
                    onBack = navController::popBackStack,
                    viewModel = koinViewModel<VoiceSettingsViewModel>(viewModelStoreOwner = voiceEntry),
                )
            }
        }
        detailScreen<ReadingSettingsRoute> {
            ReadableWidthBox { ReadingSettingsScreenRoot(onBack = navController::popBackStack) }
        }
        detailScreen<AppearanceSettingsRoute> {
            ReadableWidthBox { AppearanceSettingsScreenRoot(onBack = navController::popBackStack) }
        }
        detailScreen<StorageSettingsRoute> {
            ReadableWidthBox { StorageSettingsScreenRoot(onBack = navController::popBackStack) }
        }
        detailScreen<AboutSettingsRoute> {
            ReadableWidthBox { AboutSettingsScreenRoot(onBack = navController::popBackStack) }
        }
    }
}