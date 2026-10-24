package com.orangejumbo.bazaarilla.rider.ui

import com.orangejumbo.bazaarilla.rider.model.*

/** Backend diagnostics only; no client-side financial reconciliation or compensation offset. */
internal fun cashReconciliationLines(cash: RiderCashReconciliation?): List<String> = buildList {
    if (cash == null) { add("Cash reconciliation diagnostics unavailable. No verified remittance balance is inferred."); return@buildList }
    add("COD reconciliation diagnostics — customer custody, separate from compensation")
    add("Consistent records are correlated bookkeeping, not physical cash or receipt verification. No remittance deduction, shortage liability or automatic offset is calculated.")
    fun collections(title: String, rows: List<CashCurrencyStatus>) {
        add(title)
        if (rows.isEmpty()) add("No recorded collections in this scope.")
        rows.forEach { c -> add("${c.currency} · ${c.status}: recorded ${statementMoney(c.recordedAmount,c.currency)}; consistent recorded collection ${statementMoney(c.consistentRecordedAmount,c.currency)}; ${c.inconsistentRecordCount} of ${c.recordCount} record(s) require review.") }
    }
    collections("Selected period collections",cash.periodCollections)
    collections("All recorded periods — collection history",cash.lifetimeCollections)
    add("${cash.collectionExceptionCount} collection record(s) require review.")
    cash.collectionExceptions.forEach { c -> add("Collection ${c.collectionId}, order ${c.orderId}: ${c.reasons.joinToString("; ") { it.replace('_',' ') }}") }
    if (cash.collectionExceptionsTruncated) add("Latest 40 collection exceptions shown; counts cover all recorded periods.")
    add("${cash.remittanceRecordCount} unverified remittance record(s); ${cash.overlappingRemittanceCount} have potentially overlapping date periods. Currency and receipt allocation are not established.")
    cash.remittanceRecords.forEach { c -> add("Remittance ${c.id}: ${c.periodStart} to ${c.periodEnd}, ${c.status}. Recorded collected ${c.recordedCollected}; remitted ${c.recordedRemitted}; difference ${c.recordedDifference} (currency unqualified; not cash due). ${c.warnings.joinToString("; ") { it.replace('_',' ') }}") }
    if (cash.remittanceHistoryTruncated) add("Latest 20 remittance records shown; counts cover all recorded periods.")
    add("Rider payout execution is unavailable. Existing internal settlement flags are not verified bank evidence.")
}
