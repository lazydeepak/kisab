package com.susankhya.kisab.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PartyKhataShareTextTest {

    @Test
    fun `header only when there are no entries`() {
        val text = buildPartyKhataShareText(
            title = "Ram Dai — Khata statement",
            subtitle = "Customer",
            balanceLine = "All settled (NPR 0.00)",
            entries = emptyList(),
        )
        assertEquals(
            "Ram Dai — Khata statement\nCustomer\nAll settled (NPR 0.00)",
            text,
        )
    }

    @Test
    fun `entries render in order with balances and optional descriptions`() {
        val text = buildPartyKhataShareText(
            title = "Ram Dai — Khata statement",
            subtitle = "Customer · 9800000000",
            balanceLine = "Outstanding to receive: NPR 300.00",
            entries = listOf(
                KhataShareEntryLine(
                    actionText = "Sold: NPR 500.00",
                    dateText = "1 Jan 2026",
                    balanceText = "Balance: NPR 500.00 to receive",
                    description = "Milk 10 L",
                ),
                KhataShareEntryLine(
                    actionText = "Money received: NPR 200.00",
                    dateText = "2 Jan 2026",
                    balanceText = "Balance: NPR 300.00 to receive",
                ),
            ),
        )
        assertEquals(
            """
            Ram Dai — Khata statement
            Customer · 9800000000
            Outstanding to receive: NPR 300.00

            Sold: NPR 500.00  ·  1 Jan 2026
            Balance: NPR 500.00 to receive
            Milk 10 L

            Money received: NPR 200.00  ·  2 Jan 2026
            Balance: NPR 300.00 to receive
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun `interest lines follow the balance line`() {
        val text = buildPartyKhataShareText(
            title = "Ram Dai — Khata statement",
            subtitle = "Customer",
            balanceLine = "Outstanding to receive: NPR 300.00",
            entries = emptyList(),
            interestLines = listOf("Estimated interest to receive: NPR 12.50"),
        )
        assertEquals(
            "Ram Dai — Khata statement\nCustomer\nOutstanding to receive: NPR 300.00\nEstimated interest to receive: NPR 12.50",
            text,
        )
    }

    @Test
    fun `blank subtitle is omitted`() {
        val text = buildPartyKhataShareText(
            title = "Title",
            subtitle = " ",
            balanceLine = "Balance line",
            entries = emptyList(),
        )
        assertFalse(text.contains("\n\n"))
        assertEquals("Title\nBalance line", text)
    }
}
