package com.guruprasad.mngexpense.ui.screens.backup

import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.R
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.guruprasad.mngexpense.data.backup.BackupStorage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** "21 Nov 2026, 9:30 am" in the phone's language and time zone. */
fun formatBackupTime(epochMillis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))

/** "8 expenses, 2 recurring expenses and 1 budget". */
fun backupContents(expenses: Int, recurring: Int, budgets: Int): String = AppText.get(
    R.string.backup_contents,
    AppText.plural(R.plurals.count_expenses, expenses, expenses),
    AppText.plural(R.plurals.count_recurring, recurring, recurring),
    AppText.plural(R.plurals.count_budgets, budgets, budgets)
)

fun formatSize(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

/**
 * Android 7–10: returns a function that asks for the storage permission. [onChecked] runs once
 * the answer is known, and on every resume (so a change made in Settings is picked up too).
 * Android 11+ needs no permission: see [rememberBackupFolderPicker].
 */
@Composable
fun rememberBackupAccessRequester(onChecked: (granted: Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val callback by rememberUpdatedState(onChecked)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        callback(BackupStorage.hasAccess(context))
    }
    LifecycleResumeEffect(Unit) {
        callback(BackupStorage.hasAccess(context))
        onPauseOrDispose { }
    }
    return { launcher.launch(BackupStorage.legacyPermissions) }
}

/**
 * Android 11+: returns a function that opens the system folder picker at the backup folder.
 * [onPicked] gets the folder the user chose (nothing happens if they back out).
 */
@Composable
fun rememberBackupFolderPicker(onPicked: (Uri) -> Unit): () -> Unit {
    val context = LocalContext.current
    val callback by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(callback)
    }
    return { launcher.launch(BackupStorage.pickerStart(context)) }
}
