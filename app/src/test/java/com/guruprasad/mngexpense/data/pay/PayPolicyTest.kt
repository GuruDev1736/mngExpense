package com.guruprasad.mngexpense.data.pay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PayPolicyTest {
    private val today = LocalDate.of(2026, 12, 20)

    private fun canPay(editing: Boolean = false, foreign: Boolean = false, date: LocalDate = today) =
        PayPolicy.canPay(editing, foreign, date, today)

    @Test fun `new expense today can be paid`() = assertTrue(canPay())
    @Test fun `editing never opens the payment app`() = assertFalse(canPay(editing = true))
    @Test fun `foreign currency can't be paid with UPI`() = assertFalse(canPay(foreign = true))
    @Test fun `an earlier expense is already paid`() = assertFalse(canPay(date = today.minusDays(1)))
}
