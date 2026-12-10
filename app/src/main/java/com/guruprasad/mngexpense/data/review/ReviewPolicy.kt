package com.guruprasad.mngexpense.data.review

import android.content.Context
import androidx.core.content.edit

/**
 * When to ask for a Google Play rating. Only at a happy moment (just after an expense is saved),
 * and only from someone who really uses the app: expenses on [MIN_DAYS_WITH_EXPENSES] different
 * days and the app in use for at least [MIN_DAYS_INSTALLED] days. Never more than [MAX_ASKS]
 * times, and at least [ASK_AGAIN_AFTER_DAYS] apart.
 *
 * Google Play also limits how often the rating card really appears, so asking doesn't always
 * show it; that's expected.
 */
object ReviewPolicy {
    const val MIN_DAYS_WITH_EXPENSES = 7
    const val MIN_DAYS_INSTALLED = 7
    const val ASK_AGAIN_AFTER_DAYS = 120
    const val MAX_ASKS = 3

    private const val DAY_MS = 24L * 60 * 60 * 1000

    /**
     * @param daysWithExpenses different days on which the user added an expense themselves
     * @param installedAt when the app was first installed on this phone
     * @param lastAskedAt when we last asked, or null if never
     * @param askCount how many times we have asked so far
     */
    fun shouldAsk(
        daysWithExpenses: Int,
        installedAt: Long,
        lastAskedAt: Long?,
        askCount: Int,
        now: Long
    ): Boolean {
        if (askCount >= MAX_ASKS) return false
        if (daysWithExpenses < MIN_DAYS_WITH_EXPENSES) return false
        if (now - installedAt < MIN_DAYS_INSTALLED * DAY_MS) return false
        if (lastAskedAt != null && now - lastAskedAt < ASK_AGAIN_AFTER_DAYS * DAY_MS) return false
        return true
    }
}

/** Remembers when and how often we asked for a rating. */
object ReviewPrefs {
    private const val FILE = "review_prefs"
    private const val KEY_LAST_ASKED = "last_asked_at"
    private const val KEY_ASK_COUNT = "ask_count"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lastAskedAt(ctx: Context): Long? = prefs(ctx).getLong(KEY_LAST_ASKED, 0L).takeIf { it > 0 }
    fun askCount(ctx: Context): Int = prefs(ctx).getInt(KEY_ASK_COUNT, 0)

    fun recordAsked(ctx: Context, at: Long) = prefs(ctx).edit {
        putLong(KEY_LAST_ASKED, at)
        putInt(KEY_ASK_COUNT, askCount(ctx) + 1)
    }
}
