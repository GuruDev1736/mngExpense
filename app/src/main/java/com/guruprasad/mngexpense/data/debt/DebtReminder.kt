package com.guruprasad.mngexpense.data.debt

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.guruprasad.mngexpense.MainActivity
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.repository.DebtRepository
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * "Rahul owes you ₹500 — due today": one notification per open debt on its due date.
 * Runs with the daily reminder alarm; if the phone was off that day, it comes the next time the
 * alarm runs. Each due date is reminded once.
 */
object DebtReminder {
    private const val CHANNEL_ID = "debt_reminders"
    private const val NOTIF_BASE = 7000

    /** Title and text of the notification for [debt]. */
    fun texts(debt: Debt, today: LocalDate): Pair<String, String> {
        val amount = money(debt.remaining)
        val title = when (debt.direction) {
            DebtDirection.LENT -> AppText.get(R.string.debt_notif_owes_you, debt.person, amount)
            DebtDirection.BORROWED -> AppText.get(R.string.debt_notif_pay_back, debt.person, amount)
        }
        val due = debt.dueDate!!
        val whenText = if (due == today) AppText.get(R.string.debt_notif_due_today)
        else AppText.get(R.string.debt_notif_was_due, due.format(DateTimeFormatter.ofPattern("d MMM")))
        val text = when (debt.direction) {
            DebtDirection.LENT -> AppText.get(R.string.debt_notif_lent_text, whenText)
            DebtDirection.BORROWED -> whenText
        }
        return title to text
    }

    suspend fun maybeNotify(context: Context, repository: DebtRepository, today: LocalDate = LocalDate.now()) {
        // Off: wait, so the reminder still comes once notifications are allowed
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        for (debt in repository.dueForReminder(today)) {
            notify(context, debt, today)
            repository.markReminded(debt.id)
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID, context.getString(R.string.debts_title), NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.debt_channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // checked in maybeNotify
    private fun notify(context: Context, debt: Debt, today: LocalDate) {
        createChannel(context)
        val id = NOTIF_BASE + (debt.id % 100_000).toInt()
        val open = PendingIntent.getActivity(
            context, id, MainActivity.debtIntent(context, debt.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val (title, text) = texts(debt, today)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
