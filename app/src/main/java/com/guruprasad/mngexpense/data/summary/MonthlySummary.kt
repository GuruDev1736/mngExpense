package com.guruprasad.mngexpense.data.summary

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import com.guruprasad.mngexpense.MainActivity
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.local.ExpenseDao
import com.guruprasad.mngexpense.domain.CategoryStore
import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** One month's spending, for the summary notification. */
data class MonthTotals(
    val month: YearMonth,
    val total: Double,
    /** The month before, to compare with; 0 when there were no expenses. */
    val previousTotal: Double,
    /** Name of the category with the most spending, or null if none. */
    val topCategory: String?,
    val topAmount: Double
)

/**
 * On the 1st of each month: "November: you spent ₹18,400 · 12% less than October · most on
 * Food (₹6,200)". Runs from the daily reminder alarm, so it needs no scheduling of its own and
 * catches up if the phone was off on the 1st. Tapping it opens the dashboard on that month.
 */
object MonthlySummary {
    private const val CHANNEL_ID = "monthly_summary"
    private const val NOTIF_ID = 600
    private const val PREFS = "summary_prefs"
    private const val KEY_LAST_MONTH = "last_summarized_month" // "2026-11"

    /** Below this change (in %), the months count as "about the same". */
    const val SAME_PERCENT = 1

    /**
     * The month to summarize now, or null. [lastDone] is the last month already summarized;
     * null on the first run, when nothing is shown (the first summary comes next month).
     */
    fun due(today: LocalDate, lastDone: YearMonth?): YearMonth? {
        val previous = YearMonth.from(today).minusMonths(1)
        return if (lastDone != null && lastDone < previous) previous else null
    }

    /** Whole-number % change from [previous] to [total]; null when there's nothing to compare. */
    fun percentChange(total: Double, previous: Double): Int? =
        if (previous <= 0.0) null else ((total - previous) / previous * 100).roundToInt()

    private fun monthName(m: YearMonth) = m.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

    /** Title and text of the notification. */
    fun texts(t: MonthTotals): Pair<String, String> {
        val title = AppText.get(R.string.summary_title, monthName(t.month), money(t.total, rounded = true))
        val previousName = monthName(t.month.minusMonths(1))
        val parts = mutableListOf<String>()
        percentChange(t.total, t.previousTotal)?.let { p ->
            parts += when {
                abs(p) < SAME_PERCENT -> AppText.get(R.string.summary_same, previousName)
                p < 0 -> AppText.get(R.string.summary_less, -p, previousName)
                else -> AppText.get(R.string.summary_more, p, previousName)
            }
        }
        t.topCategory?.let { parts += AppText.get(R.string.summary_top, it, money(t.topAmount, rounded = true)) }
        if (parts.isEmpty()) parts += AppText.get(R.string.summary_tap)
        // "most on Food" starts the line when there's no comparison: capitalize it (no-op in Devanagari)
        return title to parts.joinToString(" · ").replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }

    /** Shows the summary if one is due. Called once a day; never shows the same month twice. */
    suspend fun maybeNotify(context: Context, dao: ExpenseDao, today: LocalDate = LocalDate.now()) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastDone = prefs.getString(KEY_LAST_MONTH, null)?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
        if (lastDone == null) {
            // First run: start counting from here, so the first summary is for a month in use
            prefs.edit { putString(KEY_LAST_MONTH, YearMonth.from(today).minusMonths(1).toString()) }
            return
        }
        val month = due(today, lastDone) ?: return
        prefs.edit { putString(KEY_LAST_MONTH, month.toString()) } // once, even if nothing is shown
        val totals = load(dao, month)
        if (totals.total <= 0.0) return // nothing spent: nothing to tell
        notify(context, totals)
    }

    private suspend fun load(dao: ExpenseDao, month: YearMonth): MonthTotals {
        suspend fun rows(m: YearMonth) = dao.categoryTotals(m.atDay(1).toEpochDay(), m.plusMonths(1).atDay(1).toEpochDay())
        val current = rows(month)
        val top = current.maxByOrNull { it.total }
        return MonthTotals(
            month = month,
            total = current.sumOf { it.total },
            previousTotal = rows(month.minusMonths(1)).sumOf { it.total },
            topCategory = top?.let { (CategoryStore.find(it.category) ?: CategoryStore.fallback(it.category)).displayName },
            topAmount = top?.total ?: 0.0
        )
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID, context.getString(R.string.summary_channel), NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.summary_channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // checked with areNotificationsEnabled()
    fun notify(context: Context, totals: MonthTotals) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        createChannel(context)
        val open = PendingIntent.getActivity(
            context, NOTIF_ID, MainActivity.monthIntent(context, totals.month),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val (title, text) = texts(totals)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_budget)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        nm.notify(NOTIF_ID, notification)
    }
}
