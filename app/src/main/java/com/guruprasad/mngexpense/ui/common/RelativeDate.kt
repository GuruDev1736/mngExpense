package com.guruprasad.mngexpense.ui.common

import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** "Today", "Tomorrow", "In 5 days", or a date like "Mon, 1 Dec" further out. */
fun relativeDay(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days == 0L -> AppText.get(R.string.day_today)
        days == 1L -> AppText.get(R.string.day_tomorrow)
        days in 2..6 -> AppText.get(R.string.day_in_days, days.toInt())
        date.year == today.year -> date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
        else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
    }
}
