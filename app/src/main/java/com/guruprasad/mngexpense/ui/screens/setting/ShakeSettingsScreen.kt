package com.guruprasad.mngexpense.ui.screens.setting

import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material.icons.filled.Alarm
import androidx.core.app.NotificationManagerCompat
import com.guruprasad.mngexpense.data.reminder.DailyReminder
import com.guruprasad.mngexpense.data.reminder.ReminderPrefs
import com.guruprasad.mngexpense.util.Language
import com.guruprasad.mngexpense.util.AppLanguage
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material.icons.filled.Language
import android.app.Activity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.layout.size
import com.guruprasad.mngexpense.data.update.UpdateState
import com.guruprasad.mngexpense.data.update.CheckResult
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.SystemUpdate
import android.Manifest
import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon as SystemIcon
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.service.ShakeService
import com.guruprasad.mngexpense.data.tile.QuickAddTileService
import com.guruprasad.mngexpense.data.widget.TodayWidgetReceiver
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.guruprasad.mngexpense.util.ShakePrefs
import com.guruprasad.mngexpense.data.backup.BackupPrefs
import com.guruprasad.mngexpense.data.backup.BackupSchedule
import com.guruprasad.mngexpense.ui.screens.backup.formatBackupTime
import androidx.compose.foundation.clickable

/** Permission status, re-checked every time the user comes back from Settings. */
private data class PermState(
    val overlay: Boolean = false,
    val notifications: Boolean = true,
    val battery: Boolean = false,
    val fullScreen: Boolean = true
)

private fun readPerms(ctx: Context) = PermState(
    overlay = Settings.canDrawOverlays(ctx),
    notifications = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED,
    battery = (ctx.getSystemService(Context.POWER_SERVICE) as PowerManager)
        .isIgnoringBatteryOptimizations(ctx.packageName),
    fullScreen = Build.VERSION.SDK_INT < 34 ||
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).canUseFullScreenIntent()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShakeSettingsScreen(
    onBack: (() -> Unit)? = null,
    onOpenBackup: () -> Unit = {},
    onOpenCategories: () -> Unit = {}
) {
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    var enabled by remember { mutableStateOf(ShakePrefs.isEnabled(context)) }
    var sensitivity by remember { mutableFloatStateOf(ShakePrefs.sensitivity(context).toFloat()) }
    var perms by remember { mutableStateOf(readPerms(context)) }

    // Refresh permission status whenever the screen resumes (e.g. back from Settings)
    LifecycleResumeEffect(Unit) {
        perms = readPerms(context)
        onPauseOrDispose { }
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        perms = readPerms(context)
    }

    fun openSettings(action: String, withPackage: Boolean = true) {
        val intent = if (withPackage) Intent(action, Uri.parse("package:${context.packageName}"))
        else Intent(action)
        try {
            context.startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_settings)) },
                navigationIcon = {
                    // No arrow when shown as a tab of the bottom bar / side rail
                    if (onBack != null) IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.settings_general), style = MaterialTheme.typography.titleMedium)

            // ---- Language ----
            LanguageCard()

            // ---- Currency ----
            CurrencyCard()

            // ---- Categories ----
            CategoriesCard(onClick = onOpenCategories)

            // ---- Daily reminder ----
            ReminderCard()

            // ---- Backup & restore ----
            BackupCard(onClick = onOpenBackup)

            // ---- App version + Google Play update ----
            UpdateCard()

            // ---- Quick add: tile + home-screen widget ----
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.settings_quick_add), style = MaterialTheme.typography.titleMedium)
            QuickTileCard()
            WidgetCard()

            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.settings_shake), style = MaterialTheme.typography.titleMedium)

            // ---- Status + main switch ----
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (enabled && perms.overlay) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.shake_toggle), style = MaterialTheme.typography.titleMedium)
                        Text(
                            when {
                                !enabled -> stringResource(R.string.shake_off)
                                perms.overlay -> stringResource(R.string.shake_ready)
                                else -> stringResource(R.string.shake_needs_overlay)
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { on ->
                            enabled = on
                            ShakePrefs.setEnabled(context, on)
                            if (on) {
                                ShakeService.start(context)
                                if (!perms.overlay) {
                                    Toast.makeText(context, resources.getString(R.string.shake_allow_overlay_toast), Toast.LENGTH_LONG).show()
                                }
                            } else {
                                ShakeService.stop(context)
                            }
                        }
                    )
                }
            }

            // ---- Sensitivity ----
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.shake_sensitivity), style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = sensitivity,
                        onValueChange = { sensitivity = it },
                        onValueChangeFinished = {
                            ShakePrefs.setSensitivity(context, sensitivity.toInt())
                            if (enabled) ShakeService.start(context) // service reloads the threshold
                        },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                    Row {
                        Text(stringResource(R.string.shake_hard), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.shake_light), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // ---- Permissions ----
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.shake_setup), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.shake_setup_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PermissionRow(
                title = stringResource(R.string.perm_overlay),
                subtitle = stringResource(R.string.perm_overlay_desc),
                granted = perms.overlay,
                onClick = { openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) }
            )
            if (Build.VERSION.SDK_INT >= 33) {
                PermissionRow(
                    title = stringResource(R.string.perm_notifications),
                    subtitle = stringResource(R.string.perm_notifications_desc),
                    granted = perms.notifications,
                    onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }
            PermissionRow(
                title = stringResource(R.string.perm_battery),
                subtitle = stringResource(R.string.perm_battery_desc),
                granted = perms.battery,
                onClick = { openSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, withPackage = false) }
            )
            if (Build.VERSION.SDK_INT >= 34) {
                PermissionRow(
                    title = stringResource(R.string.perm_full_screen),
                    subtitle = stringResource(R.string.perm_full_screen_desc),
                    granted = perms.fullScreen,
                    onClick = { openSettings(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT) }
                )
            }
            PermissionRow(
                title = stringResource(R.string.perm_autostart),
                subtitle = stringResource(R.string.perm_autostart_desc),
                granted = null,
                onClick = { openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS) }
            )
        }
    }
}

@Composable
private fun PermissionRow(title: String, subtitle: String, granted: Boolean?, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            when (granted) {
                true -> Icon(Icons.Filled.CheckCircle, stringResource(R.string.cd_allowed), tint = MaterialTheme.colorScheme.primary)
                false -> Icon(Icons.Filled.Warning, stringResource(R.string.cd_not_allowed), tint = MaterialTheme.colorScheme.error)
                null -> Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Explains the "Add expense" Quick Settings tile and, on Android 13+, adds it in one tap. */
@Composable
private fun QuickTileCard() {
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    val tileLabel = stringResource(R.string.tile_add_expense) // configuration-aware
    var status by remember { mutableStateOf<String?>(null) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_tile_add_expense), contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.tile_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.tile_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(onClick = {
                    val statusBar = context.getSystemService(StatusBarManager::class.java)
                    statusBar.requestAddTileService(
                        ComponentName(context, QuickAddTileService::class.java),
                        tileLabel,
                        SystemIcon.createWithResource(context, R.drawable.ic_tile_add_expense),
                        context.mainExecutor
                    ) { result ->
                        status = when (result) {
                            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> resources.getString(R.string.tile_added)
                            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> resources.getString(R.string.tile_already_added)
                            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> null // user said no
                            else -> resources.getString(R.string.tile_add_failed)
                        }
                    }
                }) { Text(stringResource(R.string.tile_add)) }
                status?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text(
                    stringResource(R.string.tile_manual),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


/** Explains the "Today's spending" widget and offers to pin it (launchers that support it). */
@Composable
private fun WidgetCard() {
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    val scope = rememberCoroutineScope()
    val pinSupported = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            android.appwidget.AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
    }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.PieChart, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.widget_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.widget_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (pinSupported) {
                Button(onClick = {
                    scope.launch {
                        GlanceAppWidgetManager(context)
                            .requestPinGlanceAppWidget(TodayWidgetReceiver::class.java)
                    }
                }) { Text(stringResource(R.string.widget_add)) }
            } else {
                Text(
                    stringResource(R.string.widget_manual),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/** Settings → Backup & restore: shows the schedule and last backup, opens the backup screen. */
@Composable
private fun BackupCard(onClick: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    var summary by remember { mutableStateOf("") }
    // Re-read when coming back from the backup screen
    LifecycleResumeEffect(Unit) {
        val schedule = BackupPrefs.schedule(context)
        val last = BackupPrefs.lastBackupAt(context)?.let { resources.getString(R.string.backup_card_last, formatBackupTime(it)) } ?: resources.getString(R.string.backup_card_none)
        summary = resources.getString(
            R.string.backup_card_summary,
            if (schedule == BackupSchedule.OFF) resources.getString(R.string.backup_card_schedule_off)
            else resources.getString(R.string.backup_card_schedule, schedule.label),
            last
        )
        onPauseOrDispose { }
    }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.backup_title), style = MaterialTheme.typography.titleSmall)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Settings → Language: English, मराठी, हिंदी or the phone's language. */
@Composable
private fun LanguageCard() {
    val context = LocalContext.current
    val activity = context as? Activity
    val current = remember { AppLanguage.current(context) }
    var picking by remember { mutableStateOf(false) }
    val systemDefault = stringResource(R.string.language_system)
    fun nameOf(language: Language) = language.nativeName ?: systemDefault

    Card(
        Modifier.fillMaxWidth().clickable { picking = true },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                // Also in English, so someone who picked the wrong language can find the way back
                val title = stringResource(R.string.language_title)
                Text(if (title == "Language") title else "$title · Language", style = MaterialTheme.typography.titleSmall)
                Text(nameOf(current), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }

    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.language_title)) },
            text = {
                Column {
                    Language.entries.forEach { language ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    picking = false
                                    if (language != current && activity != null) AppLanguage.set(activity, language)
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = language == current, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(nameOf(language), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

/**
 * Settings → Daily reminder: always on; tap to change the time (default 12 PM). Shows an "Allow"
 * link when the app's notifications are blocked, since the reminder can't appear then.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderCard() {
    val context = LocalContext.current
    var time by remember { mutableStateOf(ReminderPrefs.time(context)) }
    var picking by remember { mutableStateOf(false) }
    var notificationsAllowed by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose { }
    }
    fun openNotificationSettings() = context.startActivity(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }
    )
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsAllowed = granted
        // After two refusals Android stops showing the dialog: send the user to settings instead
        if (!granted) openNotificationSettings()
    }
    // The phone's own 12/24-hour setting, in the app's language (digits stay 1 2 3)
    val timeText = remember(time) {
        android.text.format.DateFormat.getTimeFormat(context).format(
            java.util.Date.from(java.time.LocalDate.now().atTime(time).atZone(java.time.ZoneId.systemDefault()).toInstant())
        )
    }

    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { picking = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.reminder_on_desc, timeText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(timeText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (!notificationsAllowed) {
                Row(
                    Modifier.padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.budget_notifications_off), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        if (Build.VERSION.SDK_INT >= 33) askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else openNotificationSettings()
                    }) { Text(stringResource(R.string.action_allow)) }
                }
            }
        }
    }

    if (picking) {
        val state = rememberTimePickerState(
            initialHour = time.hour,
            initialMinute = time.minute,
            is24Hour = android.text.format.DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.reminder_time)) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    picking = false
                    time = java.time.LocalTime.of(state.hour, state.minute)
                    ReminderPrefs.setTime(context, time)
                    DailyReminder.schedule(context)
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

/** Settings → Check for updates: the app version, and a Google Play update check. */
@Composable
private fun UpdateCard() {
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    val updates = (context.applicationContext as com.guruprasad.mngexpense.MngExpenseApp).appUpdates
    val scope = rememberCoroutineScope()
    val state by updates.state.collectAsStateWithLifecycle()
    var checking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val summary = when (val s = state) {
        is UpdateState.Downloading -> s.percent?.let { stringResource(R.string.update_downloading_percent, it) }
            ?: stringResource(R.string.update_downloading)
        UpdateState.Downloaded -> stringResource(R.string.update_card_downloaded)
        UpdateState.Idle -> message ?: if (checking) stringResource(R.string.update_checking) else stringResource(R.string.update_card_hint)
    }
    Card(
        Modifier.fillMaxWidth().clickable(enabled = !checking && state !is UpdateState.Downloading) {
            if (state == UpdateState.Downloaded) {
                updates.completeUpdate()
                return@clickable
            }
            checking = true
            message = null
            scope.launch {
                message = when (val r = updates.check(manual = true)) {
                    CheckResult.UpToDate -> resources.getString(R.string.update_up_to_date)
                    CheckResult.Started, CheckResult.Skipped -> null
                    CheckResult.NotFromPlay -> resources.getString(R.string.update_not_from_play)
                    is CheckResult.Failed -> resources.getString(R.string.update_failed)
                }
                checking = false
            }
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.update_card_title, updates.versionName), style = MaterialTheme.typography.titleSmall)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (checking) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        }
    }
}

/** Settings → Categories: how many there are; opens the categories screen. */
@Composable
private fun CategoriesCard(onClick: () -> Unit) {
    val count = com.guruprasad.mngexpense.domain.CategoryStore.all.size // Compose state: updates by itself
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.categories_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    pluralStringResource(R.plurals.categories_card_summary, count, count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
