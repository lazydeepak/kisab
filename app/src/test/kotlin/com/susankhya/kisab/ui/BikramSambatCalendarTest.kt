package com.susankhya.kisab.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class BikramSambatCalendarTest {

    @Test
    fun `anchor and new year dates`() {
        assertEquals(BikramSambatDate(2000, 1, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(1943, 4, 14)))
        assertEquals(BikramSambatDate(2081, 1, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(2024, 4, 13)))
        assertEquals(BikramSambatDate(2082, 1, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(2025, 4, 14)))
        assertEquals(BikramSambatDate(2083, 1, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(2026, 4, 14)))
        assertEquals(LocalDate.of(2024, 4, 13), BikramSambatCalendar.toGregorian(BikramSambatDate(2081, 1, 1)))
    }

    @Test
    fun `known reference dates`() {
        // Constitution Day: 3 Asoj 2072 BS = 20 Sep 2015 AD.
        assertEquals(BikramSambatDate(2072, 6, 3), BikramSambatCalendar.fromGregorian(LocalDate.of(2015, 9, 20)))
        // 2083 month starts: Jestha 1 = 15 May 2026, Kartik 1 = 18 Oct 2026.
        assertEquals(BikramSambatDate(2083, 2, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(2026, 5, 15)))
        assertEquals(BikramSambatDate(2083, 7, 1), BikramSambatCalendar.fromGregorian(LocalDate.of(2026, 10, 18)))
        // 12 Dec 2026 = 26 Mangsir 2083 (Mangsir 1 = 17 Nov 2026, 29 days).
        assertEquals(BikramSambatDate(2083, 8, 26), BikramSambatCalendar.fromGregorian(LocalDate.of(2026, 12, 12)))
        // Last day of BS 2083 (366-day year 2081 ends 2025-04-13; 2083 ends 2027-04-13).
        assertEquals(BikramSambatDate(2083, 12, 30), BikramSambatCalendar.fromGregorian(LocalDate.of(2027, 4, 13)))
        assertEquals(BikramSambatDate(2081, 12, 31), BikramSambatCalendar.fromGregorian(LocalDate.of(2025, 4, 13)))
    }

    @Test
    fun `month lengths for recent years`() {
        assertEquals(32, BikramSambatCalendar.monthLength(2083, 3))
        assertEquals(29, BikramSambatCalendar.monthLength(2083, 8))
        assertEquals(32, BikramSambatCalendar.monthLength(2081, 2))
        assertEquals(31, BikramSambatCalendar.monthLength(2081, 12))
        assertEquals(366, (1..12).sumOf { BikramSambatCalendar.monthLength(2081, it)!! })
        assertEquals(365, (1..12).sumOf { BikramSambatCalendar.monthLength(2083, it)!! })
    }

    @Test
    fun `round trip across the supported range`() {
        var date = LocalDate.of(1943, 4, 14)
        val end = LocalDate.of(2034, 4, 13)
        while (!date.isAfter(end)) {
            val bs = BikramSambatCalendar.fromGregorian(date)
            assertEquals("fromGregorian($date)", true, bs != null)
            assertEquals("round trip $date -> $bs", date, BikramSambatCalendar.toGregorian(bs!!))
            date = date.plusDays(37)
        }
        assertEquals(BikramSambatDate(2090, 12, 30), BikramSambatCalendar.fromGregorian(end))
    }

    @Test
    fun `out of range and invalid dates return null`() {
        assertNull(BikramSambatCalendar.fromGregorian(LocalDate.of(1943, 4, 13)))
        assertNull(BikramSambatCalendar.fromGregorian(LocalDate.of(2034, 4, 14)))
        assertNull(BikramSambatCalendar.toGregorian(BikramSambatDate(2091, 1, 1)))
        assertNull(BikramSambatCalendar.toGregorian(BikramSambatDate(1999, 12, 30)))
        assertNull(BikramSambatCalendar.toGregorian(BikramSambatDate(2083, 2, 32)))
        assertNull(BikramSambatCalendar.toGregorian(BikramSambatDate(2083, 13, 1)))
        assertNull(BikramSambatCalendar.toGregorian(BikramSambatDate(2083, 1, 0)))
        assertNull(BikramSambatCalendar.monthLength(2083, 13))
    }

    @Test
    fun `formatting in English and Nepali`() {
        assertEquals(
            "1 Baisakh 2083",
            BikramSambatCalendar.format(BikramSambatDate(2083, 1, 1), Locale.ENGLISH),
        )
        assertEquals(
            "१ बैशाख २०८३",
            BikramSambatCalendar.format(BikramSambatDate(2083, 1, 1), Locale.forLanguageTag("ne")),
        )
        assertEquals(
            "२६ मंसिर २०८३",
            BikramSambatCalendar.formatGregorian(LocalDate.of(2026, 12, 12), Locale.forLanguageTag("ne")),
        )
        assertEquals(
            "26 Mangsir 2083",
            BikramSambatCalendar.formatGregorian(LocalDate.of(2026, 12, 12), Locale.ENGLISH),
        )
    }
}
