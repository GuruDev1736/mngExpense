package com.guruprasad.mngexpense.data.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Which screens and features are used (Firebase Analytics).
 *
 * Never what the user writes: no amounts, titles, notes, names, categories or payment apps. A detail
 * can only be a yes/no or one of the app's own enum values, so free text can't get in by accident.
 */
object Analytics {
    interface Sink {
        fun event(name: String, details: Map<String, String>)
        fun screen(name: String)
    }

    /** Null until [init], and in unit tests: then nothing is recorded. */
    @Volatile
    var sink: Sink? = null

    private var lastScreen: String? = null

    fun init(context: Context) {
        val firebase = FirebaseAnalytics.getInstance(context)
        sink = object : Sink {
            override fun event(name: String, details: Map<String, String>) =
                firebase.logEvent(name, bundle(details))

            override fun screen(name: String) =
                firebase.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle(mapOf(FirebaseAnalytics.Param.SCREEN_NAME to name)))
        }
    }

    fun log(event: AppEvent, vararg details: Detail) {
        sink?.event(event.id, details.associate { it.key to it.value })
    }

    /** Shown again after a rotation or a return to the app: counted once. */
    fun screen(name: String) {
        if (name == lastScreen) return
        lastScreen = name
        sink?.screen(name)
    }

    private fun bundle(values: Map<String, String>) = Bundle().apply {
        values.forEach { (key, value) -> putString(key, value) }
    }
}

/** Extra information about an event. Built only from a yes/no or an enum: see [Analytics]. */
class Detail private constructor(val key: String, val value: String) {
    constructor(key: String, yes: Boolean) : this(key, if (yes) "yes" else "no")
    constructor(key: String, choice: Enum<*>) : this(key, choice.name.lowercase())
}

/** What the user did. [id] is the name in Firebase: renaming one starts its count again from zero. */
enum class AppEvent {
    // Expenses
    EXPENSE_ADDED, EXPENSE_EDITED, EXPENSE_DELETED, PAY_APP_OPENED,

    // Recurring expenses
    RECURRING_ADDED, RECURRING_EDITED, RECURRING_DELETED, RECURRING_PAUSED,

    // Budgets
    BUDGET_SET, BUDGET_REMOVED, BUDGET_ALERTS_CHANGED,

    // Lend & borrow
    DEBT_ADDED, DEBT_EDITED, DEBT_DELETED, DEBT_PAYMENT_ADDED, DEBT_SETTLED, DEBT_REMINDER_SHARED,

    // Categories
    CATEGORY_ADDED, CATEGORY_EDITED, CATEGORY_DELETED, CATEGORY_MOVED, CATEGORIES_RESTORED,

    // Home and transactions
    PERIOD_CHANGED, CHART_OPENED, REPORT_EXPORTED, SEARCH_USED, FILTER_USED, SORT_CHANGED,

    // Backup
    BACKUP_MADE, BACKUP_SCHEDULE_CHANGED, BACKUP_RESTORED,

    // Quick ways in: see [EntryPoint]
    OPENED_FROM, TILE_ADDED, WIDGET_ADDED, SHAKE_CHANGED,

    // Settings
    LANGUAGE_CHANGED, CURRENCY_CHANGED, PAY_AFTER_ADDING_CHANGED, DAILY_REMINDER_CHANGED,
    REMINDER_TIME_CHANGED, UPDATE_CHECKED,

    // Welcome screens and App guide
    WELCOME_FINISHED, WELCOME_SKIPPED, GUIDE_STARTED, GUIDE_FINISHED,

    // Account. SIGN_UP and LOGIN are Firebase's own names for these, with a "method"
    SIGN_UP, LOGIN, SIGN_IN_FAILED, SIGN_IN_SKIPPED, PASSWORD_RESET_SENT, SIGNED_OUT, ACCOUNT_DELETED;

    val id: String = name.lowercase()
}

enum class SignInMethod { EMAIL, GOOGLE }

/** Why a sign-in ended without an error on screen (otherwise the reason is an AccountError). */
enum class SignInStop { CANCELLED }

enum class FilterType { DATE, CATEGORY, AMOUNT, KIND }

enum class BudgetType { OVERALL, CATEGORY }

/** Where a backup was restored: the first-launch question, or Menu → Backup & restore. */
enum class RestoreFrom { FIRST_LAUNCH, BACKUP_SCREEN }

/** How the app was opened, other than from its icon. */
enum class EntryPoint {
    TILE, WIDGET, SHORTCUT, SHAKE,
    DAILY_REMINDER, RECURRING_NOTIFICATION, BUDGET_NOTIFICATION, BACKUP_NOTIFICATION,
    MONTHLY_SUMMARY, DEBT_NOTIFICATION
}
