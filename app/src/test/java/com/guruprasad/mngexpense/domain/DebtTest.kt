package com.guruprasad.mngexpense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DebtTest {
    private val today = LocalDate.of(2026, 12, 15)
    private fun debt(
        id: Long = 1, direction: DebtDirection = DebtDirection.LENT, amount: Double = 500.0,
        paid: Double = 0.0, due: LocalDate? = null, date: LocalDate = LocalDate.of(2026, 12, 1),
        reminded: Boolean = false
    ) = Debt(id, "Rahul", direction, amount, date, due, paid = paid, reminded = reminded)

    @Test fun remainingAndSettled() {
        assertEquals(300.0, debt(paid = 200.0).remaining, 0.0)
        assertFalse(debt(paid = 200.0).isSettled)
        assertTrue(debt(paid = 500.0).isSettled)
        assertTrue(debt(amount = 100.10, paid = 100.10).isSettled) // no "₹0.00 left" from rounding
        assertEquals(0.0, debt(paid = 600.0).remaining, 0.0)
    }

    @Test fun overdueOnlyWhenOpenAndPastDue() {
        assertTrue(debt(due = today.minusDays(1)).isOverdue(today))
        assertFalse(debt(due = today).isOverdue(today)) // due today is not late yet
        assertFalse(debt(due = today.minusDays(1), paid = 500.0).isOverdue(today))
        assertFalse(debt().isOverdue(today))
    }

    @Test fun reminderOnTheDueDateOrLaterOnce() {
        assertTrue(debt(due = today).reminderDue(today))
        assertTrue(debt(due = today.minusDays(3)).reminderDue(today)) // phone was off that day
        assertFalse(debt(due = today.plusDays(1)).reminderDue(today))
        assertFalse(debt(due = today, reminded = true).reminderDue(today))
        assertFalse(debt(due = today, paid = 500.0).reminderDue(today))
        assertFalse(debt().reminderDue(today))
    }

    @Test fun totalsCountOnlyWhatIsOpen() {
        val totals = DebtTotals.of(
            listOf(
                debt(1, DebtDirection.LENT, 500.0, paid = 200.0),
                debt(2, DebtDirection.LENT, 1000.0, paid = 1000.0), // settled
                debt(3, DebtDirection.BORROWED, 2000.0)
            )
        )
        assertEquals(300.0, totals.toGet, 0.0)
        assertEquals(2000.0, totals.toPay, 0.0)
        assertEquals(2, totals.openCount)
        assertTrue(DebtTotals.of(emptyList()).isEmpty)
    }

    @Test fun listOrder() {
        val settled = debt(1, paid = 500.0, due = today.minusDays(9))
        val noDue = debt(2)
        val dueSoon = debt(3, due = today.plusDays(2))
        val dueLater = debt(4, due = today.plusDays(9))
        val overdue = debt(5, due = today.minusDays(1))
        val sorted = listOf(settled, noDue, dueLater, dueSoon, overdue).sortedForList(today)
        assertEquals(listOf(5L, 3L, 4L, 2L, 1L), sorted.map { it.id })
    }

    @Test fun paymentChecks() {
        assertNull(paymentProblem(300.0, 300.0))
        assertNull(paymentProblem(100.0, 300.0))
        assertEquals(PaymentProblem.MORE_THAN_LEFT, paymentProblem(301.0, 300.0))
        assertEquals(PaymentProblem.NOT_POSITIVE, paymentProblem(0.0, 300.0))
        assertEquals(PaymentProblem.NOT_POSITIVE, paymentProblem(null, 300.0))
    }
}
