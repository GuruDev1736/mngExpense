package com.guruprasad.mngexpense.ui.screens.debt

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import androidx.core.app.NotificationManagerCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.os.Build
import android.Manifest
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.domain.DebtPayment
import com.guruprasad.mngexpense.ui.common.DatePickerModal
import com.guruprasad.mngexpense.ui.common.relativeDay
import com.guruprasad.mngexpense.util.currencySymbol
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FORMAT: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE, d MMM yyyy") // follows the language

@Composable
fun DebtEditScreen(
    debtId: Long?,
    onClose: () -> Unit,
    viewModel: DebtEditViewModel = viewModel(factory = DebtEditViewModel.factory(debtId))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val debt by viewModel.debt.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val people by viewModel.people.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.finished) { if (state.finished) onClose() }

    val shareTitle = stringResource(R.string.debt_send_reminder)
    DebtEditContent(
        state = state,
        debt = debt,
        payments = payments,
        people = people,
        onBack = onClose,
        onDirectionChange = viewModel::onDirectionChange,
        onPersonChange = viewModel::onPersonChange,
        onAmountChange = viewModel::onAmountChange,
        onDateChange = viewModel::onDateChange,
        onHasDueDateChange = viewModel::onHasDueDateChange,
        onDueDateChange = viewModel::onDueDateChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onAddPayment = viewModel::addPayment,
        onSettle = viewModel::settle,
        onDeletePayment = viewModel::deletePayment,
        onSendReminder = { text ->
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, shareTitle))
            Analytics.log(AppEvent.DEBT_REMINDER_SHARED)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DebtEditContent(
    state: DebtFormState,
    debt: Debt? = null,
    payments: List<DebtPayment> = emptyList(),
    people: List<String> = emptyList(),
    onBack: () -> Unit = {},
    onDirectionChange: (DebtDirection) -> Unit = {},
    onPersonChange: (String) -> Unit = {},
    onAmountChange: (String) -> Unit = {},
    onDateChange: (LocalDate) -> Unit = {},
    onHasDueDateChange: (Boolean) -> Unit = {},
    onDueDateChange: (LocalDate) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onDelete: () -> Unit = {},
    onAddPayment: (String, LocalDate) -> String? = { _, _ -> null },
    onSettle: () -> Unit = {},
    onDeletePayment: (Long) -> Unit = {},
    onSendReminder: (String) -> Unit = {},
    today: LocalDate = LocalDate.now()
) {
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var pickDue by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var recordPayment by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isEditing) R.string.debt_edit_title else R.string.debt_new_title)) },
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
            // ---- Saved entry: where it stands, payments ----
            if (debt != null) {
                val shareText = stringResource(
                    R.string.debt_share_text, debt.person, money(debt.remaining), debt.date.format(SHORT_DATE)
                )
                StatusCard(
                    debt = debt,
                    today = today,
                    onRecordPayment = { recordPayment = true },
                    onSettle = onSettle,
                    onSendReminder = { onSendReminder(shareText) }
                )
                if (payments.isNotEmpty()) {
                    PaymentsCard(payments, onDeletePayment)
                }
                HorizontalDivider()
                Text(stringResource(R.string.debt_details), style = MaterialTheme.typography.titleMedium)
            }

            // ---- The form ----
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                DebtDirection.entries.forEachIndexed { i, d ->
                    SegmentedButton(
                        selected = d == state.direction,
                        onClick = { onDirectionChange(d) },
                        shape = SegmentedButtonDefaults.itemShape(i, DebtDirection.entries.size),
                        label = { Text(stringResource(if (d == DebtDirection.LENT) R.string.debt_i_lent else R.string.debt_i_borrowed)) }
                    )
                }
            }
            Column {
                OutlinedTextField(
                    value = state.person,
                    onValueChange = onPersonChange,
                    label = {
                        Text(stringResource(if (state.direction == DebtDirection.LENT) R.string.debt_person_lent else R.string.debt_person_borrowed))
                    },
                    placeholder = { Text(stringResource(R.string.debt_person_hint)) },
                    isError = state.personError != null,
                    supportingText = state.personError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                // Names used before: one tap instead of typing
                val suggestions = people
                    .filter { it.isNotBlank() && !it.equals(state.person.trim(), ignoreCase = true) }
                    .filter { state.person.isBlank() || it.startsWith(state.person.trim(), ignoreCase = true) }
                    .take(MAX_SUGGESTIONS)
                if (suggestions.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggestions.forEach { name ->
                            SuggestionChip(onClick = { onPersonChange(name) }, label = { Text(name) })
                        }
                    }
                }
            }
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
            DateField(stringResource(R.string.debt_date), state.date, onClick = { pickDate = true })

            val askNotifications = rememberNotificationRequest()
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = state.hasDueDate, role = Role.Switch) { on ->
                        onHasDueDateChange(on)
                        if (on) askNotifications()
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.debt_due_date), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(if (state.hasDueDate) R.string.debt_due_desc_on else R.string.debt_due_desc_off),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.hasDueDate, onCheckedChange = null) // the whole row toggles
            }
            if (state.hasDueDate) {
                DateField(stringResource(R.string.debt_due_date), state.dueDate, onClick = { pickDue = true })
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.expense_note_label)) },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                stringResource(R.string.debt_not_spending),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (state.isEditing) R.string.save_changes else R.string.debt_save))
            }
        }
    }

    if (pickDate) {
        DatePickerModal(initial = state.date, onPick = onDateChange, onDismiss = { pickDate = false }, maxDate = today)
    }
    if (pickDue) {
        DatePickerModal(initial = state.dueDate, onPick = onDueDateChange, onDismiss = { pickDue = false }, minDate = state.date)
    }
    if (recordPayment && debt != null) {
        PaymentDialog(debt, today, onSave = onAddPayment, onDismiss = { recordPayment = false })
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.debt_delete_title)) },
            text = { Text(stringResource(R.string.debt_delete_message)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

private const val MAX_SUGGESTIONS = 6

/** "Rahul owes you ₹300", how much was paid back, and the actions. */
@Composable
private fun StatusCard(
    debt: Debt,
    today: LocalDate,
    onRecordPayment: () -> Unit,
    onSettle: () -> Unit,
    onSendReminder: () -> Unit
) {
    val color = debtColor(debt.direction)
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PersonAvatar(debt.person, color, size = 48)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(
                            if (debt.direction == DebtDirection.LENT) R.string.debt_owes_you else R.string.debt_you_owe_person,
                            debt.person
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (debt.isSettled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = color)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                stringResource(R.string.debt_settled), style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold, color = color
                            )
                        }
                    } else {
                        Text(
                            money(debt.remaining), style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold, color = color
                        )
                    }
                }
            }
            if (debt.paid > 0) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (debt.paid / debt.amount).toFloat().coerceIn(0f, 1f) },
                    color = color,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.debt_paid_back, money(debt.paid), money(debt.amount)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!debt.isSettled) {
                when {
                    debt.isOverdue(today) -> stringResource(R.string.debt_overdue, debt.dueDate!!.format(SHORT_DATE)) to MaterialTheme.colorScheme.error
                    debt.dueDate != null -> stringResource(R.string.debt_due_on, relativeDay(debt.dueDate, today)) to MaterialTheme.colorScheme.primary
                    else -> null
                }?.let { (text, c) ->
                    Spacer(Modifier.height(6.dp))
                    Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = c)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onRecordPayment, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.debt_record_payment), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(onClick = onSettle, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.debt_mark_settled), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (debt.direction == DebtDirection.LENT) {
                    TextButton(onClick = onSendReminder, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.debt_send_reminder))
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentsCard(payments: List<DebtPayment>, onDelete: (Long) -> Unit) {
    var toDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 4.dp)) {
            Text(stringResource(R.string.debt_payments), style = MaterialTheme.typography.titleSmall)
            payments.forEach { p ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.date.format(DATE_FORMAT), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(money(p.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    IconButton(onClick = { toDelete = p.id }) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.debt_delete_payment))
                    }
                }
            }
        }
    }
    toDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.debt_delete_payment_title)) },
            confirmButton = {
                TextButton(onClick = { onDelete(id); toDelete = null }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

/** Amount (what's left, to start with) and date of a payment back. */
@Composable
private fun PaymentDialog(
    debt: Debt,
    today: LocalDate,
    onSave: (String, LocalDate) -> String?,
    onDismiss: () -> Unit
) {
    var amount by rememberSaveable { mutableStateOf(DebtEditViewModel.formatAmount(debt.remaining)) }
    var date by rememberSaveable { mutableStateOf(today) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var pickDate by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.debt_record_payment)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { v ->
                        if (v.isEmpty() || DebtEditViewModel.AMOUNT_INPUT.matches(v)) { amount = v; error = null }
                    },
                    label = { Text(stringResource(R.string.debt_payment_amount)) },
                    prefix = { Text(currencySymbol() + " ") },
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                DateField(stringResource(R.string.debt_date), date, onClick = { pickDate = true })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                error = onSave(amount, date)
                if (error == null) onDismiss()
            }) { Text(stringResource(R.string.debt_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
    if (pickDate) {
        DatePickerModal(
            initial = date, onPick = { date = it }, onDismiss = { pickDate = false },
            minDate = debt.date, maxDate = today
        )
    }
}

@Composable
private fun DateField(label: String, date: LocalDate, onClick: () -> Unit) {
    OutlinedTextField(
        value = date.format(DATE_FORMAT),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.cd_pick_date))
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun DebtEditPreview() {
    val debt = Debt(1, "Rahul", DebtDirection.LENT, 500.0, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 10), paid = 200.0)
    MaterialTheme {
        DebtEditContent(
            state = DebtFormState(id = 1, person = "Rahul", amount = "500", date = debt.date, hasDueDate = true, dueDate = debt.dueDate!!),
            debt = debt,
            payments = listOf(DebtPayment(1, 1, 200.0, LocalDate.of(2026, 12, 8))),
            today = LocalDate.of(2026, 12, 15)
        )
    }
}

/** Asks to allow notifications (Android 13+) if they're off: the due-date reminder needs them. */
@Composable
private fun rememberNotificationRequest(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    return {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
