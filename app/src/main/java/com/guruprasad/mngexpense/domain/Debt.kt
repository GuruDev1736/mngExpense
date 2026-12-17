package com.guruprasad.mngexpense.domain

import java.time.LocalDate

/** Who owes whom. */
enum class DebtDirection {
    /** I gave money: the other person owes me. */
    LENT,

    /** I took money: I owe the other person. */
    BORROWED;

    companion object {
        fun fromName(name: String?): DebtDirection = entries.firstOrNull { it.name == name } ?: LENT
    }
}

/**
 * Money lent to or borrowed from someone ("Rahul owes me ₹500").
 *
 * Not an expense: lending isn't spending, so debts never show up in totals, charts or budgets.
 * Paid back in one go or in parts ([DebtPayment]); [paid] is the sum of those parts.
 */
data class Debt(
    val id: Long = 0,
    val person: String,
    val direction: DebtDirection,
    /** In the home currency. */
    val amount: Double,
    /** When the money changed hands. */
    val date: LocalDate,
    /** When it should be paid back; a reminder comes that day. */
    val dueDate: LocalDate? = null,
    val note: String = "",
    val paid: Double = 0.0,
    /** The due-date reminder was shown. */
    val reminded: Boolean = false
) {
    val remaining: Double get() = (amount - paid).coerceAtLeast(0.0)

    /** Less than a paisa / cent left. */
    val isSettled: Boolean get() = remaining < SETTLED_BELOW

    fun isOverdue(today: LocalDate): Boolean = !isSettled && dueDate != null && dueDate.isBefore(today)

    /** The due-date reminder should be shown now: due today or earlier, still open, not shown yet. */
    fun reminderDue(today: LocalDate): Boolean =
        !isSettled && !reminded && dueDate != null && !dueDate.isAfter(today)

    companion object {
        const val SETTLED_BELOW = 0.005
    }
}

/** Part (or all) of a [Debt] paid back. */
data class DebtPayment(
    val id: Long = 0,
    val debtId: Long,
    val amount: Double,
    val date: LocalDate
)

/** Open amounts, all people together. */
data class DebtTotals(
    /** Others owe me. */
    val toGet: Double = 0.0,
    /** I owe others. */
    val toPay: Double = 0.0,
    val openCount: Int = 0
) {
    val isEmpty get() = openCount == 0

    companion object {
        fun of(debts: List<Debt>): DebtTotals {
            val open = debts.filterNot { it.isSettled }
            return DebtTotals(
                toGet = open.filter { it.direction == DebtDirection.LENT }.sumOf { it.remaining },
                toPay = open.filter { it.direction == DebtDirection.BORROWED }.sumOf { it.remaining },
                openCount = open.size
            )
        }
    }
}

/** The list order: overdue first, then the nearest due date, then the newest; settled ones last. */
fun List<Debt>.sortedForList(today: LocalDate): List<Debt> = sortedWith(
    compareBy<Debt>(
        { it.isSettled },
        { !it.isOverdue(today) },
        { it.dueDate == null },
        { it.dueDate }
    ).thenByDescending { it.date }.thenByDescending { it.id }
)

/**
 * Checks a payment the user typed against what is still open.
 * @return null when it's fine, else why not
 */
fun paymentProblem(amount: Double?, remaining: Double): PaymentProblem? = when {
    amount == null || amount <= 0 -> PaymentProblem.NOT_POSITIVE
    amount - remaining > Debt.SETTLED_BELOW -> PaymentProblem.MORE_THAN_LEFT
    else -> null
}

enum class PaymentProblem { NOT_POSITIVE, MORE_THAN_LEFT }
