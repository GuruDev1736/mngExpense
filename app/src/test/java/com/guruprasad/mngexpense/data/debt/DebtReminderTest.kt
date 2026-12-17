package com.guruprasad.mngexpense.data.debt

import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.util.TestText
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class DebtReminderTest {
    init {
        TestText.install()
        Locale.setDefault(Locale.ENGLISH)
    }

    private val today = LocalDate.of(2026, 12, 15)

    @Test fun lentDueToday() {
        val d = Debt(1, "Rahul", DebtDirection.LENT, 500.0, LocalDate.of(2026, 12, 1), today, paid = 200.0)
        assertEquals("Rahul owes you ₹300" to "Due today. Tap to send them a reminder.", DebtReminder.texts(d, today))
    }

    @Test fun borrowedOverdue() {
        val d = Debt(2, "Priya", DebtDirection.BORROWED, 2000.0, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12))
        assertEquals("Pay Priya back ₹2,000" to "Was due on 12 Dec.", DebtReminder.texts(d, today))
    }
}
