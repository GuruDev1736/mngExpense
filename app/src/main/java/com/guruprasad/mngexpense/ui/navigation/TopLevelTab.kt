package com.guruprasad.mngexpense.ui.navigation

import com.guruprasad.mngexpense.R
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.guruprasad.mngexpense.BackupRoute
import com.guruprasad.mngexpense.BudgetsRoute
import com.guruprasad.mngexpense.CategoriesRoute
import com.guruprasad.mngexpense.DashboardRoute
import com.guruprasad.mngexpense.DebtListRoute
import com.guruprasad.mngexpense.DebtRoute
import com.guruprasad.mngexpense.ExpenseRoute
import com.guruprasad.mngexpense.QuickAddRoute
import com.guruprasad.mngexpense.ShakeRoute
import com.guruprasad.mngexpense.RecurringListRoute
import com.guruprasad.mngexpense.RecurringRoute
import com.guruprasad.mngexpense.SettingsRoute
import com.guruprasad.mngexpense.TransactionsRoute

/**
 * The main features, always one tap away: a bottom bar on phones, a side rail on tablets,
 * foldables and in landscape. Everything else lives under [SETTINGS].
 */
enum class TopLevelTab(
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    /** The screen the tab opens. */
    val root: NavKey
) {
    HOME(R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home, DashboardRoute),
    TRANSACTIONS(R.string.tab_transactions, Icons.AutoMirrored.Outlined.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong, TransactionsRoute()),
    BUDGETS(R.string.tab_budgets, Icons.Outlined.Savings, Icons.Filled.Savings, BudgetsRoute),
    RECURRING(R.string.tab_recurring, Icons.Outlined.EventRepeat, Icons.Filled.EventRepeat, RecurringListRoute),
    SETTINGS(R.string.tab_settings, Icons.Outlined.Settings, Icons.Filled.Settings, SettingsRoute);

    companion object {
        /** The tab a screen belongs to (highlighted while it shows), or null for a full-screen form. */
        fun of(route: NavKey?): TopLevelTab? = when (route) {
            DashboardRoute -> HOME
            is TransactionsRoute -> TRANSACTIONS
            BudgetsRoute -> BUDGETS
            RecurringListRoute -> RECURRING
            SettingsRoute -> SETTINGS
            // Opened from Home or Settings: full screen with a back arrow
            is ExpenseRoute, is RecurringRoute, DebtListRoute, is DebtRoute,
            BackupRoute, CategoriesRoute, QuickAddRoute, ShakeRoute -> null
            else -> null
        }

        /** Add / edit forms take the whole screen: no bar, more room for the keyboard. */
        fun showsNavigation(route: NavKey?): Boolean = of(route) != null
    }
}
