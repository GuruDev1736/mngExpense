package com.guruprasad.mngexpense

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.util.AppLanguage
import android.content.res.Configuration
import android.app.Application
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.guruprasad.mngexpense.data.update.AppUpdates
import com.guruprasad.mngexpense.data.review.AppReview
import com.guruprasad.mngexpense.data.account.AccountRepository
import com.guruprasad.mngexpense.data.backup.BackupRepository
import com.guruprasad.mngexpense.data.backup.BackupWorker
import com.guruprasad.mngexpense.data.reminder.DailyReminder
import com.guruprasad.mngexpense.data.budget.BudgetNotifier
import com.guruprasad.mngexpense.data.export.ReportExporter
import com.guruprasad.mngexpense.data.local.AppDatabase
import com.guruprasad.mngexpense.data.recurring.RecurringWorker
import com.guruprasad.mngexpense.data.repository.BudgetRepository
import com.guruprasad.mngexpense.data.repository.CategoryRepository
import com.guruprasad.mngexpense.data.repository.DebtRepository
import com.guruprasad.mngexpense.data.repository.ExpenseRepository
import com.guruprasad.mngexpense.data.repository.RecurringRepository
import com.guruprasad.mngexpense.data.widget.TodayWidget
import com.guruprasad.mngexpense.util.AppCurrency
import com.guruprasad.mngexpense.util.BudgetPrefs
import com.guruprasad.mngexpense.util.CurrencyPrefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking

/** Holds app-wide singletons (simple manual dependency injection). */
class MngExpenseApp : Application() {
    /** For work that should finish even if the screen that started it closes. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { AppDatabase.build(this) }

    val budgetRepository: BudgetRepository by lazy { BudgetRepository(database) }

    /** After any change to expenses: refresh widgets and check budgets. */
    private val onExpensesChanged: suspend () -> Unit = {
        // Each step on its own: one failing must not stop the other (or the save)
        try {
            TodayWidget().updateAll(this)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Widget refresh failed", e)
        }
        try {
            checkBudgets()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Budget check failed", e)
        }
    }

    val expenseRepository: ExpenseRepository by lazy {
        ExpenseRepository(database.expenseDao(), onDataChanged = onExpensesChanged)
    }
    val recurringRepository: RecurringRepository by lazy {
        RecurringRepository(database, onDataChanged = onExpensesChanged)
    }
    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database, onDataChanged = onExpensesChanged)
    }

    /** Lend & borrow. Not expenses: no widget refresh or budget check needed. */
    val debtRepository: DebtRepository by lazy { DebtRepository(database) }

    /** Optional sign-in. Expenses are not part of it. */
    val accountRepository: AccountRepository by lazy { AccountRepository(this, appScope) }

    val reportExporter: ReportExporter by lazy { ReportExporter(this, expenseRepository) }

    /** Google Play in-app updates. */
    val appUpdates: AppUpdates by lazy { AppUpdates(this) }

    /** Google Play in-app review: asks active users for a rating at a good moment. */
    val appReview: AppReview by lazy {
        AppReview(this, database.expenseDao(), isFromPlay = { appUpdates.isFromPlay })
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepository(this, database, categoryRepository, onRestored = {
            onExpensesChanged()
            // Rules from the backup may have payments due since it was made
            try {
                recurringRepository.processDue()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w(TAG, "Recurring catch-up after restore failed", e)
            }
        })
    }

    override fun onCreate() {
        super.onCreate()
        AppLanguage.applyToApp(this) // first: the app's language (Android 7–12; 13+ does it itself)
        AppText.init(this) // much of the app reads text through it
        Analytics.init(this)
        AppCurrency.code = CurrencyPrefs.homeCurrency(this)
        // Categories are needed by nearly everything (screens, widget, notifications): load them
        // before anything else runs. A small table; this also opens the database early.
        try {
            runBlocking(Dispatchers.IO) { categoryRepository.reload() }
        } catch (e: Exception) {
            Log.e(TAG, "Loading categories failed; using the built-in ones", e)
        }
        // Due recurring expenses are added by the daily worker (with a notification) and,
        // silently, whenever the app comes to the foreground (MainActivity.onResume).
        // Not here: this also runs when the worker itself wakes the app, and would add them
        // before the worker could tell the user.
        RecurringWorker.schedule(this)
        BackupWorker.apply(this)
        DailyReminder.schedule(this) // daily reminder, monthly summary and debts due
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppLanguage.applyToApp(this) // a rotation etc. resets the app's resources to the phone's language
    }

    /** Shows "80% used" / "exceeded" notifications for budgets that just crossed a threshold. */
    private suspend fun checkBudgets() {
        if (!BudgetPrefs.alertsEnabled(this)) return
        BudgetNotifier.notify(this, budgetRepository.checkAlerts())
    }

    private companion object {
        const val TAG = "MngExpenseApp"
    }
}
