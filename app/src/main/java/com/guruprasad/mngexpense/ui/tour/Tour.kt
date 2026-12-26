package com.guruprasad.mngexpense.ui.tour

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import com.guruprasad.mngexpense.BackupRoute
import com.guruprasad.mngexpense.BudgetsRoute
import com.guruprasad.mngexpense.DashboardRoute
import com.guruprasad.mngexpense.DebtListRoute
import com.guruprasad.mngexpense.QuickAddRoute
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.RecurringListRoute
import com.guruprasad.mngexpense.SettingsRoute
import com.guruprasad.mngexpense.ShakeRoute
import com.guruprasad.mngexpense.TransactionsRoute

/** A control a tip can point at. Screens mark it with [tourSpot]. */
enum class Spot {
    ADD_EXPENSE, PERIOD, CHART, SEARCH, MENU,
    QUICK_TILE, QUICK_WIDGET, SHAKE_SWITCH, PAY_CARD,
    BUDGET_OVERALL, BUDGET_CATEGORY, RECURRING_ADD, DEBT_ADD,
    TRANSACTIONS_SEARCH, TRANSACTIONS_FILTERS, BACKUP_NOW, BACKUP_SCHEDULE
}

data class TourStep(val spot: Spot, @StringRes val title: Int, @StringRes val text: Int)

/** A how-to in Menu → App guide: it opens [route] and points at [steps] there, one by one. */
enum class Guide(
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
    val icon: ImageVector,
    val route: NavKey,
    val steps: List<TourStep>
) {
    HOME(
        R.string.guide_home, R.string.guide_home_desc, Icons.Filled.Home, DashboardRoute, listOf(
            TourStep(Spot.ADD_EXPENSE, R.string.tip_add_title, R.string.tip_add_text),
            TourStep(Spot.PERIOD, R.string.tip_period_title, R.string.tip_period_text),
            TourStep(Spot.CHART, R.string.tip_chart_title, R.string.tip_chart_text),
            TourStep(Spot.SEARCH, R.string.tip_search_title, R.string.tip_search_text),
            TourStep(Spot.MENU, R.string.tip_menu_title, R.string.tip_menu_text)
        )
    ),
    QUICK_ADD(
        R.string.guide_quick, R.string.guide_quick_desc, Icons.Filled.Widgets, QuickAddRoute, listOf(
            TourStep(Spot.QUICK_TILE, R.string.tip_tile_title, R.string.tip_tile_text),
            TourStep(Spot.QUICK_WIDGET, R.string.tip_widget_title, R.string.tip_widget_text)
        )
    ),
    SHAKE(
        R.string.guide_shake, R.string.guide_shake_desc, Icons.Filled.Vibration, ShakeRoute,
        listOf(TourStep(Spot.SHAKE_SWITCH, R.string.tip_shake_title, R.string.tip_shake_text))
    ),
    PAY(
        R.string.guide_pay, R.string.guide_pay_desc, Icons.Filled.QrCodeScanner, SettingsRoute,
        listOf(TourStep(Spot.PAY_CARD, R.string.tip_pay_title, R.string.tip_pay_text))
    ),
    BUDGET(
        R.string.guide_budget, R.string.guide_budget_desc, Icons.Filled.Savings, BudgetsRoute, listOf(
            TourStep(Spot.BUDGET_OVERALL, R.string.tip_budget_title, R.string.tip_budget_text),
            TourStep(Spot.BUDGET_CATEGORY, R.string.tip_budget_cat_title, R.string.tip_budget_cat_text)
        )
    ),
    RECURRING(
        R.string.guide_recurring, R.string.guide_recurring_desc, Icons.Filled.EventRepeat, RecurringListRoute,
        listOf(TourStep(Spot.RECURRING_ADD, R.string.tip_recurring_title, R.string.tip_recurring_text))
    ),
    DEBTS(
        R.string.guide_debts, R.string.guide_debts_desc, Icons.Filled.Handshake, DebtListRoute,
        listOf(TourStep(Spot.DEBT_ADD, R.string.tip_debt_title, R.string.tip_debt_text))
    ),
    SEARCH(
        R.string.guide_search, R.string.guide_search_desc, Icons.Filled.Search, TransactionsRoute(), listOf(
            TourStep(Spot.TRANSACTIONS_SEARCH, R.string.tip_find_title, R.string.tip_find_text),
            TourStep(Spot.TRANSACTIONS_FILTERS, R.string.tip_filters_title, R.string.tip_filters_text)
        )
    ),
    BACKUP(
        R.string.guide_backup, R.string.guide_backup_desc, Icons.Filled.Backup, BackupRoute, listOf(
            TourStep(Spot.BACKUP_NOW, R.string.tip_backup_title, R.string.tip_backup_text),
            TourStep(Spot.BACKUP_SCHEDULE, R.string.tip_schedule_title, R.string.tip_schedule_text)
        )
    )
}

/** Where a marked control is on screen. [owner] tells two copies apart while screens change. */
class SpotTarget(val owner: Any, val rect: Rect)

/** The guide being shown, if any, and where each marked control is. */
class TourController {
    var guide by mutableStateOf<Guide?>(null)
        private set
    var step by mutableIntStateOf(0)
        private set
    val targets = mutableStateMapOf<Spot, SpotTarget>()

    val current: TourStep? get() = guide?.steps?.getOrNull(step)
    val isLast: Boolean get() = guide?.let { step == it.steps.lastIndex } ?: false

    fun start(guide: Guide) {
        this.guide = guide
        step = 0
        Analytics.log(AppEvent.GUIDE_STARTED, Detail("guide", guide))
    }

    fun next() {
        val g = guide ?: return
        if (step < g.steps.lastIndex) {
            step++
        } else {
            Analytics.log(AppEvent.GUIDE_FINISHED, Detail("guide", g))
            stop()
        }
    }

    fun stop() {
        guide = null
        step = 0
    }
}

/** Keeps the tour through a rotation. */
class TourViewModel : ViewModel() {
    val controller = TourController()
}

val LocalTour = staticCompositionLocalOf<TourController?> { null }

/** The "Take a quick tour" card on Home: until the user starts the tour or says no. */
object TourPrefs {
    private const val FILE = "tour_prefs"
    private const val KEY_CARD_HANDLED = "card_handled"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun showCard(ctx: Context): Boolean = !prefs(ctx).getBoolean(KEY_CARD_HANDLED, false)
    fun cardHandled(ctx: Context) = prefs(ctx).edit { putBoolean(KEY_CARD_HANDLED, true) }
}
