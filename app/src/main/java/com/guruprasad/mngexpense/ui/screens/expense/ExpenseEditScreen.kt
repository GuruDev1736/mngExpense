package com.guruprasad.mngexpense.ui.screens.expense

import com.guruprasad.mngexpense.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.LocalActivity
import com.guruprasad.mngexpense.data.pay.PaymentApps
import com.guruprasad.mngexpense.ui.common.CategoryChips
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import com.guruprasad.mngexpense.domain.Frequency
import com.guruprasad.mngexpense.domain.RecurringExpense
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.domain.Category
import com.guruprasad.mngexpense.ui.common.CurrencyPickerDialog
import com.guruprasad.mngexpense.ui.common.color
import com.guruprasad.mngexpense.util.currencySymbol
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val DAY_MS = 86_400_000L

@Composable
fun ExpenseEditScreen(
    expenseId: Long?,
    onClose: () -> Unit,
    onOpenRecurring: (Long) -> Unit = {},
    viewModel: ExpenseEditViewModel = viewModel(factory = ExpenseEditViewModel.factory(expenseId))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val budgetHint by viewModel.budgetHint.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val paidMessage = stringResource(R.string.pay_saved, money(state.homeAmount ?: 0.0))
    LaunchedEffect(state.finished) {
        if (!state.finished) return@LaunchedEffect
        val payApp = state.payAfterSaving
        onClose()
        if (payApp != null && activity != null) PaymentApps.open(activity, payApp, paidMessage)
    }

    ExpenseEditContent(
        state = state,
        budgetHint = budgetHint,
        onBack = onClose,
        onTitleChange = viewModel::onTitleChange,
        onAmountChange = viewModel::onAmountChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onRateChange = viewModel::onRateChange,
        onCategoryChange = viewModel::onCategoryChange,
        onDateChange = viewModel::onDateChange,
        onNoteChange = viewModel::onNoteChange,
        onPayChange = viewModel::onPayChange,
        onRepeatChange = viewModel::onRepeatChange,
        onRepeatFrequencyChange = viewModel::onRepeatFrequencyChange,
        onOpenRecurring = onOpenRecurring,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseEditContent(
    state: ExpenseFormState,
    budgetHint: String? = null,
    onBack: () -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onAmountChange: (String) -> Unit = {},
    onCurrencyChange: (String) -> Unit = {},
    onRateChange: (String) -> Unit = {},
    onCategoryChange: (Category) -> Unit = {},
    onDateChange: (LocalDate) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
    onPayChange: (Boolean) -> Unit = {},
    onRepeatChange: (Boolean) -> Unit = {},
    onRepeatFrequencyChange: (Frequency) -> Unit = {},
    onOpenRecurring: (Long) -> Unit = {},
    onSave: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pickCurrency by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) stringResource(R.string.expense_edit_title) else stringResource(R.string.add_expense)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.amount,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.filter_amount)) },
                prefix = { Text(currencySymbol(state.currency) + " ") },
                trailingIcon = {
                    // Pay in another currency (e.g. on a trip)
                    TextButton(onClick = { pickCurrency = true }, modifier = Modifier.padding(end = 4.dp)) {
                        Text(state.currency)
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = stringResource(R.string.cd_change_currency))
                    }
                },
                isError = state.amountError != null,
                supportingText = state.amountError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.isForeign) ExchangeRateRow(state, onRateChange)
            budgetHint?.let { BudgetHint(it) }
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.expense_title_label)) },
                placeholder = { Text(stringResource(R.string.category_name_hint)) },
                isError = state.titleError != null,
                supportingText = state.titleError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.filter_category), style = MaterialTheme.typography.titleSmall)
            CategoryChips(selected = state.category, onSelect = onCategoryChange)

            OutlinedTextField(
                value = state.date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.filter_date)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.cd_pick_date))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // ---- Recurring ----
            if (!state.isEditing && !state.isForeign) {
                RepeatSection(state, onRepeatChange, onRepeatFrequencyChange)
            } else if (state.recurringId != null) {
                AutoAddedCard(onManage = { onOpenRecurring(state.recurringId) })
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.expense_note_label)) },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            if (state.canPay) state.payApp?.let { PaySwitch(it.label, state.pay, onPayChange) }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(
                    when {
                        state.isEditing -> stringResource(R.string.save_changes)
                        state.payAfterSaving != null -> stringResource(R.string.pay_add_and_pay)
                        state.repeat -> stringResource(R.string.add_recurring_expense)
                        else -> stringResource(R.string.add_expense)
                    }
                )
            }
        }
    }

    if (showDatePicker) {
        val todayMs = LocalDate.now().toEpochDay() * DAY_MS
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date.toEpochDay() * DAY_MS,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayMs
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    // DatePicker reports midnight UTC, so dividing by a day gives the epoch day
                    pickerState.selectedDateMillis?.let { onDateChange(LocalDate.ofEpochDay(it / DAY_MS)) }
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) } }
        ) { DatePicker(pickerState) }
    }

    if (pickCurrency) {
        CurrencyPickerDialog(
            title = stringResource(R.string.paid_in),
            selected = state.currency,
            onPick = { onCurrencyChange(it); pickCurrency = false },
            onDismiss = { pickCurrency = false }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.expense_delete_title)) },
            text = { Text(stringResource(R.string.delete_permanently, state.title)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatSection(
    state: ExpenseFormState,
    onRepeatChange: (Boolean) -> Unit,
    onFrequencyChange: (Frequency) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = state.repeat, role = Role.Switch, onValueChange = onRepeatChange)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.EventRepeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.repeat), style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (state.repeat) {
                        val preview = RecurringExpense(
                            title = "", amount = 0.0, category = state.category,
                            frequency = state.repeatFrequency, startDate = state.date
                        )
                        stringResource(R.string.repeat_added_automatically, preview.scheduleText().replaceFirstChar { it.lowercase() })
                    } else stringResource(R.string.repeat_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = state.repeat, onCheckedChange = null) // the whole row toggles
        }
        if (state.repeat) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Frequency.entries.forEach { f ->
                    FilterChip(
                        selected = f == state.repeatFrequency,
                        onClick = { onFrequencyChange(f) },
                        label = { Text(f.label) }
                    )
                }
            }
        }
    }
}

/** "Pay with Google Pay": on by default when set up in Settings; off for e.g. cash. */
@Composable
private fun PaySwitch(appName: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.pay_with, appName), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(if (checked) R.string.pay_with_on else R.string.pay_with_off),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = null) // the whole row toggles
    }
}

/** "1 USD = [83.2] INR  → ₹8,320" for an amount in a foreign currency. */
@Composable
private fun ExchangeRateRow(state: ExpenseFormState, onRateChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = state.rate,
            onValueChange = onRateChange,
            label = { Text(stringResource(R.string.exchange_rate)) },
            prefix = { Text(stringResource(R.string.exchange_rate_prefix, state.currency)) },
            suffix = { Text(state.home) },
            isError = state.rateError != null,
            supportingText = {
                Text(
                    state.rateError ?: state.homeAmount?.let { stringResource(R.string.exchange_rate_result, money(it, state.home)) }
                        ?: stringResource(R.string.exchange_rate_hint)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Warning under the amount when saving would go over a budget. */
@Composable
private fun BudgetHint(text: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Warning, contentDescription = null,
            tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}

/** Shown when editing an expense that a recurring rule added. */
@Composable
private fun AutoAddedCard(onManage: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EventRepeat, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.expense_from_recurring),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onManage) { Text(stringResource(R.string.action_manage)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseEditPreview() {
    MaterialTheme {
        ExpenseEditContent(ExpenseFormState(title = "Groceries", amount = "2400", date = LocalDate.of(2026, 11, 13)))
    }
}
