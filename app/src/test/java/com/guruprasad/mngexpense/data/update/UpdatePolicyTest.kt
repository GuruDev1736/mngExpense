package com.guruprasad.mngexpense.data.update

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdatePolicyTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 100 * day

    private fun decide(
        available: Boolean = true,
        flexible: Boolean = true,
        immediate: Boolean = true,
        staleness: Int? = null,
        priority: Int = 0,
        declinedAt: Long? = null,
        manual: Boolean = false
    ) = UpdatePolicy.decide(available, flexible, immediate, staleness, priority, declinedAt, now, manual)

    @Test fun noUpdate() = assertEquals(UpdateAction.NONE, decide(available = false))

    @Test fun normalUpdateIsFlexible() = assertEquals(UpdateAction.FLEXIBLE, decide(staleness = 2))

    @Test fun ignoredForAWeekBecomesImmediate() {
        assertEquals(UpdateAction.FLEXIBLE, decide(staleness = 6))
        assertEquals(UpdateAction.IMMEDIATE, decide(staleness = 7))
    }

    @Test fun highPriorityIsImmediate() {
        assertEquals(UpdateAction.FLEXIBLE, decide(priority = 3))
        assertEquals(UpdateAction.IMMEDIATE, decide(priority = 4))
    }

    @Test fun urgentFallsBackToFlexibleIfImmediateNotAllowed() =
        assertEquals(UpdateAction.FLEXIBLE, decide(priority = 5, immediate = false))

    @Test fun noThanksIsRespectedForThreeDays() {
        assertEquals(UpdateAction.NONE, decide(declinedAt = now - 2 * day))
        assertEquals(UpdateAction.FLEXIBLE, decide(declinedAt = now - 3 * day))
    }

    @Test fun checkByHandIgnoresNoThanks() =
        assertEquals(UpdateAction.FLEXIBLE, decide(declinedAt = now - day, manual = true))

    @Test fun urgentIgnoresNoThanks() =
        assertEquals(UpdateAction.IMMEDIATE, decide(declinedAt = now - day, staleness = 10))
}
