package com.guruprasad.mngexpense.data.onboarding

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingPolicyTest {
    private fun show(
        done: Boolean = false, started: Boolean = false, hasExpenses: Boolean = false,
        restoreAnswered: Boolean = false, askedNotifications: Boolean = false
    ) = OnboardingPolicy.shouldShow(done, started, hasExpenses, restoreAnswered, askedNotifications)

    @Test fun newInstallSeesIt() = assertTrue(show())

    @Test fun onlyOnce() = assertFalse(show(done = true, started = true))

    @Test fun updatingUserWithExpensesDoesNot() = assertFalse(show(hasExpenses = true))

    @Test fun updatingUserWithoutExpensesDoesNot() {
        assertFalse(show(restoreAnswered = true))
        assertFalse(show(askedNotifications = true))
    }

    /** Closed midway, then an expense added from the tile: still to be finished. */
    @Test fun startedContinues() =
        assertTrue(show(started = true, hasExpenses = true, restoreAnswered = true, askedNotifications = true))
}
