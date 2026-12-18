package com.guruprasad.mngexpense.ui.update

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import com.guruprasad.mngexpense.data.reminder.ReminderPrefs

/**
 * Put once at the top of the app. On Android 13+, asks for the notification permission once. New
 * users are asked in the welcome screens instead, if they turn the daily reminder on; this is for
 * people updating from a version that never asked, or who restored a backup. After a no it
 * doesn't ask again; Settings → Daily reminder shows an "Allow" link.
 */
@Composable
fun NotificationPermissionHost() {
    if (Build.VERSION.SDK_INT < 33) return // notifications are allowed by default before Android 13
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (ReminderPrefs.askedPermission(context)) return@LaunchedEffect
        ReminderPrefs.setAskedPermission(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
