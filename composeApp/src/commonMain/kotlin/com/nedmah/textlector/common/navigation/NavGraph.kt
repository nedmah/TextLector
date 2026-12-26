package com.nedmah.textlector.common.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nedmah.textlector.common.platform.share.IncomingShares
import com.nedmah.textlector.common.platform.update.AppUpdater
import com.nedmah.textlector.ui.presentation.components.LocalWideLayout
import com.nedmah.textlector.ui.presentation.components.ProvideWideLayout
import com.nedmah.textlector.ui.presentation.components.UpdateReadySnackbarEffect
import com.nedmah.textlector.ui.presentation.components.bar.BottomNavBar
import com.nedmah.textlector.ui.presentation.components.bar.SideNavBar
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.koinInject

@Composable
fun TextLectorNavGraph() {

    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination
    val showNavigation = topLevelDestinations.any { currentDestination.isTopLevel(it.route) }
    val snackbarHostState = remember { SnackbarHostState() }

    val contentInsets = if (currentDestination?.hasRoute<ReaderRoute>() == true) {
        WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    } else {
        ScaffoldDefaults.contentWindowInsets
    }

    val openReaderFromPlayer: (String) -> Unit = { documentId ->
        navController.navigate(ReaderRoute(documentId)) { launchSingleTop = true }
    }

    UpdateReadyPrompt(visible = showNavigation, hostState = snackbarHostState)
    OpenImportOnShare(navController)

    ProvideWideLayout {
        val isWide = LocalWideLayout.current

        Scaffold(
            contentWindowInsets = contentInsets,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigation && !isWide) CompactBottomBar(navController, openReaderFromPlayer)
            }
        ) { paddingValues ->
            Row(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                if (isWide) {
                    SideNavBar(navController)
                    VerticalDivider(color = MaterialTheme.colorScheme.outline)
                }

                Column(modifier = Modifier.weight(1f)) {
                    AppNavHost(navController, modifier = Modifier.weight(1f))
                    if (isWide && showNavigation) MiniPlayerHost(openReaderFromPlayer)
                }
            }
        }
    }
}

@Composable
private fun CompactBottomBar(navController: NavController, onOpenReader: (String) -> Unit) {
    Column {
        MiniPlayerHost(onOpenReader)
        BottomNavBar(navController = navController)
    }
}

@Composable
private fun UpdateReadyPrompt(visible: Boolean, hostState: SnackbarHostState) {
    val appUpdater: AppUpdater = koinInject()
    val updateReady by appUpdater.updateReady.collectAsStateWithLifecycle()
    UpdateReadySnackbarEffect(
        visible = updateReady && visible,
        hostState = hostState,
        onRestart = appUpdater::completeUpdate,
    )
}

@Composable
private fun OpenImportOnShare(navController: NavController) {
    val incomingShares: IncomingShares = koinInject()
    LaunchedEffect(navController) {
        incomingShares.pending.filterNotNull().collect {
            navController.navigateToTopLevel(ImportRoute)
        }
    }
}
