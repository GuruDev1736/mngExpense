package com.guruprasad.mngexpense.ui.screens.backup

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import com.guruprasad.mngexpense.data.analytics.RestoreFrom
import com.guruprasad.mngexpense.R
import androidx.compose.ui.res.stringResource
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.data.backup.BackupPrefs
import com.guruprasad.mngexpense.data.backup.BackupStorage
import com.guruprasad.mngexpense.data.backup.LoadedBackup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RestorePromptState {
    data object Hidden : RestorePromptState
    data object Checking : RestorePromptState
    /**
     * The app can't see backups from before the install yet: "Used MngExpense before?".
     * Android 11+ asks the user to pick the backup folder, Android 7–10 for the storage permission.
     */
    data object AskAccess : RestorePromptState
    data class Found(val backup: LoadedBackup) : RestorePromptState
    data object Restoring : RestorePromptState
}

/**
 * The question shown on the first launch after an install, when the app is empty:
 * "Restore your backup?". Asked once; answering No keeps the file, so it can still be restored
 * later from Settings → Backup & restore.
 */
class RestorePromptViewModel(private val app: MngExpenseApp) : ViewModel() {
    private val repository = app.backupRepository

    private val _state = MutableStateFlow<RestorePromptState>(RestorePromptState.Checking)
    val state: StateFlow<RestorePromptState> = _state.asStateFlow()

    /** Shown once as a toast. */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = when {
                BackupPrefs.restorePromptHandled(app) -> RestorePromptState.Hidden
                // Already has data (e.g. an update, not a new install): nothing to ask
                repository.expenseCount() > 0 -> {
                    BackupPrefs.setRestorePromptHandled(app)
                    RestorePromptState.Hidden
                }
                BackupStorage.canFindOldBackups(app) -> search()
                else -> RestorePromptState.AskAccess
            }
        }
    }

    /** Set once a backup was restored. */
    private val _restored = MutableStateFlow(false)
    val restored: StateFlow<Boolean> = _restored.asStateFlow()

    /** "I have a backup" on the welcome screen: asks again, also after "Start fresh". */
    fun reopen() {
        if (_state.value == RestorePromptState.Hidden) _state.value = RestorePromptState.AskAccess
    }

    /** The welcome screens were finished, and had offered it: don't ask again. */
    fun dismiss() {
        BackupPrefs.setRestorePromptHandled(app)
        _state.value = RestorePromptState.Hidden
    }

    /** Android 7–10: the storage permission may have just been granted: look for a backup now. */
    fun onAccessChecked(granted: Boolean) {
        if (BackupStorage.isScoped || !granted || _state.value != RestorePromptState.AskAccess) return
        _state.value = RestorePromptState.Checking
        viewModelScope.launch {
            _state.value = search()
            if (_state.value == RestorePromptState.Hidden) _message.value = app.getString(R.string.backup_none_in_folder)
        }
    }

    /** Android 11+: the user picked a folder: look for a backup in it. */
    fun onFolderPicked(tree: Uri) {
        if (_state.value != RestorePromptState.AskAccess) return
        _state.value = RestorePromptState.Checking
        viewModelScope.launch {
            val found = try {
                BackupStorage.setFolder(app, tree)
                repository.findLatest()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
            if (found != null) {
                _state.value = RestorePromptState.Found(found)
            } else {
                // Wrong folder, or really no backup: let them pick again or start fresh
                _state.value = RestorePromptState.AskAccess
                _message.value = app.getString(R.string.backup_none_in_folder)
            }
        }
    }

    private suspend fun search(): RestorePromptState {
        val found = try {
            repository.findLatest()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
        if (found == null) {
            // Nothing to restore: a new user. Don't ask again.
            BackupPrefs.setRestorePromptHandled(app)
            return RestorePromptState.Hidden
        }
        return RestorePromptState.Found(found)
    }

    fun restore(backup: LoadedBackup) {
        _state.value = RestorePromptState.Restoring
        viewModelScope.launch {
            _message.value = try {
                repository.restore(backup)
                Analytics.log(AppEvent.BACKUP_RESTORED, Detail("from", RestoreFrom.FIRST_LAUNCH))
                BackupPrefs.setRestorePromptHandled(app)
                _state.value = RestorePromptState.Hidden
                _restored.value = true
                app.resources.getQuantityString(R.plurals.backup_restored, backup.expenseCount, backup.expenseCount)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _state.value = RestorePromptState.Found(backup) // let them try again or skip
                app.getString(R.string.restore_failed, e.message ?: e.javaClass.simpleName)
            }
        }
    }

    /** "No" / "Start fresh": the backup file stays where it is. */
    fun startFresh() {
        BackupPrefs.setRestorePromptHandled(app)
        _state.value = RestorePromptState.Hidden
        _message.value = app.getString(R.string.restore_later_hint)
    }

    fun messageShown() {
        _message.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RestorePromptViewModel(this[APPLICATION_KEY] as MngExpenseApp) }
        }
    }
}

/** Put once at the top of the app; shows nothing unless a restore question is due. */
@Composable
fun RestorePrompt(vm: RestorePromptViewModel = viewModel(factory = RestorePromptViewModel.Factory)) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val requestAccess = rememberBackupAccessRequester(vm::onAccessChecked)
    val pickFolder = rememberBackupFolderPicker(vm::onFolderPicked)

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            vm.messageShown()
        }
    }

    // Only a button choice closes these: tapping outside must not skip the question by accident
    val properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    val folder = BackupStorage.displayPath(context)

    when (val s = state) {
        RestorePromptState.Hidden, RestorePromptState.Checking -> Unit

        RestorePromptState.AskAccess -> AlertDialog(
            onDismissRequest = {},
            properties = properties,
            icon = { Icon(Icons.Filled.Restore, contentDescription = null) },
            title = { Text(stringResource(R.string.restore_used_before)) },
            text = {
                Text(
                    if (BackupStorage.isScoped) {
                        stringResource(R.string.restore_choose_folder_message, folder)
                    } else {
                        stringResource(R.string.restore_check_message, folder)
                    }
                )
            },
            confirmButton = {
                if (BackupStorage.isScoped) TextButton(onClick = pickFolder) { Text(stringResource(R.string.restore_choose_folder)) }
                else TextButton(onClick = requestAccess) { Text(stringResource(R.string.restore_check)) }
            },
            dismissButton = { TextButton(onClick = vm::startFresh) { Text(stringResource(R.string.restore_start_fresh)) } }
        )

        is RestorePromptState.Found -> {
            val b = s.backup.backup
            AlertDialog(
                onDismissRequest = {},
                properties = properties,
                icon = { Icon(Icons.Filled.Restore, contentDescription = null) },
                title = { Text(stringResource(R.string.restore_found_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.restore_found_message,
                            formatBackupTime(b.createdAt),
                            backupContents(b.expenses.size, b.recurring.size, b.budgets.size),
                            folder
                        )
                    )
                },
                confirmButton = { TextButton(onClick = { vm.restore(s.backup) }) { Text(stringResource(R.string.restore_yes)) } },
                dismissButton = { TextButton(onClick = vm::startFresh) { Text(stringResource(R.string.restore_no)) } }
            )
        }

        RestorePromptState.Restoring -> AlertDialog(
            onDismissRequest = {},
            properties = properties,
            title = { Text(stringResource(R.string.restore_in_progress)) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(R.string.restore_in_progress_desc))
                }
            },
            confirmButton = {}
        )
    }
}
