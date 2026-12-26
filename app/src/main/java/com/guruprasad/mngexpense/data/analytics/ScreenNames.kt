package com.guruprasad.mngexpense.data.analytics

import androidx.navigation3.runtime.NavKey
import com.guruprasad.mngexpense.AccountRoute
import com.guruprasad.mngexpense.BackupRoute
import com.guruprasad.mngexpense.BudgetsRoute
import com.guruprasad.mngexpense.CategoriesRoute
import com.guruprasad.mngexpense.DashboardRoute
import com.guruprasad.mngexpense.DebtListRoute
import com.guruprasad.mngexpense.DebtRoute
import com.guruprasad.mngexpense.ExpenseRoute
import com.guruprasad.mngexpense.GuideRoute
import com.guruprasad.mngexpense.QuickAddRoute
import com.guruprasad.mngexpense.RecurringListRoute
import com.guruprasad.mngexpense.RecurringRoute
import com.guruprasad.mngexpense.SettingsRoute
import com.guruprasad.mngexpense.ShakeRoute
import com.guruprasad.mngexpense.TransactionsRoute

/** A screen's name in the reports: always English, and never which expense or person it shows. */
fun screenName(route: NavKey): String = when (route) {
    DashboardRoute -> "Home"
    is TransactionsRoute -> "Transactions"
    BudgetsRoute -> "Budgets"
    RecurringListRoute -> "Recurring"
    is RecurringRoute -> if (route.id == null) "Add recurring" else "Edit recurring"
    is ExpenseRoute -> if (route.id == null) "Add expense" else "Edit expense"
    DebtListRoute -> "Lend and borrow"
    is DebtRoute -> if (route.id == null) "Add debt" else "Edit debt"
    CategoriesRoute -> "Categories"
    BackupRoute -> "Backup"
    QuickAddRoute -> "Quick add"
    ShakeRoute -> "Shake to open"
    SettingsRoute -> "Settings"
    GuideRoute -> "App guide"
    AccountRoute -> "Account"
    else -> OTHER_SCREEN
}

const val OTHER_SCREEN = "Other"
const val SIGN_IN_SCREEN = "Sign in"

/** The welcome screens one by one, to see where new users stop. [page] starts at 0. */
fun welcomeScreenName(page: Int) = "Welcome ${page + 1}"
