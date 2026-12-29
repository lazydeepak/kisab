package com.susankhya.kisab.domain

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductSaleHistoryTest {

    @Test
    fun recentCustomersAndProductsUseNewestSaleFirstWithDeterministicTies() {
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(
                Party("party-a", "A", PartyRole.CUSTOMER),
                Party("party-b", "B", PartyRole.CUSTOMER)
            ),
            products = mutableListOf(
                FarmProduct("product-a", "A", ProductUnit.LITRE),
                FarmProduct("product-b", "B", ProductUnit.KILOGRAM)
            ),
            trades = mutableListOf(
                Trade("trade-a", TradeType.SALE, "party-a", 100, "A", java.time.OffsetDateTime.parse("2026-08-16T08:00:00Z")),
                Trade("trade-b", TradeType.SALE, "party-b", 100, "B", java.time.OffsetDateTime.parse("2026-08-16T09:00:00Z")),
                Trade("trade-c", TradeType.SALE, "party-a", 100, "A later", java.time.OffsetDateTime.parse("2026-08-16T09:00:00Z"))
            ),
            productSaleDetails = mutableListOf(
                ProductSaleDetail("trade-a", "product-a", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 90),
                ProductSaleDetail("trade-b", "product-b", BigDecimal("1"), ProductUnit.KILOGRAM, rateMinor = 120),
                ProductSaleDetail("trade-c", "product-a", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 95)
            )
        )

        assertEquals(listOf("party-a", "party-b"), ProductSaleHistory.recentCustomerIds(farm))
        assertEquals(listOf("product-a", "product-b"), ProductSaleHistory.recentProductIds(farm))
    }

    @Test
    fun customerProductRateWinsAndProductRateIsFallback() {
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(
                Party("ram", "Ram", PartyRole.CUSTOMER),
                Party("sita", "Sita", PartyRole.CUSTOMER)
            ),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE)),
            trades = mutableListOf(
                Trade("old", TradeType.SALE, "ram", 100, "Milk", java.time.OffsetDateTime.parse("2026-08-15T08:00:00Z")),
                Trade("new", TradeType.SALE, "sita", 100, "Milk", java.time.OffsetDateTime.parse("2026-08-16T08:00:00Z"))
            ),
            productSaleDetails = mutableListOf(
                ProductSaleDetail("old", "milk", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 90),
                ProductSaleDetail("new", "milk", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 100)
            )
        )

        assertEquals(90L, ProductSaleHistory.latestRateForCustomerAndProduct(farm, "ram", "milk"))
        assertEquals(100L, ProductSaleHistory.latestRateForProduct(farm, "milk"))
        assertNull(ProductSaleHistory.latestRateForCustomerAndProduct(farm, "ram", "missing"))
        assertNull(ProductSaleHistory.latestRateForCustomerAndProduct(farm, "missing", "milk"))
    }

    @Test
    fun latestSaleRateDetailCarriesRateDateAndParty() {
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(
                Party("ram", "Ram", PartyRole.CUSTOMER),
                Party("sita", "Sita", PartyRole.CUSTOMER)
            ),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE)),
            trades = mutableListOf(
                Trade("old", TradeType.SALE, "ram", 100, "Milk", java.time.OffsetDateTime.parse("2026-08-15T08:00:00Z")),
                Trade("new", TradeType.SALE, "sita", 100, "Milk", java.time.OffsetDateTime.parse("2026-08-16T08:00:00Z"))
            ),
            productSaleDetails = mutableListOf(
                ProductSaleDetail("old", "milk", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 90),
                ProductSaleDetail("new", "milk", BigDecimal("1"), ProductUnit.LITRE, rateMinor = 100)
            )
        )

        val forRam = ProductSaleHistory.latestSaleRateForCustomerAndProduct(farm, "ram", "milk")
        assertEquals(90L, forRam?.rateMinor)
        assertEquals("ram", forRam?.partyId)
        assertEquals(
            java.time.OffsetDateTime.parse("2026-08-15T08:00:00Z"),
            forRam?.occurredAt,
        )

        val forAny = ProductSaleHistory.latestSaleRateForProduct(farm, "milk")
        assertEquals(100L, forAny?.rateMinor)
        assertEquals("sita", forAny?.partyId)
        assertNull(ProductSaleHistory.latestSaleRateForProduct(farm, "missing"))
    }

    @Test
    fun legacyTradeWithoutProductDetailIsIgnored() {
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            trades = mutableListOf(
                Trade("legacy", TradeType.SALE, "ram", 100, "Milk", java.time.OffsetDateTime.parse("2026-08-16T08:00:00Z"))
            ),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE))
        )

        assertEquals(emptyList<String>(), ProductSaleHistory.recentProductIds(farm))
        assertNull(ProductSaleHistory.latestRateForProduct(farm, "milk"))
    }

    private fun sale(id: String, party: String?, product: String, unit: ProductUnit, rate: Long, at: String, label: String = "") =
        Trade(id, TradeType.SALE, party, 100, product, java.time.OffsetDateTime.parse(at)) to
            ProductSaleDetail(id, product, BigDecimal("1"), unit, label, rateMinor = rate)

    @Test
    fun recentRatesForContextPrefersCustomerNewestThreeAndIsolatesProduct() {
        val ramSales = listOf(
            sale("r1", "ram", "milk", ProductUnit.LITRE, 80, "2026-08-12T08:00:00Z"),
            sale("r2", "ram", "milk", ProductUnit.LITRE, 90, "2026-08-13T08:00:00Z"),
            sale("r3", "ram", "milk", ProductUnit.LITRE, 100, "2026-08-14T08:00:00Z"),
            sale("r4", "ram", "milk", ProductUnit.LITRE, 110, "2026-08-15T08:00:00Z")
        )
        val others = listOf(
            sale("s1", "sita", "milk", ProductUnit.LITRE, 999, "2026-08-16T08:00:00Z"),
            sale("r5", "ram", "feed", ProductUnit.KILOGRAM, 555, "2026-08-17T08:00:00Z")
        )
        val pairs = ramSales + others
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(
                Party("ram", "Ram", PartyRole.CUSTOMER),
                Party("sita", "Sita", PartyRole.CUSTOMER)
            ),
            products = mutableListOf(
                FarmProduct("milk", "Milk", ProductUnit.LITRE),
                FarmProduct("feed", "Feed", ProductUnit.KILOGRAM)
            ),
            trades = pairs.map { it.first }.toMutableList(),
            productSaleDetails = pairs.map { it.second }.toMutableList()
        )

        val forRam = ProductSaleHistory.recentSaleRatesForContext(farm, "ram", "milk")
        assertEquals(listOf(110L, 100L, 90L), forRam.map { it.rateMinor })
        assertEquals(listOf("ram", "ram", "ram"), forRam.map { it.partyId })

        assertEquals(listOf(999L), ProductSaleHistory.recentSaleRatesForContext(farm, "sita", "milk").map { it.rateMinor })
        assertEquals(listOf(999L, 110L, 100L), ProductSaleHistory.recentSaleRatesForContext(farm, null, "milk").map { it.rateMinor })
        assertEquals(listOf(555L), ProductSaleHistory.recentSaleRatesForContext(farm, "ram", "feed").map { it.rateMinor })
        assertEquals(emptyList<LatestSaleRate>(), ProductSaleHistory.recentSaleRatesForContext(farm, "ram", "missing"))
    }

    @Test
    fun recentRatesForContextFallsBackToProductWhenCustomerHasNone() {
        val pairs = listOf(
            sale("s1", "sita", "milk", ProductUnit.LITRE, 90, "2026-08-15T08:00:00Z"),
            sale("s2", "sita", "milk", ProductUnit.LITRE, 100, "2026-08-16T08:00:00Z")
        )
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(
                Party("ram", "Ram", PartyRole.CUSTOMER),
                Party("sita", "Sita", PartyRole.CUSTOMER)
            ),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE)),
            trades = pairs.map { it.first }.toMutableList(),
            productSaleDetails = pairs.map { it.second }.toMutableList()
        )

        assertEquals(listOf(100L, 90L), ProductSaleHistory.recentSaleRatesForContext(farm, "ram", "milk").map { it.rateMinor })
    }

    @Test
    fun recentRatesForContextSuppressesMixedUnitsAndCustomLabels() {
        val mixedPairs = listOf(
            sale("m1", "ram", "milk", ProductUnit.LITRE, 100, "2026-08-16T08:00:00Z"),
            sale("m2", "ram", "milk", ProductUnit.KILOGRAM, 90, "2026-08-15T08:00:00Z"),
            sale("m3", "ram", "milk", ProductUnit.LITRE, 80, "2026-08-14T08:00:00Z")
        )
        val mixedFarm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(Party("ram", "Ram", PartyRole.CUSTOMER)),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE)),
            trades = mixedPairs.map { it.first }.toMutableList(),
            productSaleDetails = mixedPairs.map { it.second }.toMutableList()
        )
        assertEquals(emptyList<LatestSaleRate>(), ProductSaleHistory.recentSaleRatesForContext(mixedFarm, "ram", "milk"))

        val labelPairs = listOf(
            sale("h1", "ram", "honey", ProductUnit.CUSTOM, 500, "2026-08-16T08:00:00Z", label = "jar"),
            sale("h2", "ram", "honey", ProductUnit.CUSTOM, 450, "2026-08-15T08:00:00Z", label = "bottle")
        )
        val labelFarm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(Party("ram", "Ram", PartyRole.CUSTOMER)),
            products = mutableListOf(FarmProduct("honey", "Honey", ProductUnit.CUSTOM, "jar")),
            trades = labelPairs.map { it.first }.toMutableList(),
            productSaleDetails = labelPairs.map { it.second }.toMutableList()
        )
        assertEquals(emptyList<LatestSaleRate>(), ProductSaleHistory.recentSaleRatesForContext(labelFarm, "ram", "honey"))
    }

    @Test
    fun recentRatesForContextOrdersDuplicateTimestampsByTradeIdDescending() {
        val pairs = listOf(
            sale("trade-a", "ram", "milk", ProductUnit.LITRE, 90, "2026-08-16T09:00:00Z"),
            sale("trade-b", "ram", "milk", ProductUnit.LITRE, 100, "2026-08-16T09:00:00Z")
        )
        val farm = FarmState(
            id = "farm-1",
            name = "Farm",
            parties = mutableListOf(Party("ram", "Ram", PartyRole.CUSTOMER)),
            products = mutableListOf(FarmProduct("milk", "Milk", ProductUnit.LITRE)),
            trades = pairs.map { it.first }.toMutableList(),
            productSaleDetails = pairs.map { it.second }.toMutableList()
        )

        assertEquals(listOf(100L, 90L), ProductSaleHistory.recentSaleRatesForContext(farm, "ram", "milk").map { it.rateMinor })
    }
}
