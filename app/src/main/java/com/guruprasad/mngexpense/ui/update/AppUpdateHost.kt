package com.guruprasad.mngexpense.ui.update

import com.guruprasad.mngexpense.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.data.update.UpdateState
import kotlinx.coroutines.launch

/**
 * Put once at the top of the app. Checks Google Play for an update when the app starts, picks
 * up an unfinished one when the user comes back, and shows "Update downloaded · Restart" once a
 * flexible update is ready.
 */
@Composable
fun AppUpdateHost() {
    val updates = (LocalContext.current.applicationContext as MngExpenseApp).appUpdates
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        updates.onFlowResult(it.resultCode)
    }
    DisposableEffect(launcher) {
        updates.attach(launcher)
        onDispose { updates.detach(launcher) }
    }
    LaunchedEffect(Unit) { updates.checkOnLaunch() }
    LifecycleResumeEffect(Unit) {
        scope.launch { updates.onResume() }
        onPauseOrDispose { }
    }

    val state by updates.state.collectAsStateWithLifecycle()
    // "×" hides the bar until the next time the app comes back; Play keeps the download
    var hidden by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        hidden = false
        onPauseOrDispose { }
    }
    if (state == UpdateState.Downloaded && !hidden) {
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(12.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Snackbar(
                action = {
                    TextButton(
                        onClick = updates::completeUpdate,
                        colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor)
                    ) { Text(stringResource(R.string.update_restart)) }
                },
                dismissAction = {
                    IconButton(onClick = { hidden = true }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.update_later), tint = SnackbarDefaults.dismissActionContentColor)
                    }
                }
            ) {
                Text(stringResource(R.string.update_downloaded))
            }
        }
    }
}
