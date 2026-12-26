package com.guruprasad.mngexpense

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import com.guruprasad.mngexpense.data.analytics.EntryPoint
import com.guruprasad.mngexpense.data.analytics.SIGN_IN_SCREEN
import com.guruprasad.mngexpense.data.analytics.screenName
import java.time.YearMonth
import com.guruprasad.mngexpense.ui.screens.dashboard.DashboardMonthRequest
import com.guruprasad.mngexpense.util.AppLanguage
import androidx.compose.ui.res.stringResource
import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.guruprasad.mngexpense.data.service.ShakeService
import com.guruprasad.mngexpense.domain.Category
import com.guruprasad.mngexpense.ui.screens.account.AccountScreen
import com.guruprasad.mngexpense.ui.screens.account.AccountViewModel
import com.guruprasad.mngexpense.ui.screens.account.SignInPrompt
import com.guruprasad.mngexpense.ui.screens.backup.BackupScreen
import com.guruprasad.mngexpense.ui.screens.backup.RestorePrompt
import com.guruprasad.mngexpense.ui.screens.budget.BudgetScreen
import com.guruprasad.mngexpense.ui.screens.category.CategoriesScreen
import com.guruprasad.mngexpense.ui.screens.dashboard.DashboardScreen
import com.guruprasad.mngexpense.ui.screens.debt.DebtEditScreen
import com.guruprasad.mngexpense.ui.screens.debt.DebtListScreen
import com.guruprasad.mngexpense.ui.screens.expense.ExpenseEditScreen
import com.guruprasad.mngexpense.ui.screens.recurring.RecurringEditScreen
import com.guruprasad.mngexpense.ui.screens.recurring.RecurringListScreen
import com.guruprasad.mngexpense.ui.screens.setting.QuickAddScreen
import com.guruprasad.mngexpense.ui.screens.setting.SettingsScreen
import com.guruprasad.mngexpense.ui.screens.setting.ShakeSettingsScreen
import com.guruprasad.mngexpense.ui.screens.transactions.TransactionsScreen
import com.guruprasad.mngexpense.ui.navigation.TopLevelTab
import com.guruprasad.mngexpense.ui.navigation.LocalOpenDrawer
import com.guruprasad.mngexpense.ui.navigation.DrawerItem
import com.guruprasad.mngexpense.ui.navigation.AppDrawerContent
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guruprasad.mngexpense.ui.screens.onboarding.OnboardingScreen
import com.guruprasad.mngexpense.ui.screens.onboarding.OnboardingState
import com.guruprasad.mngexpense.ui.screens.onboarding.OnboardingViewModel
import com.guruprasad.mngexpense.ui.theme.MngExpenseTheme
import com.guruprasad.mngexpense.ui.tour.GuideScreen
import com.guruprasad.mngexpense.ui.tour.LocalTour
import com.guruprasad.mngexpense.ui.tour.TourOverlay
import com.guruprasad.mngexpense.ui.tour.TourViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.guruprasad.mngexpense.ui.update.AppUpdateHost
import com.guruprasad.mngexpense.ui.update.AppReviewHost
import com.guruprasad.mngexpense.ui.update.NotificationPermissionHost
import com.guruprasad.mngexpense.util.ShakePrefs
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    /** Screen that a tile, shortcut or notification asked to open (see [NavRequest]). */
    private var navRequest by mutableStateOf<NavRequest?>(null)
    private var navRequestCount = 0

    private val onboarding: OnboardingViewModel by viewModels { OnboardingViewModel.Factory }
    private val tour: TourViewModel by viewModels()
    private val account: AccountViewModel by viewModels { AccountViewModel.Factory }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase)) // Android 7–12: the language chosen in the app
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLanguage.ensureLatinDigits(this)
        showOverLockScreen()
        enableEdgeToEdge()
        ShakeService.createChannels(this)
        handleShakeIntent(intent)
        // Only on a fresh start — after rotation the back stack is already restored
        if (savedInstanceState == null) {
            logEntryPoint(intent)
            handleNavigationIntent(intent)
        }
        setContent {
            MngExpenseTheme {
                val onboardingState by onboarding.state.collectAsStateWithLifecycle()
                // New installs: the welcome screens, which also offer to restore a backup and
                // turn on notifications
                // Then, once, the sign-in screen, which can be skipped
                val stage = when (onboardingState) {
                    OnboardingState.CHECKING -> Stage.CHECKING
                    OnboardingState.SHOWING -> Stage.WELCOME
                    OnboardingState.DONE if account.showPrompt -> Stage.SIGN_IN
                    else -> Stage.APP
                }
                Crossfade(stage, label = "welcome") { shown ->
                    when (shown) {
                        Stage.WELCOME -> OnboardingScreen(onboarding, onAddExpense = {
                            navRequest = NavRequest(ExpenseRoute(), ++navRequestCount)
                        })
                        Stage.CHECKING -> Surface(Modifier.fillMaxSize()) {}
                        Stage.SIGN_IN -> {
                            LaunchedEffect(Unit) { Analytics.screen(SIGN_IN_SCREEN) }
                            SignInPrompt(account)
                        }
                        Stage.APP -> CompositionLocalProvider(LocalTour provides tour.controller) {
                            Box(Modifier.fillMaxSize()) {
                                // During a tour, a screen reader reads only the tip
                                Box(if (tour.controller.guide != null) Modifier.clearAndSetSemantics { } else Modifier) {
                                    AppNavigation(account, navRequest = navRequest)
                                }
                                TourOverlay(tour.controller)
                            }
                        }
                    }
                }
                // Welcome or sign-in still to come: none of the first-launch questions yet
                if (onboardingState != OnboardingState.DONE || stage != Stage.APP) return@MngExpenseTheme
                // First launch after a reinstall: "Restore your backup?"
                RestorePrompt()
                // Google Play in-app updates: offers a new version, "Restart" when it's downloaded
                AppUpdateHost()
                // Google Play rating card, shown to active users after an expense is saved
                AppReviewHost()
                // Daily reminder: asks for the notification permission once (Android 13+)
                NotificationPermissionHost()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) onboarding.resume()
        handleShakeIntent(intent)
        logEntryPoint(intent)
        handleNavigationIntent(intent)
    }

    /** Counts how often the tile, widget, shake, shortcut and notifications open the app. */
    private fun logEntryPoint(intent: Intent?) {
        // Reopened from the recent apps: Android repeats the old intent
        if (intent == null || intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val name = intent.getStringExtra(EXTRA_ENTRY_POINT)
        val entry = EntryPoint.entries.firstOrNull { it.name == name } ?: when {
            intent.getBooleanExtra(ShakeService.EXTRA_FROM_SHAKE, false) -> EntryPoint.SHAKE
            else -> when (intent.action) {
                ACTION_ADD_EXPENSE -> EntryPoint.SHORTCUT // the others that add an expense say who they are
                ACTION_OPEN_RECURRING -> EntryPoint.RECURRING_NOTIFICATION
                ACTION_OPEN_BUDGETS -> EntryPoint.BUDGET_NOTIFICATION
                ACTION_OPEN_BACKUP -> EntryPoint.BACKUP_NOTIFICATION
                ACTION_OPEN_DEBT -> EntryPoint.DEBT_NOTIFICATION
                ACTION_OPEN_MONTH -> EntryPoint.MONTHLY_SUMMARY
                else -> return
            }
        }
        Analytics.log(AppEvent.OPENED_FROM, Detail("source", entry))
    }

    private fun handleNavigationIntent(intent: Intent?) {
        val route = when (intent?.action) {
            ACTION_ADD_EXPENSE -> {
                // Tells the launcher this action is used, so it ranks the shortcut higher
                ShortcutManagerCompat.reportShortcutUsed(this, SHORTCUT_ADD_EXPENSE)
                ExpenseRoute()
            }
            ACTION_OPEN_RECURRING -> RecurringListRoute
            ACTION_OPEN_BUDGETS -> BudgetsRoute
            ACTION_OPEN_BACKUP -> BackupRoute
            ACTION_OPEN_DEBT -> {
                // Debt reminder notification: that debt
                val id = intent.getLongExtra(EXTRA_DEBT_ID, -1L)
                if (id > 0) DebtRoute(id) else DebtListRoute
            }
            ACTION_OPEN_MONTH -> {
                // Monthly summary notification: the dashboard on that month
                intent.getStringExtra(EXTRA_MONTH)?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
                    ?.let { DashboardMonthRequest.month.value = it }
                DashboardRoute
            }
            else -> return
        }
        onboarding.postpone() // a new user wanting to add an expense right now can
        account.postponePrompt()
        tour.controller.stop() // a tip would point at the screen being left
        navRequest = NavRequest(route, ++navRequestCount)
    }

    companion object {
        const val ACTION_ADD_EXPENSE = "com.guruprasad.mngexpense.action.ADD_EXPENSE"
        const val ACTION_OPEN_RECURRING = "com.guruprasad.mngexpense.action.OPEN_RECURRING"
        const val ACTION_OPEN_BUDGETS = "com.guruprasad.mngexpense.action.OPEN_BUDGETS"
        const val ACTION_OPEN_BACKUP = "com.guruprasad.mngexpense.action.OPEN_BACKUP"
        const val ACTION_OPEN_MONTH = "com.guruprasad.mngexpense.action.OPEN_MONTH"
        private const val EXTRA_MONTH = "month" // "2026-11"
        const val ACTION_OPEN_DEBT = "com.guruprasad.mngexpense.action.OPEN_DEBT"
        private const val EXTRA_DEBT_ID = "debt_id"
        private const val EXTRA_ENTRY_POINT = "entry_point"

        /** Must match android:shortcutId in res/xml/shortcuts.xml */
        const val SHORTCUT_ADD_EXPENSE = "add_expense"

        /** Opens the app straight on the "Add expense" screen. */
        fun addExpenseIntent(context: Context, from: EntryPoint): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_ADD_EXPENSE)
                .putExtra(EXTRA_ENTRY_POINT, from.name)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the app where it was, or on Home. */
        fun homeIntent(context: Context, from: EntryPoint): Intent =
            Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_ENTRY_POINT, from.name)

        /** Opens the app on the "Recurring expenses" list. */
        fun recurringListIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_RECURRING)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the app on the "Budgets" screen. */
        fun budgetsIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_BUDGETS)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the app on the dashboard, showing [month]. */
        fun monthIntent(context: Context, month: YearMonth): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_MONTH)
                .putExtra(EXTRA_MONTH, month.toString())
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the app on one lend & borrow entry. */
        fun debtIntent(context: Context, id: Long): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_DEBT)
                .putExtra(EXTRA_DEBT_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the app on the "Backup & restore" screen. */
        fun backupIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_BACKUP)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }

    // Make sure detection is running whenever the app is opened
    override fun onResume() {
        super.onResume()
        if (ShakePrefs.isEnabled(this)) ShakeService.start(this)
        // The app may have stayed open past midnight: add any recurring expenses now due
        val app = application as MngExpenseApp
        app.appScope.launch {
            try {
                app.recurringRepository.processDue()
            } catch (e: Exception) {
                Log.e("MainActivity", "Recurring catch-up failed", e)
            }
        }
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun handleShakeIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(ShakeService.EXTRA_FROM_SHAKE, false) != true) return

        // Remove the fallback "Shake detected" notification if it was shown
        getSystemService(NotificationManager::class.java).cancel(ShakeService.NOTIF_ID_LAUNCH)

        // Ask the user to unlock (PIN / fingerprint) right away.
        // Remove this block if you want the app to just show over the lock screen.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val km = getSystemService(KeyguardManager::class.java)
            if (km.isKeyguardLocked) km.requestDismissKeyguard(this, null)
        }
    }
}

/** What fills the window. */
private enum class Stage { CHECKING, WELCOME, SIGN_IN, APP }

/** Ask [AppNavigation] to open [route]; [id] makes a repeated request for the same screen distinct. */
data class NavRequest(val route: NavKey, val id: Int)

@Composable
fun AppNavigation(account: AccountViewModel, navRequest: NavRequest? = null) {
    // The back stack: a list of routes. The last one is shown on screen.
    // It always starts with the dashboard, so Back from any tab goes Home first.
    val backStack = rememberNavBackStack(DashboardRoute)
    val current = backStack.lastOrNull()
    val currentTab = TopLevelTab.of(current)
    LaunchedEffect(current) { current?.let { Analytics.screen(screenName(it)) } }

    /** Opens [tab] fresh: Home, or Home + that tab's screen. */
    fun selectTab(tab: TopLevelTab) {
        if (current == tab.root) return
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (backStack.firstOrNull() != DashboardRoute) {
            backStack.clear()
            backStack.add(DashboardRoute)
        }
        if (tab != TopLevelTab.HOME) backStack.add(tab.root)
    }

    fun open(route: NavKey) {
        val tab = TopLevelTab.entries.firstOrNull { it.root == route }
        if (tab != null) selectTab(tab) else if (current != route) backStack.add(route)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    // ---- Side menu (☰): every feature, not just the 5 in the bottom bar ----
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    /** A tab opens as usual; another screen opens on top of Home, so Back returns there. */
    fun openFromDrawer(item: DrawerItem) {
        scope.launch { drawerState.close() }
        if (current == item.route) return
        val tab = item.tab
        if (tab != null) {
            selectTab(tab)
        } else {
            backStack.clear()
            backStack.add(DashboardRoute)
            backStack.add(item.route)
        }
    }

    // Back closes the menu first (on Home, where the screens' own Back does nothing)
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    // Tile / shortcut / notification → open that screen
    LaunchedEffect(navRequest) {
        navRequest?.route?.let(::open)
    }

    // Bottom bar on phones; side rail on tablets, foldables and in landscape
    val suiteState = rememberNavigationSuiteScaffoldState()
    val showNavigation = TopLevelTab.showsNavigation(current)
    LaunchedEffect(showNavigation) {
        if (showNavigation) suiteState.show() else suiteState.hide()
    }

    // The library's default keeps a bottom bar on a phone in landscape, where it eats a third of
    // the short screen: use the side rail whenever the window is wide enough
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    ModalNavigationDrawer(
        drawerState = drawerState,
        // Swipe from the edge on the main screens only; forms keep the whole screen for typing
        gesturesEnabled = drawerState.isOpen || showNavigation,
        drawerContent = {
            AppDrawerContent(
                selected = DrawerItem.of(current),
                onSelect = ::openFromDrawer,
                onAddExpense = {
                    scope.launch { drawerState.close() }
                    backStack.add(ExpenseRoute())
                }
            )
        }
    ) {
    CompositionLocalProvider(LocalOpenDrawer provides { scope.launch { drawerState.open() } }) {
    NavigationSuiteScaffold(
        state = suiteState,
        layoutType = if (wide) NavigationSuiteType.NavigationRail else NavigationSuiteType.NavigationBar,
        navigationSuiteItems = {
            TopLevelTab.entries.forEach { tab ->
                val selected = tab == currentTab
                item(
                    selected = selected,
                    onClick = { selectTab(tab) },
                    icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                    label = { Text(stringResource(tab.label), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            // System Back button / gesture: closes the side menu first, if it's open
            onBack = { if (drawerState.isOpen) scope.launch { drawerState.close() } else goBack() },
            // Give each screen its own saved state and ViewModels (cleared when the screen is popped)
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<DashboardRoute> {
                    DashboardScreen(
                        onAddExpense = { backStack.add(ExpenseRoute()) },
                        onExpenseClick = { id -> backStack.add(ExpenseRoute(id)) },
                        onOpenRecurring = { selectTab(TopLevelTab.RECURRING) },
                        onOpenBudgets = { selectTab(TopLevelTab.BUDGETS) },
                        onOpenTransactions = { route ->
                            // From a chart: the route then has its category or days
                            if (route.category != null || route.startDay != null) Analytics.log(AppEvent.CHART_OPENED)
                            backStack.add(route)
                        },
                        onOpenDebts = { backStack.add(DebtListRoute) }
                    )
                }
                entry<ExpenseRoute> { route ->
                    ExpenseEditScreen(
                        expenseId = route.id,
                        onClose = { goBack() },
                        onOpenRecurring = { id -> backStack.add(RecurringRoute(id)) }
                    )
                }
                entry<RecurringListRoute> {
                    RecurringListScreen(
                        onAdd = { backStack.add(RecurringRoute()) },
                        onOpen = { id -> backStack.add(RecurringRoute(id)) }
                    )
                }
                entry<TransactionsRoute> { route ->
                    TransactionsScreen(
                        initialCategory = route.category?.let { name -> Category.entries.firstOrNull { it.key == name } },
                        initialStart = route.startDay?.let(LocalDate::ofEpochDay),
                        initialEnd = route.endDay?.let(LocalDate::ofEpochDay),
                        focusSearch = route.focusSearch,
                        // The plain tab has no arrow; a search or chart drill-down from Home does
                        onBack = if (route == TopLevelTab.TRANSACTIONS.root) null else ({ goBack() }),
                        onOpenExpense = { id -> backStack.add(ExpenseRoute(id)) }
                    )
                }
                entry<BudgetsRoute> {
                    BudgetScreen()
                }
                entry<RecurringRoute> { route ->
                    RecurringEditScreen(ruleId = route.id, onClose = { goBack() })
                }
                entry<SettingsRoute> {
                    SettingsScreen()
                }
                entry<QuickAddRoute> {
                    QuickAddScreen(onBack = { goBack() })
                }
                entry<ShakeRoute> {
                    ShakeSettingsScreen(onBack = { goBack() })
                }
                entry<DebtListRoute> {
                    DebtListScreen(
                        onBack = { goBack() },
                        onAdd = { backStack.add(DebtRoute()) },
                        onOpen = { id -> backStack.add(DebtRoute(id)) }
                    )
                }
                entry<DebtRoute> { route ->
                    DebtEditScreen(debtId = route.id, onClose = { goBack() })
                }
                entry<CategoriesRoute> {
                    CategoriesScreen(onBack = { goBack() })
                }
                entry<AccountRoute> {
                    AccountScreen(account, onBack = { goBack() })
                }
                entry<GuideRoute> {
                    val tour = LocalTour.current
                    GuideScreen(onBack = { goBack() }, onOpen = { guide ->
                        open(guide.route)
                        tour?.start(guide)
                    })
                }
                entry<BackupRoute> {
                    BackupScreen(onBack = { goBack() })
                }
            }
        )
    }
    }
    }
}
