package com.nedmah.textlector.ui.presentation.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.update_ready_action
import textlector.composeapp.generated.resources.update_ready_message

// a downloaded store update waits for a restart
// a dismissed prompt stays hidden until the next launch
@Composable
fun UpdateReadySnackbarEffect(
    visible: Boolean,
    hostState: SnackbarHostState,
    onRestart: () -> Unit,
) {
    val message = stringResource(Res.string.update_ready_message)
    val action = stringResource(Res.string.update_ready_action)
    var dismissed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(visible, dismissed) {
        if (!visible || dismissed) return@LaunchedEffect
        val result = hostState.showSnackbar(
            message = message,
            actionLabel = action,
            withDismissAction = true,
            duration = SnackbarDuration.Indefinite,
        )
        when (result) {
            SnackbarResult.ActionPerformed -> onRestart()
            SnackbarResult.Dismissed -> dismissed = true
        }
    }
}