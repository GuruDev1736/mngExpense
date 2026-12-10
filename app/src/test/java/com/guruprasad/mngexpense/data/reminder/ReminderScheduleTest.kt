package com.guruprasad.mngexpense.data.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderScheduleTest {
    private val nine = LocalTime.of(21, 0)

    @Test fun laterTodayWhenTimeIsAhead() = assertEquals(
        LocalDateTime.of(2026, 12, 11, 21, 0),
        ReminderSchedule.nextTrigger(LocalDateTime.of(2026, 12, 11, 8, 30), nine)
    )

    @Test fun tomorrowWhenTimeHasPassed() = assertEquals(
        LocalDateTime.of(2026, 12, 12, 21, 0),
        ReminderSchedule.nextTrigger(LocalDateTime.of(2026, 12, 11, 22, 0), nine)
    )

    @Test fun tomorrowWhenRingingRightNow() = assertEquals(
        LocalDateTime.of(2026, 12, 12, 21, 0),
        ReminderSchedule.nextTrigger(LocalDateTime.of(2026, 12, 11, 21, 0), nine)
    )

    @Test fun acrossMonthAndYearEnd() = assertEquals(
        LocalDateTime.of(2027, 1, 1, 21, 0),
        ReminderSchedule.nextTrigger(LocalDateTime.of(2026, 12, 31, 23, 59), nine)
    )
}
