package com.susankhya.kisab.ui

import com.susankhya.kisab.domain.FarmActivityType
import com.susankhya.kisab.domain.FarmState
import com.susankhya.kisab.domain.FarmProduct
import com.susankhya.kisab.domain.FarmTransaction
import com.susankhya.kisab.domain.ProductionRecord
import com.susankhya.kisab.domain.ProductionSession
import com.susankhya.kisab.domain.ProductUnit
import com.susankhya.kisab.domain.Settlement
import com.susankhya.kisab.domain.Trade
import com.susankhya.kisab.domain.TradeType
import com.susankhya.kisab.domain.TransactionCategory
import com.susankhya.kisab.domain.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.OffsetDateTime
import java.time.ZoneId

class SeasonSummaryTest {

    private val zone: ZoneId = ZoneId.of("Asia/Kathmandu")

    private fun at(iso: String): OffsetDateTime = OffsetDateTime.parse(iso)

    private fun farm(): FarmState = FarmState(
        id = "farm-1",
        name = "Demo Farm",
        trades = mutableListOf(
            // 13 Apr 2026 local = last day of BS 2082 -> excluded from 2083.
            Trade(
                id = "t-old", type = TradeType.SALE, partyId = "ram", totalMinor = 5000,
                description = "Milk", occurredAt = at("2026-04-13T00:00:00Z"),
                activity = FarmActivityType.CATTLE_BUFFALO_DAIRY,
            ),
            // 14 Apr 2026 local = 1 Baisakh 2083 -> included.
            Trade(
                id = "t-new", type = TradeType.SALE, partyId = "ram", totalMinor = 10000,
                description = "Milk", occurredAt = at("2026-04-14T00:00:00Z"),
                activity = FarmActivityType.CATTLE_BUFFALO_DAIRY,
            ),
            Trade(
                id = "t-buy", type = TradeType.PURCHASE, partyId = "shop", totalMinor = 4000,
                description = "Feed", occurredAt = at("2026-06-01T00:00:00Z"),
                activity = FarmActivityType.CATTLE_BUFFALO_DAIRY,
            ),
        ),
        settlements = mutableListOf(
            // Settlement for the pre-season trade, received inside 2083: counts as 2083 cash in.
            Settlement(
                id = "s-old", tradeId = "t-old", amountMinor = 3000,
                occurredAt = at("2026-06-01T00:00:00Z"), note = "",
            ),
            Settlement(
                id = "s-new", tradeId = "t-new", amountMinor = 4000,
                occurredAt = at("2026-05-01T00:00:00Z"), note = "",
            ),
        ),
        transactions = mutableListOf(
            FarmTransaction(
                id = "tx-in", type = TransactionType.INCOME, category = TransactionCategory.OTHER_INCOME,
                amountMinor = 2000, description = "Grant", occurredAt = at("2026-05-01T00:00:00Z"),
                activity = FarmActivityType.CATTLE_BUFFALO_DAIRY,
            ),
            FarmTransaction(
                id = "tx-out", type = TransactionType.EXPENSE, category = TransactionCategory.OTHER_EXPENSE,
                amountMinor = 500, description = "Misc", occurredAt = at("2026-05-02T00:00:00Z"),
            ),
        ),
    )

    @Test
    fun bs2083WindowTotalsAndAttribution() {
        val summary = farm().seasonSummary(2083, zone)!!

        assertEquals(2083, summary.bsYear)
        assertEquals(10000, summary.totals.grossSalesMinor)
        assertEquals(4000, summary.totals.grossPurchasesMinor)
        // Cash in: 2000 income tx + 3000 (old trade settled in season) + 4000.
        assertEquals(9000, summary.totals.cashInMinor)
        assertEquals(500, summary.totals.cashOutMinor)
        assertEquals(8500, summary.totals.netCashMinor)

        val dairy = summary.byActivity.single { it.activity == FarmActivityType.CATTLE_BUFFALO_DAIRY }
        assertEquals(2000, dairy.incomeMinor)
        assertEquals(10000, dairy.grossSalesMinor)
        assertEquals(4000, dairy.grossPurchasesMinor)
        assertEquals(7000, dairy.paymentsReceivedMinor)

        val general = summary.byActivity.single { it.activity == null }
        assertEquals(500, general.expenseMinor)
    }

    @Test
    fun bs2082IncludesTheApril13SaleAndNoSeasonCash() {
        val summary = farm().seasonSummary(2082, zone)!!
        assertEquals(5000, summary.totals.grossSalesMinor)
        assertEquals(0, summary.totals.cashInMinor)
        assertEquals(0, summary.totals.cashOutMinor)
    }

    @Test
    fun emptyFarmAndOutOfRangeYears() {
        val empty = FarmState(id = "f", name = "Empty").seasonSummary(2083, zone)!!
        assertEquals(0, empty.totals.netCashMinor)
        assertTrue(empty.byActivity.isEmpty())

        assertNull(farm().seasonSummary(2090, zone))
        assertNull(farm().seasonSummary(2091, zone))
        assertNull(farm().seasonSummary(1999, zone))
    }

    @Test
    fun shareTextShape() {
        val withActivities = buildSeasonShareText(
            title = "Demo Farm — 2083 BS season",
            soldLine = "Sales: NPR 100.00",
            boughtLine = "Purchases: NPR 40.00",
            cashInLine = "Cash in: NPR 90.00",
            cashOutLine = "Cash out: NPR 5.00",
            netCashLine = "Net cash: NPR 85.00",
            activityLines = listOf("Cattle/Buffalo/Dairy: Sold NPR 100.00 · Bought NPR 40.00 · Net cash NPR 90.00"),
        )
        assertEquals(
            "Demo Farm — 2083 BS season\n\nSales: NPR 100.00\nPurchases: NPR 40.00\nCash in: NPR 90.00\nCash out: NPR 5.00\nNet cash: NPR 85.00\n\nCattle/Buffalo/Dairy: Sold NPR 100.00 · Bought NPR 40.00 · Net cash NPR 90.00",
            withActivities,
        )

        val withoutActivities = buildSeasonShareText(
            title = "T", soldLine = "S", boughtLine = "B",
            cashInLine = "CI", cashOutLine = "CO", netCashLine = "N",
            activityLines = emptyList(),
        )
        assertEquals("T\n\nS\nB\nCI\nCO\nN", withoutActivities)

        val withProduction = buildSeasonShareText(
            title = "T", soldLine = "S", boughtLine = "B",
            cashInLine = "CI", cashOutLine = "CO", netCashLine = "N",
            activityLines = listOf("A1"),
            productionLines = listOf("Produced — Milk: 17.5 L / litre", "Produced — Feed: 7 kg / kilogram"),
        )
        assertEquals("T\n\nS\nB\nCI\nCO\nN\n\nA1\n\nProduced — Milk: 17.5 L / litre\nProduced — Feed: 7 kg / kilogram", withProduction)

        val productionOnlyText = buildSeasonShareText(
            title = "T", soldLine = "S", boughtLine = "B",
            cashInLine = "CI", cashOutLine = "CO", netCashLine = "N",
            activityLines = emptyList(),
            productionLines = listOf("P1"),
        )
        assertEquals("T\n\nS\nB\nCI\nCO\nN\n\nP1", productionOnlyText)
    }

    @Test
    fun productionTotalsFoldAllInSeasonRecordsPerProduct() {
        val farm = FarmState(
            id = "farm-1",
            name = "Demo Farm",
            products = mutableListOf(
                FarmProduct("milk", "Milk", ProductUnit.LITRE),
                FarmProduct("feed", "Feed", ProductUnit.KILOGRAM),
                FarmProduct("honey", "Honey", ProductUnit.LITRE),
            ),
            productionRecords = mutableListOf(
                // 13 Apr 2026 local = last day of BS 2082 -> excluded from 2083.
                ProductionRecord("p-old", "milk", java.math.BigDecimal("99"), ProductUnit.LITRE, at("2026-04-13T00:00:00Z")),
                ProductionRecord("p1", "milk", java.math.BigDecimal("10"), ProductUnit.LITRE, at("2026-05-01T02:00:00Z"), ProductionSession.MORNING),
                // Multiple OTHER records on one day all fold into the total.
                ProductionRecord("p2", "milk", java.math.BigDecimal("5"), ProductUnit.LITRE, at("2026-05-01T03:00:00Z"), ProductionSession.OTHER),
                ProductionRecord("p3", "milk", java.math.BigDecimal("2.5"), ProductUnit.LITRE, at("2026-05-01T04:00:00Z"), ProductionSession.OTHER),
                ProductionRecord("p4", "feed", java.math.BigDecimal("7"), ProductUnit.KILOGRAM, at("2026-06-01T02:00:00Z")),
            ),
        )

        val summary2083 = farm.seasonSummary(2083, zone)!!
        assertEquals(listOf("Feed", "Milk"), summary2083.byProductProduction.map { it.productName })
        assertEquals(java.math.BigDecimal("7"), summary2083.byProductProduction.single { it.productId == "feed" }.quantity)
        assertEquals(java.math.BigDecimal("17.5"), summary2083.byProductProduction.single { it.productId == "milk" }.quantity)
        assertEquals(ProductUnit.LITRE, summary2083.byProductProduction.single { it.productId == "milk" }.unit)
        // Production-only season: all money totals zero, production present.
        assertEquals(0, summary2083.totals.grossSalesMinor)
        assertEquals(0, summary2083.totals.netCashMinor)

        val summary2082 = farm.seasonSummary(2082, zone)!!
        assertEquals(
            listOf("Milk"),
            summary2082.byProductProduction.map { it.productName },
        )
        assertEquals(java.math.BigDecimal("99"), summary2082.byProductProduction.single().quantity)

        val empty = FarmState(id = "f", name = "Empty").seasonSummary(2083, zone)!!
        assertTrue(empty.byProductProduction.isEmpty())
    }
}
