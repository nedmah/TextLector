package com.nedmah.textlector.common.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nedmah.textlector.ui.presentation.import_from.ImportScreenRoot
import com.nedmah.textlector.ui.presentation.library.LibraryScreenRoot
import com.nedmah.textlector.ui.presentation.reader.ReaderScreenRoot

@Composable
internal fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    // tabs switch without animation; detail screens animate themselves (see detailScreen)
    NavHost(
        navController = navController,
        startDestination = LibraryRoute,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        libraryScreen(navController)
        importScreen(navController)
        readerScreen(navController)
        settingsGraph(navController)
    }
}

internal fun NavController.openReader(documentId: String) = navigate(ReaderRoute(documentId))

private fun NavGraphBuilder.libraryScreen(navController: NavController) {
    composable<LibraryRoute> {
        LibraryScreenRoot(
            onNavigateToReader = navController::openReader,
            onNavigateToImport = { navController.navigate(ImportRoute) },
        )
    }
}

private fun NavGraphBuilder.importScreen(navController: NavController) {
    composable<ImportRoute> {
        ImportScreenRoot(onNavigateToReader = navController::openReader)
    }
}

private fun NavGraphBuilder.readerScreen(navController: NavController) {
    detailScreen<ReaderRoute> { entry ->
        ReaderScreenRoot(
            documentId = entry.toRoute<ReaderRoute>().documentId,
            onNavigateBack = { navController.popBackStack() },
        )
    }
}