package com.guruprasad.mngexpense.ui.screens.dashboard

import kotlin.math.roundToInt
import com.guruprasad.mngexpense.ui.navigation.MenuButton
import com.guruprasad.mngexpense.ui.tour.Spot
import com.guruprasad.mngexpense.ui.tour.tourSpot
import com.guruprasad.mngexpense.ui.tour.Guide
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.guruprasad.mngexpense.ui.tour.LocalTour
import com.guruprasad.mngexpense.ui.tour.TourPrefs
import androidx.compose.material.icons.filled.Lightbulb
import com.guruprasad.mngexpense.R
import androidx.compose.ui.res.stringResource
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.pluralStringResource
import com.guruprasad.mngexpense.domain.DebtTotals
import com.guruprasad.mngexpense.ui.screens.debt.DebtTotalsRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.TransactionsRoute
import com.guruprasad.mngexpense.data.export.ExportFormat
import com.guruprasad.mngexpense.domain.Bucket
import com.guruprasad.mngexpense.domain.Category
import com.guruprasad.mngexpense.domain.Expense
import com.guruprasad.mngexpense.domain.Period
import com.guruprasad.mngexpense.domain.RecurringExpense
import com.guruprasad.mngexpense.domain.TimeFilter
import com.guruprasad.mngexpense.ui.common.BudgetProgressBar
import com.guruprasad.mngexpense.ui.common.ExpenseListItem
import com.guruprasad.mngexpense.ui.common.budgetColor
import com.guruprasad.mngexpense.ui.common.budgetLeftText
import com.guruprasad.mngexpense.ui.common.budgetPaceText
import com.guruprasad.mngexpense.ui.common.color
import com.guruprasad.mngexpense.ui.common.relativeDay
import com.guruprasad.mngexpense.util.compactMoney
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.min

// ============================================================================
// Stateful entry point (wired to the ViewModel)
// ============================================================================

@Composable
fun DashboardScreen(
    onAddExpense: () -> Unit = {},
    onExpenseClick: (Long) -> Unit = {},
    onOpenRecurring: () -> Unit = {},
    onOpenBudgets: () -> Unit = {},
    onOpenTransactions: (TransactionsRoute) -> Unit = {},
    onOpenDebts: () -> Unit = {},
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val upcoming by viewModel.upcoming.collectAsStateWithLifecycle()
    val budget by viewModel.budget.collectAsStateWithLifecycle()
    val debtTotals by viewModel.debtTotals.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current // text that follows a change of language
    val snackbar = remember { SnackbarHostState() }
    val tour = LocalTour.current
    var showTourCard by remember { mutableStateOf(TourPrefs.showCard(context)) }

    // Opened from the monthly summary notification: show that month, once
    val requestedMonth by DashboardMonthRequest.month.collectAsStateWithLifecycle()
    LaunchedEffect(requestedMonth) {
        requestedMonth?.let {
            viewModel.showMonth(it)
            DashboardMonthRequest.month.value = null
        }
    }

    // System "Save as" pickers — one per file type
    val saveExcel = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ExportFormat.EXCEL.mimeType)
    ) { uri -> uri?.let { viewModel.export(ExportFormat.EXCEL, it) } }
    val savePdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType)
    ) { uri -> uri?.let { viewModel.export(ExportFormat.PDF, it) } }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DashboardEvent.ExportDone -> {
                    // With an action, Material 3 defaults to Indefinite — that would cover the export buttons
                    val result = snackbar.showSnackbar(
                        resources.getString(R.string.report_saved), actionLabel = resources.getString(R.string.action_open), withDismissAction = true,
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        val view = Intent(Intent.ACTION_VIEW)
                            .setDataAndType(event.uri, event.format.mimeType)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        try {
                            context.startActivity(view)
                        } catch (_: ActivityNotFoundException) {
                            snackbar.showSnackbar(resources.getString(R.string.no_app_to_open))
                        }
                    }
                }
                is DashboardEvent.ExportFailed -> snackbar.showSnackbar(resources.getString(R.string.export_failed, event.message))
            }
        }
    }

    DashboardContent(
        state = state,
        snackbarHostState = snackbar,
        onFilterChange = viewModel::setFilter,
        onPreviousPeriod = viewModel::previousPeriod,
        onNextPeriod = viewModel::nextPeriod,
        onAddExpense = onAddExpense,
        onExpenseClick = onExpenseClick,
        upcoming = upcoming,
        onOpenRecurring = onOpenRecurring,
        budget = budget,
        onOpenBudgets = onOpenBudgets,
        onOpenTransactions = onOpenTransactions,
        debtTotals = debtTotals,
        onOpenDebts = onOpenDebts,
        showTourCard = showTourCard && tour != null,
        onStartTour = {
            TourPrefs.cardHandled(context)
            showTourCard = false
            tour?.start(Guide.HOME)
        },
        onDismissTour = {
            TourPrefs.cardHandled(context)
            showTourCard = false
        },
        onExport = { format ->
            val name = viewModel.exportFileName(format)
            when (format) {
                ExportFormat.EXCEL -> saveExcel.launch(name)
                ExportFormat.PDF -> savePdf.launch(name)
            }
        }
    )
}

// ============================================================================
// Stateless screen
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onFilterChange: (TimeFilter) -> Unit = {},
    onPreviousPeriod: () -> Unit = {},
    onNextPeriod: () -> Unit = {},
    onAddExpense: () -> Unit = {},
    onExpenseClick: (Long) -> Unit = {},
    upcoming: List<RecurringExpense> = emptyList(),
    onOpenRecurring: () -> Unit = {},
    budget: DashboardBudget? = null,
    onOpenBudgets: () -> Unit = {},
    onOpenTransactions: (TransactionsRoute) -> Unit = {},
    debtTotals: DebtTotals = DebtTotals(),
    onOpenDebts: () -> Unit = {},
    showTourCard: Boolean = false,
    onStartTour: () -> Unit = {},
    onDismissTour: () -> Unit = {},
    onExport: (ExportFormat) -> Unit = {}
) {
    val filter = state.period.filter
    val periodLabel = state.period.label()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
                navigationIcon = { MenuButton() },
                actions = {
                    IconButton(
                        onClick = { onOpenTransactions(TransactionsRoute(focusSearch = true)) },
                        modifier = Modifier.tourSpot(Spot.SEARCH)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search_transactions))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_expense)) },
                modifier = Modifier.tourSpot(Spot.ADD_EXPENSE)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 88.dp // room for the FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- New here? (once, until started or declined) ----
            if (showTourCard) {
                item { TourCard(onStartTour, onDismissTour) }
            }

            // ---- Filter: Day / Week / Month / Year ----
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().tourSpot(Spot.PERIOD)) {
                    TimeFilter.entries.forEachIndexed { i, f ->
                        SegmentedButton(
                            selected = f == filter,
                            onClick = { onFilterChange(f) },
                            shape = SegmentedButtonDefaults.itemShape(i, TimeFilter.entries.size),
                            label = { Text(f.title) }
                        )
                    }
                }
            }

            // ---- Period navigator ----
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPreviousPeriod) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_previous))
                    }
                    Text(
                        periodLabel,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = onNextPeriod, enabled = state.canGoNext) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_next))
                    }
                }
            }

            // ---- Summary tiles ----
            item {
                val change = state.changePercent?.let {
                    val change = (if (it >= 0) "▲ " else "▼ ") + stringResource(R.string.percent, abs(it).roundToInt())
                    when (filter) {
                        TimeFilter.DAY -> stringResource(R.string.change_vs_day, change)
                        TimeFilter.WEEK -> stringResource(R.string.change_vs_week, change)
                        TimeFilter.MONTH -> stringResource(R.string.change_vs_month, change)
                        TimeFilter.YEAR -> stringResource(R.string.change_vs_year, change)
                    }
                } ?: when (filter) {
                    TimeFilter.DAY -> stringResource(R.string.no_data_day)
                    TimeFilter.WEEK -> stringResource(R.string.no_data_week)
                    TimeFilter.MONTH -> stringResource(R.string.no_data_month)
                    TimeFilter.YEAR -> stringResource(R.string.no_data_year)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        stringResource(R.string.total_spent), money(state.total), change,
                        MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f)
                    )
                    StatCard(
                        stringResource(R.string.tab_transactions), state.count.toString(), stringResource(R.string.average_per_day, money(state.averagePerDay, rounded = true)),
                        MaterialTheme.colorScheme.surfaceContainerHigh, Modifier.weight(1f)
                    )
                }
            }

            // ---- Monthly budget (Month view) ----
            if (budget != null && (budget.hasBudgets || budget.isCurrentMonth)) {
                item { BudgetCard(budget, onOpenBudgets) }
            }

            // ---- Upcoming recurring expenses (next 7 days) ----
            if (upcoming.isNotEmpty()) {
                item { UpcomingCard(upcoming, onOpenRecurring) }
            }

            // ---- Lend & borrow (only while something is open) ----
            if (!debtTotals.isEmpty) {
                item { DebtsCard(debtTotals, onOpenDebts) }
            }

            if (!state.loading && state.count == 0) {
                item { EmptyState(periodLabel, onAddExpense) }
            } else if (state.count > 0) {
                // ---- Donut chart ----
                item {
                    SectionCard(stringResource(R.string.spending_by_category)) {
                        Box(
                            Modifier
                                .size(200.dp)
                                .align(Alignment.CenterHorizontally)
                                .tourSpot(Spot.CHART),
                            contentAlignment = Alignment.Center
                        ) {
                            DonutChart(state.categories, Modifier.size(200.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    stringResource(R.string.total), style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    money(state.total), style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        state.categories.forEach { c ->
                            LegendRow(c, state.total, onClick = {
                                // Same category and period as on screen
                                onOpenTransactions(
                                    TransactionsRoute(
                                        category = c.category.key,
                                        startDay = state.period.start.toEpochDay(),
                                        endDay = state.period.endExclusive.minusDays(1).toEpochDay()
                                    )
                                )
                            })
                        }
                    }
                }

                // ---- Bar chart ----
                item {
                    val title = when (filter) {
                        TimeFilter.DAY -> stringResource(R.string.chart_day)
                        TimeFilter.WEEK -> stringResource(R.string.chart_week)
                        TimeFilter.MONTH -> stringResource(R.string.chart_month)
                        TimeFilter.YEAR -> stringResource(R.string.chart_year)
                    }
                    SectionCard(title) {
                        BarChart(state.bars, barColor = MaterialTheme.colorScheme.primary)
                    }
                }

                // ---- Recent expenses ----
                item {
                    SectionCard(stringResource(R.string.recent)) {
                        state.recent.forEachIndexed { i, e ->
                            if (i > 0) HorizontalDivider()
                            ExpenseListItem(e, onClick = { onExpenseClick(e.id) })
                        }
                        TextButton(
                            onClick = { onOpenTransactions(TransactionsRoute()) },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text(stringResource(R.string.see_all_transactions)) }
                    }
                }

                // ---- Generate report ----
                item {
                    SectionCard(stringResource(R.string.generate_report)) {
                        Text(
                            stringResource(R.string.generate_report_desc, periodLabel),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { onExport(ExportFormat.EXCEL) },
                                modifier = Modifier.weight(1f)
                            ) { Text(stringResource(R.string.export_excel)) }
                            Button(
                                onClick = { onExport(ExportFormat.PDF) },
                                modifier = Modifier.weight(1f)
                            ) { Text(stringResource(R.string.export_pdf)) }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// Reusable pieces
// ============================================================================

/** "Take a quick tour": on Home until the user starts it or says no. */
@Composable
private fun TourCard(onStart: () -> Unit, onDismiss: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(stringResource(R.string.tour_card_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.tour_card_text), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.align(Alignment.End)) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.tour_card_no)) }
                TextButton(onClick = onStart) { Text(stringResource(R.string.tour_card_start)) }
            }
        }
    }
}

@Composable
private fun EmptyState(periodLabel: String, onAddExpense: () -> Unit) {
    SectionCard(stringResource(R.string.empty_title)) {
        Text(
            stringResource(R.string.empty_desc, periodLabel),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onAddExpense) { Text(stringResource(R.string.add_expense)) }
    }
}

@Composable
private fun StatCard(label: String, value: String, caption: String, container: Color, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = container)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(
                value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(caption, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun LegendRow(c: CategoryTotal, total: Double, onClick: () -> Unit) {
    val percent = if (total > 0) (c.amount / total * 100).toInt() else 0
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(c.category.color))
        Spacer(Modifier.width(12.dp))
        Text(c.category.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            stringResource(R.string.percent, percent), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp) // fixed column so amounts line up
        )
        Spacer(Modifier.width(16.dp))
        Text(money(c.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BudgetCard(budget: DashboardBudget, onOpen: () -> Unit) {
    if (!budget.hasBudgets) {
        // Gentle prompt, current month only
        Card(
            Modifier.fillMaxWidth().clickable(onClick = onOpen),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(R.string.budget_set_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onOpen) { Text(stringResource(R.string.budget_set)) }
            }
        }
        return
    }
    SectionCard(stringResource(R.string.budget_section)) {
        budget.overall?.let { s ->
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    money(s.spent), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    " " + stringResource(R.string.budget_of, money(s.budget.amount)), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            BudgetProgressBar(s)
            Spacer(Modifier.height(8.dp))
            Text(budgetLeftText(s), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            budgetPaceText(s)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (budget.attention.isNotEmpty()) {
            if (budget.overall != null) Spacer(Modifier.height(12.dp))
            budget.attention.take(3).forEach { s ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(s.budget.category!!.color))
                    Spacer(Modifier.width(10.dp))
                    Text(s.budget.category.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(110.dp))
                    BudgetProgressBar(s, Modifier.weight(1f), height = 6)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (s.left < 0) stringResource(R.string.budget_over) else stringResource(R.string.percent, s.percent),
                        style = MaterialTheme.typography.labelLarge,
                        color = budgetColor(s.level),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp)
                    )
                }
            }
        } else if (budget.overall == null) {
            Text(stringResource(R.string.budget_all_on_track), style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.budget_all)) }
    }
}

@Composable
private fun UpcomingCard(upcoming: List<RecurringExpense>, onSeeAll: () -> Unit) {
    SectionCard(stringResource(R.string.upcoming_week)) {
        upcoming.take(4).forEachIndexed { i, rule ->
            if (i > 0) HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onSeeAll).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(rule.category.color))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(rule.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        relativeDay(rule.nextDate!!),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(money(rule.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
        TextButton(onClick = onSeeAll, modifier = Modifier.align(Alignment.End)) {
            Text(if (upcoming.size > 4) stringResource(R.string.see_all_count, upcoming.size) else stringResource(R.string.manage_recurring))
        }
    }
}

@Composable
private fun DebtsCard(totals: DebtTotals, onOpen: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.debts_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            DebtTotalsRow(totals)
            TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.End)) {
                Text(pluralStringResource(R.plurals.debts_open_count, totals.openCount, totals.openCount))
            }
        }
    }
}

/** Animated donut (pie) chart. */
@Composable
private fun DonutChart(data: List<CategoryTotal>, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val total = data.sumOf { it.amount }
    Canvas(modifier) {
        if (total <= 0) return@Canvas
        val stroke = 28.dp.toPx()
        val diameter = min(size.width, size.height) - stroke
        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
        val gap = if (data.size > 1) 1.5f else 0f // degrees between slices
        var start = -90f
        data.forEach { item ->
            val sweep = (item.amount / total * 360).toFloat() * progress.value
            if (sweep > gap) {
                drawArc(
                    color = item.category.color,
                    startAngle = start + gap / 2,
                    sweepAngle = sweep - gap,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke)
                )
            }
            start += sweep
        }
    }
}

/** Animated vertical bar chart built from plain Compose layouts. */
@Composable
private fun BarChart(data: List<Bucket>, barColor: Color, chartHeight: Int = 180) {
    if (data.isEmpty()) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val max = data.maxOf { it.amount }.coerceAtLeast(1.0)
    val showValues = data.size <= 7 // values above bars only when they fit

    Row(
        Modifier.fillMaxWidth().height((chartHeight + 40).dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { bar ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (showValues && bar.amount > 0) {
                    Text(
                        compactMoney(bar.amount), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Box(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height((chartHeight * (bar.amount / max) * progress.value).dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(barColor)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    bar.label, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ============================================================================
// Preview
// ============================================================================

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun DashboardPreview() {
    val today = LocalDate.of(2026, 11, 13)
    val period = Period.of(TimeFilter.MONTH, today)
    val expenses = listOf(
        Expense(1, "Groceries", 2400.0, Category.FOOD, today),
        Expense(2, "Metro card", 800.0, Category.TRANSPORT, today.minusDays(2)),
        Expense(3, "Shoes", 3200.0, Category.SHOPPING, today.minusDays(5)),
        Expense(4, "Electricity", 1900.0, Category.BILLS, today.minusDays(9))
    )
    MaterialTheme {
        DashboardContent(
            DashboardUiState(
                period = period,
                total = expenses.sumOf { it.amount },
                count = expenses.size,
                averagePerDay = expenses.sumOf { it.amount } / 13,
                changePercent = 8.0,
                categories = expenses.map { CategoryTotal(it.category, it.amount) },
                bars = period.buckets(expenses),
                recent = expenses,
                loading = false
            )
        )
    }
}
