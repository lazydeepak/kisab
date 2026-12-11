package com.susankhya.kisab.domain

/**
 * The most recent sale rate for a product (optionally for one customer):
 * the rate, when it was charged, and which party paid it. Derived purely
 * from existing Trade/ProductSaleDetail facts — no new storage.
 */
data class LatestSaleRate(
    val rateMinor: Long,
    val occurredAt: java.time.OffsetDateTime,
    val partyId: String?,
)

/** Recent sale context derived from existing Trade and ProductSaleDetail facts. */
object ProductSaleHistory {
    fun recentCustomerIds(farm: FarmState): List<String> =
        farm.trades
            .asSequence()
            .filter { it.type == TradeType.SALE && it.partyId != null }
            .sortedWith(compareByDescending<Trade> { it.occurredAt }.thenByDescending { it.id })
            .mapNotNull { it.partyId }
            .distinct()
            .toList()

    fun recentProductIds(farm: FarmState): List<String> =
        saleDetailsNewestFirst(farm)
            .map { it.detail.productId }
            .distinct()

    fun latestRateForCustomerAndProduct(farm: FarmState, partyId: String, productId: String): Long? =
        latestSaleRateForCustomerAndProduct(farm, partyId, productId)?.rateMinor

    fun latestRateForProduct(farm: FarmState, productId: String): Long? =
        latestSaleRateForProduct(farm, productId)?.rateMinor

    fun latestSaleRateForCustomerAndProduct(farm: FarmState, partyId: String, productId: String): LatestSaleRate? =
        saleDetailsNewestFirst(farm)
            .firstOrNull { it.trade.partyId == partyId && it.detail.productId == productId }
            ?.let { LatestSaleRate(it.detail.rateMinor, it.trade.occurredAt, it.trade.partyId) }

    fun latestSaleRateForProduct(farm: FarmState, productId: String): LatestSaleRate? =
        saleDetailsNewestFirst(farm)
            .firstOrNull { it.detail.productId == productId }
            ?.let { LatestSaleRate(it.detail.rateMinor, it.trade.occurredAt, it.trade.partyId) }

    private fun saleDetailsNewestFirst(farm: FarmState): List<SaleDetailWithTrade> {
        val tradesById = farm.trades
            .filter { it.type == TradeType.SALE }
            .associateBy { it.id }
        return farm.productSaleDetails
            .mapNotNull { detail -> tradesById[detail.tradeId]?.let { SaleDetailWithTrade(it, detail) } }
            .sortedWith(
                compareByDescending<SaleDetailWithTrade> { it.trade.occurredAt }
                    .thenByDescending { it.trade.id }
            )
    }

    private data class SaleDetailWithTrade(
        val trade: Trade,
        val detail: ProductSaleDetail
    )
}
