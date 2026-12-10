package com.guruprasad.mngexpense.data.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.guruprasad.mngexpense.data.service.ShakeService
import com.guruprasad.mngexpense.data.reminder.DailyReminder
import com.guruprasad.mngexpense.util.ShakePrefs

/**
 * After a reboot or app update: restarts shake detection and sets the daily reminder again
 * (alarms don't survive a reboot). After a clock or time-zone change: moves the reminder.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyReminder.schedule(context)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            if (ShakePrefs.isEnabled(context)) {
                try {
                    ShakeService.start(context)
                } catch (e: Exception) {
                    Log.e("BootReceiver", "Could not start ShakeService", e)
                }
            }
        }
    }
}