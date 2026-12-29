package com.susankhya.kisab.ui

import com.susankhya.kisab.domain.FarmActivityCatalog
import com.susankhya.kisab.domain.FarmActivityTotals
import com.susankhya.kisab.domain.FarmActivityType
import com.susankhya.kisab.domain.FarmState
import com.susankhya.kisab.domain.TradeType
import com.susankhya.kisab.domain.farmActivityBreakdown
import java.time.OffsetDateTime
import java.time.ZoneId

/**
 * Whole-farm totals for one Bikram Sambat year ("season").
 *
 * [grossSalesMinor]/[grossPurchasesMinor] are obligation totals (trade
 * amounts traded in the season); [cashInMinor] is cash transactions income
 * plus payments received within the season, [cashOutMinor] is cash
 * transactions expense plus payments made. Net cash is cash in − cash out.
 */
data class SeasonTotals(
    val grossSalesMinor: Long = 0,
    val grossPurchasesMinor: Long = 0,
    val cashInMinor: Long = 0,
    val cashOutMinor: Long = 0,
) {
    val netCashMinor: Long get() = cashInMinor - cashOutMinor
}

/** Total produced quantity of one product within the season window. */
data class ProductProductionTotal(
    val productId: String,
    val productName: String,
    val unit: com.susankhya.kisab.domain.ProductUnit,
    val customUnitLabel: String,
    val quantity: java.math.BigDecimal,
)

/** One BS year's story: overall totals plus the per-activity breakdown. */
data class SeasonSummary(
    val bsYear: Int,
    val totals: SeasonTotals,
    val byActivity: List<FarmActivityTotals>,
    val byProductProduction: List<ProductProductionTotal> = emptyList(),
)

/**
 * Aggregates this farm's facts whose local date falls in BS [bsYear]
 * (Baisakh 1 to next Baisakh 1, in [zone]), reusing the canonical
 * [farmActivityBreakdown] accounting. Settlements are attributed by their
 * own date (cash moves when paid) to their trade's activity — including
 * settlements in this season for trades made before it, whose trade facts
 * therefore must be looked up in the full farm, not the filtered window.
 *
 * Returns null when the year window lies outside the supported BS range
 * (including the final supported year, whose end has no successor date).
 */
fun FarmState.seasonSummary(bsYear: Int, zone: ZoneId): SeasonSummary? {
    val startDate = BikramSambatCalendar.toGregorian(BikramSambatDate(bsYear, 1, 1)) ?: return null
    val endDate = BikramSambatCalendar.toGregorian(BikramSambatDate(bsYear + 1, 1, 1)) ?: return null
    val start = startDate.atStartOfDay(zone).toOffsetDateTime()
    val end = endDate.atStartOfDay(zone).toOffsetDateTime()
    fun inSeason(occurredAt: OffsetDateTime): Boolean = !occurredAt.isBefore(start) && occurredAt.isBefore(end)

    val base = farmActivityBreakdown(
        transactions.filter { inSeason(it.occurredAt) },
        trades.filter { inSeason(it.occurredAt) },
        emptyList(),
    )

    val tradeById = trades.associateBy { it.id }
    val receivedByActivity = mutableMapOf<FarmActivityType?, Long>()
    val madeByActivity = mutableMapOf<FarmActivityType?, Long>()
    for (settlement in settlements.filter { inSeason(it.occurredAt) }) {
        val trade = tradeById[settlement.tradeId] ?: continue
        val target = if (trade.type == TradeType.SALE) receivedByActivity else madeByActivity
        target[trade.activity] = (target[trade.activity] ?: 0L) + settlement.amountMinor
    }

    val merged = base.map { totals ->
        totals.copy(
            paymentsReceivedMinor = totals.paymentsReceivedMinor + (receivedByActivity[totals.activity] ?: 0L),
            paymentsMadeMinor = totals.paymentsMadeMinor + (madeByActivity[totals.activity] ?: 0L),
        )
    }.toMutableList()
    // Activities whose only in-season facts are settlements (e.g. an older
    // trade paid this season) have no base bucket — add combined ones.
    val baseActivities = merged.map { it.activity }.toSet()
    val settlementOnlyActivities = (receivedByActivity.keys + madeByActivity.keys) - baseActivities
    for (activity in settlementOnlyActivities) {
        merged += FarmActivityTotals(
            activity = activity, incomeMinor = 0, expenseMinor = 0, balanceMinor = 0,
            grossSalesMinor = 0, grossPurchasesMinor = 0,
            paymentsReceivedMinor = receivedByActivity[activity] ?: 0L,
            paymentsMadeMinor = madeByActivity[activity] ?: 0L,
        )
    }

    val ordered = merged.sortedBy { totals ->
        totals.activity?.let { FarmActivityCatalog.displayOrder.indexOf(it) } ?: Int.MAX_VALUE
    }
    val totals = SeasonTotals(
        grossSalesMinor = ordered.sumOf { it.grossSalesMinor },
        grossPurchasesMinor = ordered.sumOf { it.grossPurchasesMinor },
        cashInMinor = ordered.sumOf { it.incomeMinor + it.paymentsReceivedMinor },
        cashOutMinor = ordered.sumOf { it.expenseMinor + it.paymentsMadeMinor },
    )
    // Produced quantities per product in the same window. Recorded units are
    // validated to equal each product's default unit, so a plain fold is
    // unit-safe; every record counts (including multiple OTHER sessions).
    val byProductProduction = productionRecords
        .filter { inSeason(it.occurredAt) }
        .groupBy { it.productId }
        .mapNotNull { (productId, records) ->
            val product = products.firstOrNull { it.id == productId } ?: return@mapNotNull null
            val quantity = records.fold(java.math.BigDecimal.ZERO) { total, record -> total.add(record.quantity) }
            if (quantity <= java.math.BigDecimal.ZERO) {
                null
            } else {
                ProductProductionTotal(productId, product.name, product.defaultUnit, product.customUnitLabel, quantity)
            }
        }
        .sortedBy { it.productName.lowercase() }
    return SeasonSummary(bsYear = bsYear, totals = totals, byActivity = ordered, byProductProduction = byProductProduction)
}
