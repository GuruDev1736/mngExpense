package com.guruprasad.mngexpense.data.reminder

import com.guruprasad.mngexpense.data.analytics.EntryPoint
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import com.guruprasad.mngexpense.MainActivity
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.summary.MonthlySummary
import com.guruprasad.mngexpense.data.debt.DebtReminder
import com.guruprasad.mngexpense.util.AppText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * The daily reminder: on by default, at 12 PM. Turned on or off on the last welcome screen and in
 * Settings. The alarm itself always runs: it also checks the monthly summary and debts due.
 */
object ReminderPrefs {
    private const val FILE = "reminder_prefs"
    private const val KEY_MINUTE_OF_DAY = "minute_of_day"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_ASKED_PERMISSION = "asked_permission"
    val DEFAULT_TIME: LocalTime = LocalTime.NOON

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun time(ctx: Context): LocalTime {
        val m = prefs(ctx).getInt(KEY_MINUTE_OF_DAY, DEFAULT_TIME.hour * 60 + DEFAULT_TIME.minute)
        return LocalTime.of(m / 60, m % 60)
    }

    fun enabled(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_ENABLED, true)
    fun setEnabled(ctx: Context, enabled: Boolean) = prefs(ctx).edit { putBoolean(KEY_ENABLED, enabled) }

    /** True once the app has asked for the notification permission (asked only once, at first launch). */
    fun askedPermission(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_ASKED_PERMISSION, false)
    fun setAskedPermission(ctx: Context) = prefs(ctx).edit { putBoolean(KEY_ASKED_PERMISSION, true) }
    fun setTime(ctx: Context, time: LocalTime) = prefs(ctx).edit { putInt(KEY_MINUTE_OF_DAY, time.hour * 60 + time.minute) }
}

object ReminderSchedule {
    /** The next time the reminder should ring: today at [time] if still ahead, else tomorrow. */
    fun nextTrigger(now: LocalDateTime, time: LocalTime): LocalDateTime {
        val today = now.toLocalDate().atTime(time)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }
}

/**
 * "Did you add today's expenses?": one notification a day at 12 PM (or the time the user picked),
 * only if no expense was added for today. Uses an inexact alarm (no special permission); Android
 * may deliver it a few minutes late to save battery, which is fine for a reminder.
 */
object DailyReminder {
    private const val CHANNEL_ID = "daily_reminder"
    private const val NOTIF_ID = 500
    private const val REQUEST_CODE = 500
    private const val TAG = "DailyReminder"

    /** Sets the next alarm (replacing any earlier one). Safe to call any time. */
    fun schedule(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = alarmIntent(context)
        alarms.cancel(pending)
        val zone = ZoneId.systemDefault()
        val next = ReminderSchedule.nextTrigger(LocalDateTime.now(zone), ReminderPrefs.time(context))
        val at = next.atZone(zone).toInstant().toEpochMilli()
        try {
            // Fires even in Doze (battery saver), possibly a few minutes late
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        } catch (e: Exception) {
            Log.w(TAG, "Could not set the reminder alarm", e)
        }
    }

    private fun alarmIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, REQUEST_CODE, Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID, context.getString(R.string.reminder_title), NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.reminder_channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // checked with areNotificationsEnabled()
    fun notify(context: Context) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        createChannel(context)
        val open = PendingIntent.getActivity(
            context, REQUEST_CODE, MainActivity.addExpenseIntent(context, EntryPoint.DAILY_REMINDER),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val text = AppText.get(R.string.reminder_notif_text)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(AppText.get(R.string.reminder_notif_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        nm.notify(NOTIF_ID, notification)
    }

    /** Removes the reminder notification (e.g. once an expense is added). */
    fun dismiss(context: Context) = NotificationManagerCompat.from(context).cancel(NOTIF_ID)
}

/**
 * The alarm went off: remind if nothing was added for today, show last month's summary if one is
 * due, then set tomorrow's alarm.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? MngExpenseApp ?: return
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = LocalDate.now().toEpochDay()
                val addedToday = app.database.expenseDao().manualCountOn(today) > 0
                if (!addedToday && ReminderPrefs.enabled(app)) DailyReminder.notify(app)
            } catch (e: Exception) {
                Log.w("ReminderReceiver", "Reminder check failed", e)
            }
            try {
                // On the 1st (or the first day after it): last month's summary
                MonthlySummary.maybeNotify(app, app.database.expenseDao())
            } catch (e: Exception) {
                Log.w("ReminderReceiver", "Monthly summary failed", e)
            }
            try {
                // Lend & borrow: debts due today (or earlier, if the phone was off)
                DebtReminder.maybeNotify(app, app.debtRepository)
            } catch (e: Exception) {
                Log.w("ReminderReceiver", "Debt reminder failed", e)
            } finally {
                DailyReminder.schedule(app) // tomorrow's
                result.finish()
            }
        }
    }
}
