package com.orangejumbo.bazaarilla.rider.ui

import com.orangejumbo.bazaarilla.rider.model.RiderFinancialStatement
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

internal val internalSettlementLabels = linkedMapOf(
    "PENDING" to "Pending internal approval", "APPROVED" to "Approved internally",
    "PROCESSING" to "Processing internally", "PAID" to "Marked paid in Bazaarilla",
    "FAILED" to "Failed / requiring review", "REVERSED" to "Reversed",
)
internal fun statementMoney(amount: BigDecimal, currencyCode: String): String = try {
    val currency = Currency.getInstance(currencyCode)
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        this.currency = currency
        minimumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
        maximumFractionDigits = maxOf(minimumFractionDigits, amount.scale().coerceAtMost(4))
    }.format(amount)
} catch (_: IllegalArgumentException) { "${amount.toPlainString()} (currency unqualified)" }

/** Presentation only: all monetary allocation and aggregation remains on the Backend. */
internal fun financialStatementLines(statement: RiderFinancialStatement?): List<String> = buildList {
    if (statement == null) { add("Financial statement unavailable. Legacy gross totals are not a verified net balance."); return@buildList }
    add("${statement.period}: ${statement.fromInclusive} to ${statement.toExclusive} (Asia/Kolkata; end exclusive)")
    if (statement.currencies.isEmpty()) add("No reconciled delivery entries for this period.")
    statement.currencies.forEach { totals ->
        add("${totals.currency} · Gross delivery earnings: ${statementMoney(totals.grossDeliveryEarnings, totals.currency)}")
        add("Captured service-fee deductions: ${statementMoney(totals.capturedServiceFees, totals.currency)}")
        add("Recorded net earned (all statuses): ${statementMoney(totals.recordedNetDeliveryEarnings, totals.currency)}")
        internalSettlementLabels.forEach { (status, label) -> add("$label: ${statementMoney(totals.netByStatus[status] ?: BigDecimal.ZERO, totals.currency)}") }
    }
    add("Internal records only. PAID is not bank-verified. Approved, processing and failed amounts are not withdrawal balances; reversed amounts remain separately identified.")
    if (statement.exceptionCount > 0) add("${statement.exceptionCount} reconciliation exception(s), excluded from totals.")
    statement.exceptions.forEach { add("Review required: ${it.reason.replace('_', ' ')}") }
    add("Delivery-level financial history")
    statement.entries.forEach { e -> add("Order ${e.orderId}: ${statementMoney(e.gross,e.currency)} gross / ${statementMoney(e.capturedFee,e.currency)} captured fee / ${statementMoney(e.net,e.currency)} net · ${internalSettlementLabels[e.status] ?: e.status} · ${e.reconciliation.replace('_',' ')}${e.internallyMarkedPaidAt?.let { " · Internally marked paid $it" }.orEmpty()}") }
    if (statement.historyTruncated) add("Latest 50 delivery records shown; totals cover the entire selected period.")
    statement.availablePayables.orEmpty().forEach {
        add("Eligible unreserved payable: ${statementMoney(it.amount,it.currency)}. Not a withdrawal balance.")
    }
    statement.controlledPayouts.orEmpty().forEach {
        val state = when (it.status) {
            "PAID" -> "Paid record · evidence independently reviewed, not bank-confirmed"
            "FAILED" -> if (it.reservationReleased == true) "Failed · reservation released" else if (it.reservationReleased == false) "Failed · reserved for reconciliation" else "Failed · reservation status unavailable"
            "PROCESSING" -> "External evidence recorded · awaiting review"
            "APPROVED" -> "Approved · external transfer not confirmed"
            else -> "Prepared · awaiting approval"
        }
        val replacement = it.priorRecoveredPayouts.orEmpty().joinToString(", ") { id -> "#$id" }
        add("Payout ${it.id}: ${statementMoney(it.amount,it.currency)} · $state" +
            if (replacement.isEmpty()) "" else " · Uses released allocations from payout $replacement")
    }
    add("Separate legacy payout history — latest 20, all periods; uncorrelated, not added to net earnings")
    if (statement.legacyPayouts.isEmpty()) add("No recorded legacy payouts.")
    statement.legacyPayouts.forEach { p -> add("Legacy payout ${p.id}: ${statementMoney(p.amount,p.currency)} · ${p.status} (internal; not bank-verified) · Reference: ${p.reference ?: "not recorded"} · Date: ${p.processedAt ?: "not recorded"}") }
    add("Customer COD cash custody — separate from Rider compensation")
    if (statement.cashCollections.isEmpty()) add("No recorded cash collections for this period.")
    statement.cashCollections.forEach { c -> add("${c.currency} · ${c.status}: ${statementMoney(c.recordedAmount,c.currency)} recorded customer cash; not Rider income.") }
    statement.controlledRemittances.orEmpty().forEach {
        add("Cash remittance ${it.id} · Order ${it.orderId} · ${statementMoney(it.amount,it.currency)} · ${it.status} · not earnings")
    }
    add("Legacy remittance records (latest 20, all periods) are unverified; currency and collection linkage unavailable. No cash-due balance or compensation offset is inferred.")
    statement.unverifiedCashRecords.forEach { c -> add("${c.status}: recorded collected ${c.recordedCollected}; recorded remitted ${c.recordedRemitted}; reference ${c.reference ?: "not recorded"} (currency unqualified)") }
    addAll(cashReconciliationLines(statement.cashReconciliation))
    addAll(statement.warnings.map {
        it.replace("Remittance records lack currency/allocation proof", "Legacy remittance records lack currency/allocation proof")
    })
}
