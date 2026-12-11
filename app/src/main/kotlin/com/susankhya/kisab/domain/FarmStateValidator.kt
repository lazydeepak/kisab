package com.susankhya.kisab.domain

import java.math.BigDecimal
import java.time.format.DateTimeFormatter

object FarmStateValidator {
    private val DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    private val CURRENCY_CODE_PATTERN = Regex("^[A-Z]{3}$")
    private val PHOTO_REF_PATTERN = Regex("^[A-Za-z0-9._-]+\\.jpg$")

    fun validateTransaction(transaction: FarmTransaction) {
        require(transaction.id.isNotBlank()) { "Transaction id is required" }
        require(transaction.description.isNotBlank()) { "Transaction description is required" }
        require(transaction.amountMinor > 0) { "Transaction amount must be positive" }
        require(transaction.category.type == transaction.type) { "Transaction category is invalid for the selected type" }
        require(transaction.occurredAt.format(DATE_TIME_FORMATTER).isNotBlank()) { "Transaction date/time is required" }
    }

    fun validateFarm(farm: FarmState) {
        require(farm.id.isNotBlank()) { "Farm id is required" }
        require(farm.name.isNotBlank()) { "Farm name is required" }
        require(farm.currencyCode.matches(CURRENCY_CODE_PATTERN)) { "Farm currency must be a 3-letter ISO code" }
        farm.entries.forEach { entry ->
            require(entry.label.isNotBlank()) { "Entry label is required" }
            require(entry.quantity > 0) { "Entry quantity must be positive" }
        }
        farm.transactions.forEach(::validateTransaction)
        val transactionIds = farm.transactions.map { it.id }
        require(transactionIds.size == transactionIds.toSet().size) { "Transaction IDs must be unique" }
        farm.parties.forEach(::validateParty)
        val partyIds = farm.parties.map { it.id }
        require(partyIds.size == partyIds.toSet().size) { "Party IDs must be unique" }
        // Trades validate against the resulting farm (which includes its settled
        // amounts as derived state), then settlements validate the monetary facts.
        farm.trades.forEach { validateTrade(farm, it) }
        val tradeIds = farm.trades.map { it.id }
        require(tradeIds.size == tradeIds.toSet().size) { "Trade IDs must be unique" }
        farm.settlements.forEach { validateSettlement(farm, it) }
        val settlementIds = farm.settlements.map { it.id }
        require(settlementIds.size == settlementIds.toSet().size) { "Settlement IDs must be unique" }
        farm.products.forEach(::validateProduct)
        val productIds = farm.products.map { it.id }
        require(productIds.size == productIds.toSet().size) { "Product IDs must be unique" }
        farm.productSaleDetails.forEach { validateProductSaleDetail(farm, it) }
        val detailTradeIds = farm.productSaleDetails.map { it.tradeId }
        require(detailTradeIds.size == detailTradeIds.toSet().size) {
            "Product sale details must be unique per trade"
        }
        farm.supplies.forEach(::validateSupply)
        val supplyIds = farm.supplies.map { it.id }
        require(supplyIds.size == supplyIds.toSet().size) { "Supply IDs must be unique" }
        farm.supplyPurchaseDetails.forEach { validateSupplyPurchaseDetail(farm, it) }
        val purchaseSourceIds = farm.supplyPurchaseDetails.map { detail ->
            detail.transactionId?.let { "transaction:$it" } ?: "trade:${detail.purchaseTradeId}"
        }
        require(purchaseSourceIds.size == purchaseSourceIds.toSet().size) {
            "Supply purchase details must be unique per source"
        }
        farm.supplyUsages.forEach { usage ->
            require(farm.supplies.any { it.id == usage.supplyId }) { "Supply usage supply not found: ${usage.supplyId}" }
            val supply = farm.supplies.first { it.id == usage.supplyId }
            require(supply.unit == usage.unit) { "Supply usage unit does not match" }
        }
        val usageIds = farm.supplyUsages.map { it.id }
        require(usageIds.size == usageIds.toSet().size) { "Supply usage IDs must be unique" }
        farm.supplies.forEach { supply ->
            require(farm.supplyQuantityAvailable(supply.id) >= BigDecimal.ZERO) {
                "Supply stock cannot be negative: ${supply.id}"
            }
        }
        farm.productionRecords.forEach { record ->
            require(farm.products.any { it.id == record.productId }) {
                "Production product not found: ${record.productId}"
            }
            require(farm.products.first { it.id == record.productId }.defaultUnit == record.unit) {
                "Production unit does not match product"
            }
        }
        val productionIds = farm.productionRecords.map { it.id }
        require(productionIds.size == productionIds.toSet().size) { "Production IDs must be unique" }
        farm.productionAllocations.forEach { allocation ->
            require(farm.products.any { it.id == allocation.productId }) {
                "Allocation product not found: ${allocation.productId}"
            }
            require(farm.products.first { it.id == allocation.productId }.defaultUnit == allocation.unit) {
                "Allocation unit does not match product"
            }
        }
        val allocationIds = farm.productionAllocations.map { it.id }
        require(allocationIds.size == allocationIds.toSet().size) { "Allocation IDs must be unique" }
        require(farm.activities.size == farm.activities.toSet().size) { "Farm activities must be unique" }
        require(farm.disabledActivities.size == farm.disabledActivities.toSet().size) {
            "Disabled farm activities must be unique"
        }
        val activitySet = farm.activities.toSet()
        require(farm.disabledActivities.none { it in activitySet }) {
            "An activity cannot be enabled and disabled at the same time"
        }
    }

    fun validateParty(party: Party) {
        require(party.id.isNotBlank()) { "Party id is required" }
        require(party.name.isNotBlank()) { "Party name is required" }
    }

    fun validateTrade(farm: FarmState, trade: Trade) {
        require(trade.id.isNotBlank()) { "Trade id is required" }
        require(trade.totalMinor > 0) { "Trade total must be positive" }
        require(trade.interestAnnualRateBps in 0..TradeDraft.MAX_INTEREST_BPS) {
            "Interest rate must be between 0 and 100 percent"
        }
        require(trade.photoRef == null || PHOTO_REF_PATTERN.matches(trade.photoRef)) {
            "Trade photo reference is invalid"
        }
        require(trade.occurredAt.format(DATE_TIME_FORMATTER).isNotBlank()) { "Trade date/time is required" }
        val paidMinor = farm.settlements.paidMinorFor(trade.id)
        require(paidMinor <= trade.totalMinor) { "Trade total cannot be less than the settled amount" }
        if (paidMinor < trade.totalMinor) {
            require(!trade.partyId.isNullOrBlank()) { "Partially paid or unpaid trades require a party" }
        }
        val party = trade.partyId?.let { id -> farm.parties.firstOrNull { it.id == id } }
        if (trade.partyId != null) {
            requireNotNull(party) { "Trade party not found: ${trade.partyId}" }
        }
        party?.let {
            require(it.role.compatibleWith(trade.type)) {
                "Trade party role is incompatible with the trade type"
            }
        }
    }

    fun validateSettlement(farm: FarmState, settlement: Settlement) {
        require(settlement.id.isNotBlank()) { "Settlement id is required" }
        require(settlement.amountMinor > 0) { "Settlement amount must be positive" }
        require(settlement.tradeId.isNotBlank()) { "Settlement trade id is required" }
        val trade = farm.trades.firstOrNull { it.id == settlement.tradeId }
        requireNotNull(trade) { "Settlement trade not found: ${settlement.tradeId}" }
        require(settlement.occurredAt.format(DATE_TIME_FORMATTER).isNotBlank()) { "Settlement date/time is required" }
        val paidMinor = farm.settlements.paidMinorFor(settlement.tradeId)
        require(paidMinor <= trade.totalMinor) { "Settlement amount cannot exceed the remaining balance" }
    }

    fun validateProduct(product: FarmProduct) {
        require(product.id.isNotBlank()) { "Product id is required" }
        require(product.name.isNotBlank()) { "Product name is required" }
        if (product.defaultUnit == ProductUnit.CUSTOM) {
            require(product.customUnitLabel.isNotBlank()) { "Custom unit label is required" }
        }
    }

    fun validateProductSaleDetail(farm: FarmState, detail: ProductSaleDetail) {
        val trade = farm.trades.firstOrNull { it.id == detail.tradeId }
            ?: throw IllegalArgumentException("Product sale detail trade not found: ${detail.tradeId}")
        require(trade.type == TradeType.SALE) { "Product sale detail trade must be a sale" }
        require(farm.products.any { it.id == detail.productId }) {
            "Product sale detail product not found: ${detail.productId}"
        }
        require(detail.totalMinor() == trade.totalMinor) {
            "Product sale detail total does not match the trade"
        }
    }

    fun validateSupply(supply: FarmSupply) {
        require(supply.id.isNotBlank()) { "Supply id is required" }
        require(supply.name.isNotBlank()) { "Supply name is required" }
        if (supply.unit == ProductUnit.CUSTOM) require(supply.customUnitLabel.isNotBlank()) { "Custom unit label is required" }
    }

    fun validateSupplyPurchaseDetail(farm: FarmState, detail: SupplyPurchaseDetail) {
        if (detail.transactionId != null) {
            val transaction = farm.transactions.firstOrNull { it.id == detail.transactionId }
                ?: throw IllegalArgumentException("Supply purchase transaction not found: ${detail.transactionId}")
            require(transaction.type == TransactionType.EXPENSE) { "Supply purchase must link to an expense" }
        } else {
            val trade = farm.trades.firstOrNull { it.id == detail.purchaseTradeId }
                ?: throw IllegalArgumentException("Supply purchase trade not found: ${detail.purchaseTradeId}")
            require(trade.type == TradeType.PURCHASE) { "Supply purchase must link to a purchase" }
        }
        val supply = farm.supplies.firstOrNull { it.id == detail.supplyId }
            ?: throw IllegalArgumentException("Supply purchase supply not found: ${detail.supplyId}")
        require(supply.unit == detail.unit) { "Supply purchase unit does not match" }
    }
}
