package com.guruprasad.mngexpense.data.review

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPolicyTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 1_000 * day

    private fun ask(days: Int = 7, installedDaysAgo: Int = 10, lastAskedDaysAgo: Int? = null, count: Int = 0) =
        ReviewPolicy.shouldAsk(
            daysWithExpenses = days,
            installedAt = now - installedDaysAgo * day,
            lastAskedAt = lastAskedDaysAgo?.let { now - it * day },
            askCount = count,
            now = now
        )

    @Test fun asksAnActiveUser() = assertTrue(ask())

    @Test fun notBeforeSevenDaysWithExpenses() = assertFalse(ask(days = 6))

    @Test fun notInTheFirstWeek() = assertFalse(ask(days = 7, installedDaysAgo = 6))

    @Test fun notAgainSoon() = assertFalse(ask(lastAskedDaysAgo = 30, count = 1))

    @Test fun againAfterLongBreak() = assertTrue(ask(lastAskedDaysAgo = 121, count = 1))

    @Test fun neverMoreThanThreeTimes() = assertFalse(ask(lastAskedDaysAgo = 400, count = 3))
}
