package com.guruprasad.mngexpense.data.analytics

import com.guruprasad.mngexpense.DebtRoute
import com.guruprasad.mngexpense.ExpenseRoute
import com.guruprasad.mngexpense.RecurringRoute
import com.guruprasad.mngexpense.data.backup.BackupSchedule
import com.guruprasad.mngexpense.ui.navigation.DrawerItem
import com.guruprasad.mngexpense.ui.navigation.TopLevelTab
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AnalyticsTest {
    private val events = mutableListOf<Pair<String, Map<String, String>>>()
    private val screens = mutableListOf<String>()

    @Before fun setUp() {
        Analytics.sink = object : Analytics.Sink {
            override fun event(name: String, details: Map<String, String>) { events += name to details }
            override fun screen(name: String) { screens += name }
        }
    }

    @After fun tearDown() {
        Analytics.sink = null
    }

    /** Firebase silently drops an event whose name breaks its rules. */
    @Test fun `event names are ones Firebase accepts`() {
        AppEvent.entries.forEach { e ->
            assertTrue(e.id, Regex("[a-z][a-z0-9_]{0,39}").matches(e.id))
            assertTrue(e.id, listOf("firebase_", "google_", "ga_").none(e.id::startsWith))
            assertTrue(e.id, e.id !in RESERVED)
        }
    }

    @Test fun `details are sent as plain words`() {
        Analytics.log(AppEvent.BACKUP_SCHEDULE_CHANGED, Detail("schedule", BackupSchedule.WEEKLY), Detail("enabled", true))
        assertEquals(listOf("backup_schedule_changed" to mapOf("schedule" to "weekly", "enabled" to "yes")), events)
    }

    @Test fun `the same screen again, as after a rotation, counts once`() {
        listOf("A", "A", "B", "A").forEach(Analytics::screen)
        assertEquals(listOf("A", "B", "A"), screens)
    }

    @Test fun `every screen in the menu and the bottom bar has its own name`() {
        val names = DrawerItem.entries.map { screenName(it.route) }
        assertEquals(names.size, names.toSet().size)
        (names + TopLevelTab.entries.map { screenName(it.root) }).forEach { assertNotEquals(OTHER_SCREEN, it) }
    }

    @Test fun `adding and editing are different screens, without saying which entry`() {
        assertEquals("Add expense", screenName(ExpenseRoute()))
        assertEquals("Edit expense", screenName(ExpenseRoute(7)))
        assertEquals("Add recurring", screenName(RecurringRoute()))
        assertEquals("Edit recurring", screenName(RecurringRoute(7)))
        assertEquals("Add debt", screenName(DebtRoute()))
        assertEquals("Edit debt", screenName(DebtRoute(7)))
    }

    private companion object {
        /** Collected by Firebase itself; logging one of these is ignored. */
        val RESERVED = setOf(
            "app_clear_data", "app_exception", "app_remove", "app_store_refund", "app_update", "app_upgrade",
            "error", "first_open", "in_app_purchase", "notification_dismiss", "notification_foreground",
            "notification_open", "notification_receive", "os_update", "session_start", "user_engagement"
        )
    }
}
