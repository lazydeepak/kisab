package com.susankhya.kisab.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class RecentRatesTextTest {

    @Test
    fun fewerThanTwoEntriesReturnEmpty() {
        assertEquals("", buildRecentRatesText("Recent rates:", emptyList()))
        assertEquals("", buildRecentRatesText("Recent rates:", listOf("NPR 100" to "16 Aug 2026")))
    }

    @Test
    fun joinsEntriesNewestFirstUnderLabel() {
        val text = buildRecentRatesText(
            "Recent rates:",
            listOf(
                "NPR 110" to "15 Aug 2026",
                "NPR 100" to "14 Aug 2026",
                "NPR 90" to "13 Aug 2026"
            )
        )
        assertEquals("Recent rates: NPR 110 · 15 Aug 2026 · NPR 100 · 14 Aug 2026 · NPR 90 · 13 Aug 2026", text)
    }

    @Test
    fun twoEntriesAreShownInOrder() {
        val text = buildRecentRatesText(
            "Recent rates:",
            listOf("NPR 100" to "16 Aug 2026", "NPR 90" to "15 Aug 2026")
        )
        assertEquals("Recent rates: NPR 100 · 16 Aug 2026 · NPR 90 · 15 Aug 2026", text)
    }
}
