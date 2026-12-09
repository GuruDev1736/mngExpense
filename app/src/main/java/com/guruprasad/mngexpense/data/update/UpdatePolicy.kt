package com.guruprasad.mngexpense.data.update

import android.content.Context
import androidx.core.content.edit

/** What to do about an update Google Play offers. */
enum class UpdateAction {
    NONE,
    /** Download in the background while the app is used; "Restart" when ready. */
    FLEXIBLE,
    /** Full-screen Play update that must finish before the app is used. */
    IMMEDIATE
}

/**
 * Flexible updates normally; an **urgent** one is immediate. Urgent means it was published with
 * a high priority (set through the Play Developer API) or the user has ignored it for a week.
 */
object UpdatePolicy {
    /** An update this many days old (since Play first offered it on this phone) is urgent. */
    const val URGENT_AFTER_DAYS = 7

    /** Priority 0–5, set when publishing; this and above is urgent. */
    const val URGENT_PRIORITY = 4

    /** After "No thanks" on a flexible update, don't ask again on launch for this long. */
    const val ASK_AGAIN_AFTER_DAYS = 3

    private const val DAY_MS = 24L * 60 * 60 * 1000

    /**
     * @param manual the user tapped "Check for updates": ignore an earlier "No thanks"
     */
    fun decide(
        available: Boolean,
        flexibleAllowed: Boolean,
        immediateAllowed: Boolean,
        stalenessDays: Int?,
        priority: Int,
        declinedAt: Long?,
        now: Long,
        manual: Boolean = false
    ): UpdateAction {
        if (!available) return UpdateAction.NONE
        val urgent = priority >= URGENT_PRIORITY || (stalenessDays ?: 0) >= URGENT_AFTER_DAYS
        if (urgent && immediateAllowed) return UpdateAction.IMMEDIATE
        if (!flexibleAllowed) return if (immediateAllowed && manual) UpdateAction.IMMEDIATE else UpdateAction.NONE
        val recentlyDeclined = declinedAt != null && now - declinedAt < ASK_AGAIN_AFTER_DAYS * DAY_MS
        return if (manual || urgent || !recentlyDeclined) UpdateAction.FLEXIBLE else UpdateAction.NONE
    }
}

/** Remembers a "No thanks" to a flexible update, so the app doesn't ask on every launch. */
object UpdatePrefs {
    private const val FILE = "update_prefs"
    private const val KEY_DECLINED_AT = "declined_at"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun declinedAt(ctx: Context): Long? = prefs(ctx).getLong(KEY_DECLINED_AT, 0L).takeIf { it > 0 }
    fun setDeclined(ctx: Context, at: Long) = prefs(ctx).edit { putLong(KEY_DECLINED_AT, at) }
    fun clearDeclined(ctx: Context) = prefs(ctx).edit { remove(KEY_DECLINED_AT) }
}
