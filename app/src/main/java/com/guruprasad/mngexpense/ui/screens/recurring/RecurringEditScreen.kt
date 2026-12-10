package com.guruprasad.mngexpense.ui.screens.recurring

import com.guruprasad.mngexpense.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.guruprasad.mngexpense.ui.common.CategoryChips
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.data.local.RecurringHistory
import com.guruprasad.mngexpense.domain.Category
import com.guruprasad.mngexpense.domain.Frequency
import com.guruprasad.mngexpense.ui.common.DatePickerModal
import com.guruprasad.mngexpense.ui.common.color
import com.guruprasad.mngexpense.util.money
import com.guruprasad.mngexpense.util.currencySymbol
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FORMAT: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE, d MMM yyyy") // follows the language

@Composable
fun RecurringEditScreen(
    ruleId: Long?,
    onClose: () -> Unit,
    viewModel: RecurringEditViewModel = viewModel(factory = RecurringEditViewModel.factory(ruleId))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onClose() }

    RecurringEditContent(
        state = state,
        preview = viewModel.preview(state),
        history = history,
        onBack = onClose,
        onTitleChange = viewModel::onTitleChange,
        onAmountChange = viewModel::onAmountChange,
        onCategoryChange = viewModel::onCategoryChange,
        onFrequencyChange = viewModel::onFrequencyChange,
        onEveryChange = viewModel::onEveryChange,
        onStartDateChange = viewModel::onStartDateChange,
        onHasEndDateChange = viewModel::onHasEndDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringEditContent(
    state: RecurringFormState,
    preview: RecurringPreview,
    history: RecurringHistory? = null,
    onBack: () -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onAmountChange: (String) -> Unit = {},
    onCategoryChange: (Category) -> Unit = {},
    onFrequencyChange: (Frequency) -> Unit = {},
    onEveryChange: (Int) -> Unit = {},
    onStartDateChange: (LocalDate) -> Unit = {},
    onHasEndDateChange: (Boolean) -> Unit = {},
    onEndDateChange: (LocalDate) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var pickStart by rememberSaveable { mutableStateOf(false) }
    var pickEnd by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) stringResource(R.string.recurring_edit_title) else stringResource(R.string.recurring_new_title)) },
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
                prefix = { Text(currencySymbol() + " ") },
                isError = state.amountError != null,
                supportingText = state.amountError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.expense_title_label)) },
                placeholder = { Text(stringResource(R.string.recurring_title_hint)) },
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

            // ---- Schedule ----
            Text(stringResource(R.string.recurring_repeats), style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Frequency.entries.forEachIndexed { i, f ->
                    SegmentedButton(
                        selected = f == state.frequency,
                        onClick = { onFrequencyChange(f) },
                        shape = SegmentedButtonDefaults.itemShape(i, Frequency.entries.size),
                        label = { Text(f.label) }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.recurring_every), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.width(12.dp))
                FilledTonalIconButton(onClick = { onEveryChange(state.every - 1) }, enabled = state.every > 1) {
                    Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_less_often))
                }
                Text(
                    state.every.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                FilledTonalIconButton(
                    onClick = { onEveryChange(state.every + 1) },
                    enabled = state.every < RecurringEditViewModel.MAX_EVERY
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_more_apart))
                }
                Spacer(Modifier.width(12.dp))
                Text(state.frequency.unit(state.every), style = MaterialTheme.typography.bodyLarge)
            }

            DateField(
                label = if (state.isEditing) stringResource(R.string.recurring_next_payment) else stringResource(R.string.recurring_first_payment),
                date = state.startDate,
                onClick = { pickStart = true },
                error = state.startDateError
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = state.hasEndDate, role = Role.Switch, onValueChange = onHasEndDateChange)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.recurring_ends), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (state.hasEndDate) stringResource(R.string.recurring_ends_on) else stringResource(R.string.recurring_ends_never),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.hasEndDate, onCheckedChange = null) // the whole row toggles
            }
            if (state.hasEndDate) {
                DateField(
                    label = stringResource(R.string.recurring_last_payment),
                    date = state.endDate,
                    onClick = { pickEnd = true },
                    error = state.endDateError
                )
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.expense_note_label)) },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            PreviewCard(state, preview, history)

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.isEditing) stringResource(R.string.save_changes) else stringResource(R.string.recurring_save))
            }
        }
    }

    if (pickStart) {
        DatePickerModal(
            initial = state.startDate,
            onPick = onStartDateChange,
            onDismiss = { pickStart = false },
            minDate = state.minStartDate // never on or before a payment that was already added
        )
    }
    if (pickEnd) {
        DatePickerModal(
            initial = state.endDate,
            onPick = onEndDateChange,
            onDismiss = { pickEnd = false },
            minDate = state.startDate
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.recurring_delete_title)) },
            text = {
                Text(
                    stringResource(R.string.recurring_delete_message, state.title)
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

@Composable
private fun DateField(label: String, date: LocalDate, onClick: () -> Unit, error: String? = null) {
    OutlinedTextField(
        value = date.format(DATE_FORMAT),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.cd_pick_date))
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/** Live summary: schedule, next date, what gets added right away, history. */
@Composable
private fun PreviewCard(state: RecurringFormState, preview: RecurringPreview, history: RecurringHistory?) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(Modifier.padding(16.dp)) {
            Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(preview.scheduleText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        state.paused -> stringResource(R.string.recurring_paused_hint)
                        preview.nextDate == null -> stringResource(R.string.recurring_no_more)
                        else -> stringResource(R.string.recurring_next, preview.nextDate.format(DATE_FORMAT))
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (preview.pastCount > 0) {
                    Text(
                        pluralStringResource(R.plurals.recurring_past_added, preview.pastCount, preview.pastCount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                preview.monthlyEquivalent?.let {
                    Text(stringResource(R.string.recurring_per_month, money(it, rounded = true)), style = MaterialTheme.typography.bodySmall)
                }
                if (history != null && history.count > 0) {
                    Text(
                        pluralStringResource(R.plurals.recurring_history, history.count, history.count, money(history.total)),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (state.isEditing) {
                    Text(
                        stringResource(R.string.recurring_edit_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun RecurringEditPreview() {
    MaterialTheme {
        RecurringEditContent(
            state = RecurringFormState(title = "Rent", amount = "15000", startDate = LocalDate.of(2026, 12, 1)),
            preview = RecurringPreview("Every month on the 1st", 0, LocalDate.of(2026, 12, 1), null)
        )
    }
}
