package com.guruprasad.mngexpense.data.onboarding

import android.content.Context
import androidx.core.content.edit

/** Progress through the welcome screens, so closing the app midway continues where it stopped. */
object OnboardingPrefs {
    private const val FILE = "onboarding_prefs"
    private const val KEY_STARTED = "started"
    private const val KEY_DONE = "done"
    private const val KEY_PAGE = "page"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun started(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_STARTED, false)
    fun setStarted(ctx: Context) = prefs(ctx).edit { putBoolean(KEY_STARTED, true) }

    fun done(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_DONE, false)
    fun setDone(ctx: Context) = prefs(ctx).edit { putBoolean(KEY_DONE, true) }

    fun page(ctx: Context): Int = prefs(ctx).getInt(KEY_PAGE, 0)
    fun setPage(ctx: Context, page: Int) = prefs(ctx).edit { putInt(KEY_PAGE, page) }
}

object OnboardingPolicy {
    /**
     * New installs see the welcome screens once; people updating from a version without them
     * never do. They're recognised by what earlier versions leave behind: expenses, an answered
     * "Restore your backup?" or an asked notification permission.
     *
     * [started] comes first: a new user who adds an expense from the tile, or allows
     * notifications on the last screen, before finishing is still a new user.
     */
    fun shouldShow(
        done: Boolean,
        started: Boolean,
        hasExpenses: Boolean,
        restoreAnswered: Boolean,
        askedNotifications: Boolean
    ): Boolean = when {
        done -> false
        started -> true
        else -> !hasExpenses && !restoreAnswered && !askedNotifications
    }
}
