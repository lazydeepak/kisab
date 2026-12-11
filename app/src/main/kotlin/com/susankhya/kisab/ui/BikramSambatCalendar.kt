package com.susankhya.kisab.ui

import java.time.LocalDate
import java.util.Locale

/**
 * Bikram Sambat (BS) date value: [year] BS, [month] 1..12 (1 = Baisakh),
 * [day] 1-based within the month.
 */
data class BikramSambatDate(val year: Int, val month: Int, val day: Int)

/**
 * Gregorian <-> Bikram Sambat conversion over the published month-length
 * table for BS 2000-2090 (anchor: BS 2000-01-01 = AD 1943-04-14).
 *
 * Data: ToolWix nepali-calendar-dataset
 * (https://github.com/toolwix/nepali-calendar-dataset, CC BY 4.0),
 * derived from the MIT-licensed nepali-date-converter dataset.
 * The table was cross-checked at import time: BS 2079-2083 month lengths
 * match independently published tables exactly, new-year anchors match
 * (2081 = 2024-04-13, 2082 = 2025-04-14, 2083 = 2026-04-14), and month
 * ranges are continuous across all 91 years. Years after 2083 are
 * projections from the dataset — the official calendar is settled
 * year-by-year, so late-2084+ conversions may shift by a day when the
 * official panchanga is published. Conversions outside BS 2000-2090
 * return null so callers can fall back to Gregorian-only display.
 *
 * Pure calendar math: no Android types, stored data stays Gregorian/UTC.
 */
object BikramSambatCalendar {

    const val MIN_YEAR = 2000
    const val MAX_YEAR = 2090

    private val ANCHOR: LocalDate = LocalDate.of(1943, 4, 14)

    private val MONTH_NAMES_EN = listOf(

        "Baisakh",
        "Jestha",
        "Asar",
        "Shrawan",
        "Bhadra",
        "Aswin",
        "Kartik",
        "Mangsir",
        "Poush",
        "Magh",
        "Falgun",
        "Chaitra",
    )

    private val MONTH_NAMES_NE = listOf(

        "बैशाख",
        "जेठ",
        "असार",
        "श्रावण",
        "भाद्र",
        "आश्विन",
        "कार्तिक",
        "मंसिर",
        "पौष",
        "माघ",
        "फाल्गुण",
        "चैत्र",
    )

    private val MONTH_DAYS: Array<IntArray> = arrayOf(

        // 2000
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2001
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2002
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2003
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2004
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2005
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2006
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2007
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2008
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
        // 2009
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2010
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2011
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2012
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        // 2013
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2014
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2015
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2016
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        // 2017
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2018
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2019
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2020
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2021
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2022
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        // 2023
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2024
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2025
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2026
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2027
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2028
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2029
        intArrayOf(31, 31, 32, 31, 32, 30, 30, 29, 30, 29, 30, 30),
        // 2030
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2031
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2032
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2033
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2034
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2035
        intArrayOf(30, 32, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
        // 2036
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2037
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2038
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2039
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        // 2040
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2041
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2042
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2043
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        // 2044
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2045
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2046
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2047
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2048
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2049
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        // 2050
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2051
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2052
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2053
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        // 2054
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2055
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2056
        intArrayOf(31, 31, 32, 31, 32, 30, 30, 29, 30, 29, 30, 30),
        // 2057
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2058
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2059
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2060
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2061
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2062
        intArrayOf(30, 32, 31, 32, 31, 31, 29, 30, 29, 30, 29, 31),
        // 2063
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2064
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2065
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2066
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
        // 2067
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2068
        intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2069
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2070
        intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        // 2071
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2072
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        // 2073
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2074
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2075
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2076
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        // 2077
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2078
        intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2079
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2080
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        // 2081
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2082
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2083
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2084
        intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        // 2085
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        // 2086
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        // 2087
        intArrayOf(31, 31, 32, 31, 31, 31, 30, 30, 29, 30, 30, 30),
        // 2088
        intArrayOf(30, 31, 32, 32, 30, 31, 30, 30, 29, 30, 30, 30),
        // 2089
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        // 2090
        intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
    )

    /** Length of [month] (1..12) in BS [year], or null outside the supported range. */
    fun monthLength(year: Int, month: Int): Int? {
        if (year !in MIN_YEAR..MAX_YEAR || month !in 1..12) return null
        return MONTH_DAYS[year - MIN_YEAR][month - 1]
    }

    /** Gregorian -> BS, or null outside BS 2000-2090. */
    fun fromGregorian(date: LocalDate): BikramSambatDate? {
        var remaining = date.toEpochDay() - ANCHOR.toEpochDay()
        if (remaining < 0) return null
        var year = MIN_YEAR
        while (true) {
            if (year > MAX_YEAR) return null
            val yearDays = MONTH_DAYS[year - MIN_YEAR].sum()
            if (remaining < yearDays) break
            remaining -= yearDays
            year++
        }
        var month = 1
        while (true) {
            val monthDays = MONTH_DAYS[year - MIN_YEAR][month - 1]
            if (remaining < monthDays) break
            remaining -= monthDays
            month++
        }
        return BikramSambatDate(year, month, remaining.toInt() + 1)
    }

    /** BS -> Gregorian, or null for out-of-range years or invalid day/month. */
    fun toGregorian(bs: BikramSambatDate): LocalDate? {
        val monthDays = monthLength(bs.year, bs.month) ?: return null
        if (bs.day !in 1..monthDays) return null
        var epochDay = ANCHOR.toEpochDay()
        for (y in MIN_YEAR until bs.year) epochDay += MONTH_DAYS[y - MIN_YEAR].sum()
        for (m in 1 until bs.month) epochDay += MONTH_DAYS[bs.year - MIN_YEAR][m - 1]
        epochDay += (bs.day - 1)
        return LocalDate.ofEpochDay(epochDay)
    }

    /** Localized BS label, e.g. "1 Baisakh 2083" / "१ बैशाख २०८३" for Nepali. */
    fun format(bs: BikramSambatDate, locale: Locale): String {
        val nepali = locale.language == "ne"
        val monthName = (if (nepali) MONTH_NAMES_NE else MONTH_NAMES_EN)[bs.month - 1]
        val day = bs.day.toString()
        val year = bs.year.toString()
        return if (nepali) {
            "${toDevanagariDigits(day)} $monthName ${toDevanagariDigits(year)}"
        } else {
            "$day $monthName $year"
        }
    }

    /** Convenience: localized BS label for a Gregorian date, or null outside range. */
    fun formatGregorian(date: LocalDate, locale: Locale): String? =
        fromGregorian(date)?.let { format(it, locale) }

    private fun toDevanagariDigits(value: String): String {
        val devanagariZero = '\u0966'
        return value.map { c -> if (c in '0'..'9') devanagariZero + (c - '0') else c }.joinToString("")
    }
}
