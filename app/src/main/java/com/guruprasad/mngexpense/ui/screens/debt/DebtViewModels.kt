package com.guruprasad.mngexpense.ui.screens.debt

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.repository.DebtRepository
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.domain.DebtPayment
import com.guruprasad.mngexpense.domain.DebtTotals
import com.guruprasad.mngexpense.domain.PaymentProblem
import com.guruprasad.mngexpense.domain.paymentProblem
import com.guruprasad.mngexpense.domain.sortedForList
import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.util.money
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

// ============================================================================
// List
// ============================================================================

data class DebtListState(
    val open: List<Debt> = emptyList(),
    val settled: List<Debt> = emptyList(),
    val totals: DebtTotals = DebtTotals(),
    val loading: Boolean = true
)

class DebtListViewModel(
    repository: DebtRepository,
    private val today: () -> LocalDate = LocalDate::now
) : ViewModel() {

    val state: StateFlow<DebtListState> = repository.observeAll()
        .map { debts ->
            val sorted = debts.sortedForList(today())
            DebtListState(
                open = sorted.filterNot { it.isSettled },
                settled = sorted.filter { it.isSettled },
                totals = DebtTotals.of(debts),
                loading = false
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtListState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MngExpenseApp
                DebtListViewModel(app.debtRepository)
            }
        }
    }
}

// ============================================================================
// Add / edit
// ============================================================================

data class DebtFormState(
    val id: Long? = null,
    val direction: DebtDirection = DebtDirection.LENT,
    val person: String = "",
    val amount: String = "",
    val date: LocalDate = LocalDate.now(),
    val hasDueDate: Boolean = false,
    val dueDate: LocalDate = LocalDate.now().plusWeeks(1),
    val note: String = "",
    val personError: String? = null,
    val amountError: String? = null,
    val loading: Boolean = false,
    /** True once saved or deleted: the screen should close. */
    val finished: Boolean = false
) {
    val isEditing get() = id != null
}

class DebtEditViewModel(
    private val repository: DebtRepository,
    private val debtId: Long?,
    private val today: () -> LocalDate = LocalDate::now
) : ViewModel() {

    private val _state = MutableStateFlow(DebtFormState(id = debtId, loading = debtId != null))
    val state: StateFlow<DebtFormState> = _state.asStateFlow()

    /** The saved debt, kept up to date as payments are added (null when adding). */
    val debt: StateFlow<Debt?> = (if (debtId != null) repository.observe(debtId) else flowOf(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val payments: StateFlow<List<DebtPayment>> =
        (if (debtId != null) repository.observePayments(debtId) else flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Names used before, for quick picking. */
    val people: StateFlow<List<String>> = repository.observePeople()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        if (debtId != null) viewModelScope.launch {
            val d = repository.get(debtId)
            _state.update {
                if (d == null) it.copy(loading = false, finished = true) // deleted elsewhere
                else it.copy(
                    direction = d.direction,
                    person = d.person,
                    amount = formatAmount(d.amount),
                    date = d.date,
                    hasDueDate = d.dueDate != null,
                    dueDate = d.dueDate ?: d.date.plusWeeks(1),
                    note = d.note,
                    loading = false
                )
            }
        }
    }

    fun onDirectionChange(v: DebtDirection) = _state.update { it.copy(direction = v) }
    fun onPersonChange(v: String) = _state.update { it.copy(person = v.take(MAX_NAME), personError = null) }
    fun onNoteChange(v: String) = _state.update { it.copy(note = v) }
    fun onHasDueDateChange(v: Boolean) = _state.update {
        it.copy(hasDueDate = v, dueDate = if (it.dueDate.isBefore(it.date)) it.date.plusWeeks(1) else it.dueDate)
    }
    fun onDueDateChange(d: LocalDate) = _state.update { it.copy(dueDate = d) }
    fun onDateChange(d: LocalDate) = _state.update {
        it.copy(date = d, dueDate = if (it.dueDate.isBefore(d)) d.plusWeeks(1) else it.dueDate)
    }

    fun onAmountChange(v: String) {
        if (v.isEmpty() || AMOUNT_INPUT.matches(v)) _state.update { it.copy(amount = v, amountError = null) }
    }

    fun save() {
        val s = _state.value
        val amount = s.amount.toDoubleOrNull()
        val paid = debt.value?.paid ?: 0.0
        val personError = if (s.person.isBlank()) AppText.get(R.string.debt_error_person) else null
        val amountError = when {
            amount == null || amount <= 0 -> AppText.get(R.string.error_amount)
            amount < paid - Debt.SETTLED_BELOW -> AppText.get(R.string.debt_error_below_paid, money(paid))
            else -> null
        }
        if (personError != null || amountError != null) {
            _state.update { it.copy(personError = personError, amountError = amountError) }
            return
        }
        viewModelScope.launch {
            repository.save(
                Debt(
                    id = s.id ?: 0,
                    person = s.person.trim(),
                    direction = s.direction,
                    amount = amount!!,
                    date = s.date,
                    dueDate = if (s.hasDueDate) s.dueDate else null,
                    note = s.note.trim(),
                    reminded = debt.value?.reminded ?: false
                )
            )
            Analytics.log(
                if (s.isEditing) AppEvent.DEBT_EDITED else AppEvent.DEBT_ADDED,
                Detail("direction", s.direction),
                Detail("due_date", s.hasDueDate)
            )
            _state.update { it.copy(finished = true) }
        }
    }

    /**
     * Records a payment back.
     * @return why it can't be recorded, or null when it was
     */
    fun addPayment(amountText: String, date: LocalDate): String? {
        val d = debt.value ?: return null
        val amount = amountText.toDoubleOrNull()
        when (paymentProblem(amount, d.remaining)) {
            PaymentProblem.NOT_POSITIVE -> return AppText.get(R.string.error_amount)
            PaymentProblem.MORE_THAN_LEFT -> return AppText.get(R.string.debt_error_more_than_left, money(d.remaining))
            null -> Unit
        }
        viewModelScope.launch {
            repository.addPayment(d.id, amount!!, date)
            Analytics.log(AppEvent.DEBT_PAYMENT_ADDED)
        }
        return null
    }

    fun settle() {
        val id = debtId ?: return
        viewModelScope.launch {
            repository.settle(id, today())
            Analytics.log(AppEvent.DEBT_SETTLED)
        }
    }

    fun deletePayment(id: Long) {
        viewModelScope.launch { repository.deletePayment(id) }
    }

    fun delete() {
        val id = debtId ?: return
        viewModelScope.launch {
            repository.delete(id)
            Analytics.log(AppEvent.DEBT_DELETED)
            _state.update { it.copy(finished = true) }
        }
    }

    companion object {
        const val MAX_NAME = 40
        val AMOUNT_INPUT = Regex("""\d{0,9}(\.\d{0,2})?""")

        fun formatAmount(v: Double): String =
            if (v % 1.0 == 0.0) v.toLong().toString() else "%.2f".format(Locale.ROOT, v)

        fun factory(debtId: Long?) = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MngExpenseApp
                DebtEditViewModel(app.debtRepository, debtId)
            }
        }
    }
}
