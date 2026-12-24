package com.guruprasad.mngexpense.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.guruprasad.mngexpense.AccountRoute
import com.guruprasad.mngexpense.BackupRoute
import com.guruprasad.mngexpense.BudgetsRoute
import com.guruprasad.mngexpense.CategoriesRoute
import com.guruprasad.mngexpense.DashboardRoute
import com.guruprasad.mngexpense.DebtListRoute
import com.guruprasad.mngexpense.DebtRoute
import com.guruprasad.mngexpense.GuideRoute
import com.guruprasad.mngexpense.ui.tour.Spot
import com.guruprasad.mngexpense.ui.tour.tourSpot
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.QuickAddRoute
import com.guruprasad.mngexpense.RecurringListRoute
import com.guruprasad.mngexpense.ShakeRoute
import com.guruprasad.mngexpense.RecurringRoute
import com.guruprasad.mngexpense.SettingsRoute
import com.guruprasad.mngexpense.TransactionsRoute

/**
 * Everything the app can do, in the side menu (☰). The bottom bar has room for 5 tabs only;
 * the menu also reaches Lend & borrow, Categories and Backup without going through Settings.
 */
enum class DrawerItem(
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    /** The tab it opens, or null for a screen of its own. */
    val tab: TopLevelTab?,
    val route: NavKey,
    /** 0: money features, 1: tools, 2: settings — a divider between groups. */
    val group: Int = 0
) {
    HOME(R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home, TopLevelTab.HOME, DashboardRoute),
    TRANSACTIONS(
        R.string.tab_transactions, Icons.AutoMirrored.Outlined.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong,
        TopLevelTab.TRANSACTIONS, TransactionsRoute()
    ),
    BUDGETS(R.string.tab_budgets, Icons.Outlined.Savings, Icons.Filled.Savings, TopLevelTab.BUDGETS, BudgetsRoute),
    RECURRING(R.string.tab_recurring, Icons.Outlined.EventRepeat, Icons.Filled.EventRepeat, TopLevelTab.RECURRING, RecurringListRoute),
    DEBTS(R.string.debts_title, Icons.Outlined.Handshake, Icons.Filled.Handshake, null, DebtListRoute),
    CATEGORIES(R.string.categories_title, Icons.Outlined.Category, Icons.Filled.Category, null, CategoriesRoute, group = 1),
    BACKUP(R.string.backup_title, Icons.Outlined.Backup, Icons.Filled.Backup, null, BackupRoute, group = 1),
    QUICK_ADD(R.string.settings_quick_add, Icons.Outlined.Widgets, Icons.Filled.Widgets, null, QuickAddRoute, group = 1),
    SHAKE(R.string.settings_shake, Icons.Outlined.Vibration, Icons.Filled.Vibration, null, ShakeRoute, group = 1),
    SETTINGS(R.string.tab_settings, Icons.Outlined.Settings, Icons.Filled.Settings, TopLevelTab.SETTINGS, SettingsRoute, group = 2),
    GUIDE(R.string.guide_title, Icons.AutoMirrored.Outlined.HelpOutline, Icons.AutoMirrored.Filled.Help, null, GuideRoute, group = 2),
    ACCOUNT(R.string.account_title, Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle, null, AccountRoute, group = 2);

    companion object {
        /** The item to highlight while [route] is on screen (forms count as their list). */
        fun of(route: NavKey?): DrawerItem? = when (route) {
            DashboardRoute -> HOME
            is TransactionsRoute -> TRANSACTIONS
            BudgetsRoute -> BUDGETS
            RecurringListRoute, is RecurringRoute -> RECURRING
            DebtListRoute, is DebtRoute -> DEBTS
            CategoriesRoute -> CATEGORIES
            BackupRoute -> BACKUP
            QuickAddRoute -> QUICK_ADD
            ShakeRoute -> SHAKE
            SettingsRoute -> SETTINGS
            GuideRoute -> GUIDE
            AccountRoute -> ACCOUNT
            else -> null
        }
    }
}

/** Opens the side menu; null where there is none (e.g. previews). */
val LocalOpenDrawer = staticCompositionLocalOf<(() -> Unit)?> { null }

/** The ☰ button for the top bar of a main screen. Shows nothing when there is no menu. */
@Composable
fun MenuButton() {
    val open = LocalOpenDrawer.current ?: return
    IconButton(onClick = open, modifier = Modifier.tourSpot(Spot.MENU)) {
        Icon(Icons.Filled.Menu, contentDescription = stringResource(R.string.cd_open_menu))
    }
}

@Composable
fun AppDrawerContent(
    selected: DrawerItem?,
    onSelect: (DrawerItem) -> Unit,
    onAddExpense: () -> Unit
) {
    ModalDrawerSheet {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            // ---- Header ----
            Row(Modifier.padding(start = 28.dp, top = 24.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("₹", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.drawer_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_expense)) },
                modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
            )

            // ---- Features ----
            DrawerItem.entries.groupBy { it.group }.values.forEachIndexed { i, items ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                items.forEach { item -> Item(item, item == selected, onSelect) }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Item(item: DrawerItem, selected: Boolean, onSelect: (DrawerItem) -> Unit) {
    NavigationDrawerItem(
        label = { Text(stringResource(item.label)) },
        icon = { Icon(if (selected) item.selectedIcon else item.icon, contentDescription = null) },
        selected = selected,
        onClick = { onSelect(item) },
        modifier = Modifier.fillMaxWidth().padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}
