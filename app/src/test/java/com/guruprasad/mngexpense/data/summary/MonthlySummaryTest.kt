package com.guruprasad.mngexpense.data.summary

import com.guruprasad.mngexpense.util.TestText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class MonthlySummaryTest {
    init {
        TestText.install()
        Locale.setDefault(Locale.ENGLISH)
    }

    private val nov = YearMonth.of(2026, 11)

    @Test fun dueOnTheFirstForLastMonth() =
        assertEquals(nov, MonthlySummary.due(LocalDate.of(2026, 12, 1), lastDone = YearMonth.of(2026, 10)))

    @Test fun catchesUpLaterInTheMonth() =
        assertEquals(nov, MonthlySummary.due(LocalDate.of(2026, 12, 9), lastDone = YearMonth.of(2026, 10)))

    @Test fun notTwiceForTheSameMonth() =
        assertNull(MonthlySummary.due(LocalDate.of(2026, 12, 2), lastDone = nov))

    @Test fun nothingOnTheFirstRun() =
        assertNull(MonthlySummary.due(LocalDate.of(2026, 12, 1), lastDone = null))

    @Test fun percentChange() {
        assertEquals(-12, MonthlySummary.percentChange(17_600.0, 20_000.0))
        assertEquals(25, MonthlySummary.percentChange(25_000.0, 20_000.0))
        assertNull(MonthlySummary.percentChange(5_000.0, 0.0))
    }

    @Test fun textLessThanBefore() {
        val (title, text) = MonthlySummary.texts(MonthTotals(nov, 18_400.0, 20_909.0, "Food", 6_200.0))
        assertEquals("November: you spent ₹18,400", title)
        assertEquals("12% less than October · most on Food (₹6,200)", text)
    }

    @Test fun textMoreThanBefore() {
        val (_, text) = MonthlySummary.texts(MonthTotals(nov, 25_000.0, 20_000.0, "Bills", 9_000.0))
        assertEquals("25% more than October · most on Bills (₹9,000)", text)
    }

    @Test fun textAboutTheSame() {
        val (_, text) = MonthlySummary.texts(MonthTotals(nov, 20_050.0, 20_000.0, null, 0.0))
        assertEquals("About the same as October", text)
    }

    @Test fun textWithoutAnEarlierMonth() {
        val (_, text) = MonthlySummary.texts(MonthTotals(nov, 3_000.0, 0.0, "Food", 3_000.0))
        assertEquals("Most on Food (₹3,000)", text)
    }
}
