package com.guruprasad.mngexpense.ui.screens.debt

import com.guruprasad.mngexpense.ui.tour.Spot
import com.guruprasad.mngexpense.ui.tour.tourSpot
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.domain.DebtTotals
import com.guruprasad.mngexpense.ui.common.relativeDay
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Green for money coming to me, red for money I owe — same in light and dark. */
@Composable
fun debtColor(direction: DebtDirection): Color =
    if (direction == DebtDirection.LENT) Color(0xFF2E7D32).let { if (isDark()) Color(0xFF81C784) else it }
    else MaterialTheme.colorScheme.error

@Composable
private fun isDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

internal val SHORT_DATE: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM") // follows the language

@Composable
fun DebtListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: DebtListViewModel = viewModel(factory = DebtListViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DebtListContent(state, onBack, onAdd, onOpen)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtListContent(
    state: DebtListState,
    onBack: () -> Unit = {},
    onAdd: () -> Unit = {},
    onOpen: (Long) -> Unit = {},
    today: LocalDate = LocalDate.now()
) {
    var showSettled by rememberSaveable { mutableStateOf(false) }
    val hasAny = state.open.isNotEmpty() || state.settled.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.debts_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        floatingActionButton = {
            if (hasAny) {
                ExtendedFloatingActionButton(
                    onClick = onAdd,
                    modifier = Modifier.tourSpot(Spot.DEBT_ADD),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.debt_add)) }
                )
            }
        }
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 88.dp // room for the FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasAny) {
                item { EmptyDebts(onAdd) }
                return@LazyColumn
            }
            item { DebtTotalsCard(state.totals) }
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !showSettled, onClick = { showSettled = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        label = { Text(stringResource(R.string.debts_tab_open, state.open.size)) }
                    )
                    SegmentedButton(
                        selected = showSettled, onClick = { showSettled = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        label = { Text(stringResource(R.string.debts_tab_settled, state.settled.size)) }
                    )
                }
            }
            val list = if (showSettled) state.settled else state.open
            if (list.isEmpty()) {
                item {
                    Text(
                        stringResource(if (showSettled) R.string.debts_none_settled else R.string.debts_all_settled),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
            }
            items(list, key = { it.id }) { debt ->
                DebtRow(debt, today, onClick = { onOpen(debt.id) })
            }
        }
    }
}

/** "You'll get ₹1,500 · You owe ₹800". Also used on the dashboard. */
@Composable
fun DebtTotalsRow(totals: DebtTotals, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.debts_you_get), style = MaterialTheme.typography.labelLarge)
            Text(
                money(totals.toGet), style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold, color = amountColor(totals.toGet, DebtDirection.LENT)
            )
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(stringResource(R.string.debts_you_owe), style = MaterialTheme.typography.labelLarge)
            Text(
                money(totals.toPay), style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold, color = amountColor(totals.toPay, DebtDirection.BORROWED)
            )
        }
    }
}

/** Nothing open on that side: plain grey instead of green or red. */
@Composable
private fun amountColor(amount: Double, direction: DebtDirection): Color =
    if (amount < Debt.SETTLED_BELOW) MaterialTheme.colorScheme.onSurfaceVariant else debtColor(direction)

@Composable
private fun DebtTotalsCard(totals: DebtTotals) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        DebtTotalsRow(totals, Modifier.padding(16.dp))
    }
}

@Composable
private fun DebtRow(debt: Debt, today: LocalDate, onClick: () -> Unit) {
    val color = debtColor(debt.direction)
    val dateText = debt.date.format(SHORT_DATE)
    val subtitle = stringResource(
        if (debt.direction == DebtDirection.LENT) R.string.debt_row_lent else R.string.debt_row_borrowed, dateText
    )
    val status: Pair<String, Color>? = when {
        debt.isSettled -> stringResource(R.string.debt_settled) to MaterialTheme.colorScheme.onSurfaceVariant
        debt.isOverdue(today) -> stringResource(R.string.debt_overdue, debt.dueDate!!.format(SHORT_DATE)) to MaterialTheme.colorScheme.error
        debt.dueDate != null -> stringResource(R.string.debt_due_on, relativeDay(debt.dueDate, today)) to MaterialTheme.colorScheme.primary
        else -> null
    }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            Modifier.padding(16.dp).alpha(if (debt.isSettled) 0.7f else 1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonAvatar(debt.person, color)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(debt.person, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                status?.let { (text, c) ->
                    Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = c)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    money(if (debt.isSettled) debt.amount else debt.remaining),
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    color = if (debt.isSettled) MaterialTheme.colorScheme.onSurfaceVariant else color
                )
                if (!debt.isSettled && debt.paid > 0) {
                    Text(
                        stringResource(R.string.debt_of, money(debt.amount)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** A circle with the person's first letter. */
@Composable
fun PersonAvatar(name: String, color: Color, size: Int = 40) {
    Box(
        Modifier.size(size.dp).background(color.copy(alpha = 0.15f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = color
        )
    }
}

@Composable
private fun EmptyDebts(onAdd: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.Handshake, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.debts_empty_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.debts_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAdd, modifier = Modifier.tourSpot(Spot.DEBT_ADD)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.debt_add))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DebtListPreview() {
    val today = LocalDate.of(2026, 12, 15)
    val debts = listOf(
        Debt(1, "Rahul", DebtDirection.LENT, 500.0, LocalDate.of(2026, 12, 2), dueDate = LocalDate.of(2026, 12, 10)),
        Debt(2, "Priya", DebtDirection.BORROWED, 2000.0, LocalDate.of(2026, 12, 5), dueDate = LocalDate.of(2026, 12, 20), paid = 500.0),
        Debt(3, "Amit", DebtDirection.LENT, 300.0, LocalDate.of(2026, 12, 12))
    )
    MaterialTheme {
        DebtListContent(DebtListState(debts, emptyList(), DebtTotals.of(debts), false), today = today)
    }
}
