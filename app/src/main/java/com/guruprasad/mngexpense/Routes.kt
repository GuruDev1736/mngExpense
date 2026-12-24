package com.guruprasad.mngexpense

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object DashboardRoute : NavKey

/** Add a new expense when [id] is null, otherwise edit the expense with that id. */
@Serializable data class ExpenseRoute(val id: Long? = null) : NavKey

@Serializable data object SettingsRoute : NavKey

/** List of recurring expenses (rent, subscriptions, ...). */
@Serializable data object RecurringListRoute : NavKey

/** Add a recurring expense when [id] is null, otherwise edit it. */
@Serializable data class RecurringRoute(val id: Long? = null) : NavKey

/** Manage categories: add, edit, reorder, delete. */
@Serializable data object CategoriesRoute : NavKey

/** Quick add: the Quick Settings tile and the home-screen widget. */
@Serializable data object QuickAddRoute : NavKey

/** Shake to open: switch, sensitivity and permissions. */
@Serializable data object ShakeRoute : NavKey

/** Backup & restore: back up now, scheduled backups, restore. */
@Serializable data object BackupRoute : NavKey

/** Lend & borrow: money lent to or borrowed from people. */
@Serializable data object DebtListRoute : NavKey

/** Add a debt when [id] is null, otherwise view and edit it (payments, settle, remind). */
@Serializable data class DebtRoute(val id: Long? = null) : NavKey

/** Monthly budgets: overall + per category. */
@Serializable data object BudgetsRoute : NavKey

/** Menu → Account: sign in, or the account when signed in. */
@Serializable data object AccountRoute : NavKey

/** Menu → App guide: how-tos shown on the real screens. */
@Serializable data object GuideRoute : NavKey

/**
 * All transactions with search and filters. Optional starting filters (from a dashboard chart):
 * [category] as its enum name, and a date range as epoch days (both inclusive).
 * [focusSearch] opens the keyboard on the search field.
 */
@Serializable data class TransactionsRoute(
    val category: String? = null,
    val startDay: Long? = null,
    val endDay: Long? = null,
    val focusSearch: Boolean = false
) : NavKey
