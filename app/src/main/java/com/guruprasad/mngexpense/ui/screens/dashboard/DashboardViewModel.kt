package com.guruprasad.mngexpense.ui.screens.dashboard

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guruprasad.mngexpense.MngExpenseApp
import android.net.Uri
import com.guruprasad.mngexpense.data.export.ExportFormat
import com.guruprasad.mngexpense.data.export.ReportExporter
import com.guruprasad.mngexpense.data.repository.BudgetRepository
import com.guruprasad.mngexpense.data.repository.DebtRepository
import com.guruprasad.mngexpense.domain.DebtTotals
import com.guruprasad.mngexpense.data.repository.ExpenseRepository
import com.guruprasad.mngexpense.data.repository.RecurringRepository
import com.guruprasad.mngexpense.domain.RecurringExpense
import com.guruprasad.mngexpense.domain.Bucket
import com.guruprasad.mngexpense.domain.BudgetLevel
import com.guruprasad.mngexpense.domain.BudgetStatus
import com.guruprasad.mngexpense.domain.Category
import com.guruprasad.mngexpense.domain.Expense
import com.guruprasad.mngexpense.domain.Frequency
import com.guruprasad.mngexpense.domain.Period
import com.guruprasad.mngexpense.domain.TimeFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** One-off messages for the screen (shown as a snackbar). */
sealed interface DashboardEvent {
    data class ExportDone(val uri: Uri, val format: ExportFormat) : DashboardEvent
    data class ExportFailed(val message: String) : DashboardEvent
}

/** Budget card on the dashboard (Month view only). */
data class DashboardBudget(
    val overall: BudgetStatus?,
    /** Category budgets at 80 % or more, worst first. */
    val attention: List<BudgetStatus>,
    val hasBudgets: Boolean,
    val isCurrentMonth: Boolean
)

data class CategoryTotal(val category: Category, val amount: Double)

data class DashboardUiState(
    val period: Period = Period.of(TimeFilter.MONTH, LocalDate.now()),
    val total: Double = 0.0,
    val count: Int = 0,
    val averagePerDay: Double = 0.0,
    /** % change vs the previous period, or null when there is nothing to compare with. */
    val changePercent: Double? = null,
    val categories: List<CategoryTotal> = emptyList(),
    val bars: List<Bucket> = emptyList(),
    val recent: List<Expense> = emptyList(),
    val canGoNext: Boolean = false,
    val loading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * A month the dashboard should show, set when the monthly summary notification is tapped. The
 * dashboard shows it once and clears it.
 */
object DashboardMonthRequest {
    val month = MutableStateFlow<YearMonth?>(null)
}

class DashboardViewModel(
    private val repository: ExpenseRepository,
    private val exporter: ReportExporter? = null,
    recurring: RecurringRepository? = null,
    budgets: BudgetRepository? = null,
    debts: DebtRepository? = null,
    private val today: () -> LocalDate = LocalDate::now
) : ViewModel() {

    private val period = MutableStateFlow(Period.of(TimeFilter.MONTH, today()))

    val state: StateFlow<DashboardUiState> = period
        .flatMapLatest { p ->
            val prev = p.previous()
            combine(
                repository.observeBetween(p.start, p.endExclusive),
                repository.observeBetween(prev.start, prev.endExclusive)
            ) { current, previous -> buildState(p, current, previous) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    /** Active (non-daily) recurring expenses due within the next week, soonest first. */
    val upcoming: StateFlow<List<RecurringExpense>> = (recurring?.observeAll() ?: flowOf(emptyList()))
        .map { rules ->
            val limit = today().plusDays(UPCOMING_DAYS)
            // Daily rules (milk, travel) would fill this card every day — leave them out
            rules.filter { it.isActive && it.frequency != Frequency.DAILY && !it.nextDate!!.isAfter(limit) }
                .sortedBy { it.nextDate }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Lend & borrow: open amounts, for the Home card (hidden when nothing is open). */
    val debtTotals: StateFlow<DebtTotals> = (debts?.observeAll() ?: flowOf(emptyList()))
        .map { DebtTotals.of(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtTotals())

    /** Budget progress for the month on screen; null outside the Month view. */
    val budget: StateFlow<DashboardBudget?> = period
        .flatMapLatest { p ->
            if (budgets == null || p.filter != TimeFilter.MONTH) return@flatMapLatest flowOf(null)
            val month = YearMonth.from(p.start)
            budgets.observeStatuses(month).map { statuses ->
                DashboardBudget(
                    overall = statuses.firstOrNull { it.budget.category == null },
                    attention = statuses
                        .filter { it.budget.category != null && it.level != BudgetLevel.ON_TRACK }
                        .sortedByDescending { it.fraction },
                    hasBudgets = statuses.isNotEmpty(),
                    isCurrentMonth = month == YearMonth.from(today())
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events: Flow<DashboardEvent> = _events.receiveAsFlow()

    fun exportFileName(format: ExportFormat): String =
        exporter?.fileName(period.value, format) ?: "Expenses.${format.extension}"

    /** Writes the report for the period currently on screen to [uri]. */
    fun export(format: ExportFormat, uri: Uri) {
        val exporter = exporter ?: return
        val p = period.value
        viewModelScope.launch {
            val event = try {
                exporter.export(p, format, uri)
                Analytics.log(AppEvent.REPORT_EXPORTED, Detail("format", format), Detail("period", p.filter))
                DashboardEvent.ExportDone(uri, format)
            } catch (e: Exception) {
                DashboardEvent.ExportFailed(e.message ?: AppText.get(R.string.export_failed_unknown))
            }
            _events.send(event)
        }
    }

    fun setFilter(filter: TimeFilter) {
        period.update { Period.of(filter, today()) }
        Analytics.log(AppEvent.PERIOD_CHANGED, Detail("period", filter))
    }

    fun previousPeriod() = period.update { it.previous() }

    /** Month view on [month] (from the monthly summary notification). */
    fun showMonth(month: YearMonth) {
        period.value = Period.of(TimeFilter.MONTH, month.atDay(1))
    }
    fun nextPeriod() = period.update { if (it.endExclusive.isAfter(today())) it else it.next() }

    private fun buildState(p: Period, current: List<Expense>, previous: List<Expense>): DashboardUiState {
        val total = current.sumOf { it.amount }
        val prevTotal = previous.sumOf { it.amount }
        val days = p.elapsedDays(today()).coerceAtLeast(1)
        return DashboardUiState(
            period = p,
            total = total,
            count = current.size,
            averagePerDay = total / days,
            changePercent = if (prevTotal > 0) (total - prevTotal) / prevTotal * 100 else null,
            categories = current.groupBy { it.category }
                .map { (c, list) -> CategoryTotal(c, list.sumOf { it.amount }) }
                .sortedByDescending { it.amount },
            bars = p.buckets(current),
            recent = current.take(5),
            canGoNext = !p.endExclusive.isAfter(today()),
            loading = false
        )
    }

    companion object {
        const val UPCOMING_DAYS = 7L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MngExpenseApp
                DashboardViewModel(app.expenseRepository, app.reportExporter, app.recurringRepository, app.budgetRepository, app.debtRepository)
            }
        }
    }
}
