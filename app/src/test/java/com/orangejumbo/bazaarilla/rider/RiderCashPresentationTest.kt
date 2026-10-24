package com.orangejumbo.bazaarilla.rider

import com.google.gson.Gson
import com.orangejumbo.bazaarilla.rider.model.*
import com.orangejumbo.bazaarilla.rider.ui.*
import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class RiderCashPresentationTest {
 private val row=CashCurrencyStatus("INR","COLLECTED",BigDecimal("220"),BigDecimal("220"),1,0)
 private val cash=RiderCashReconciliation(periodCollections=listOf(row),lifetimeCollections=listOf(row))
 @Test fun oldApiDoesNotInventDiagnostics(){val s=Gson().fromJson("{}",RiderFinancialStatement::class.java);assertNull(s.cashReconciliation);assertTrue(cashReconciliationLines(null).single().contains("unavailable"))}
 @Test fun additiveDiagnosticsDeserializeExactDecimals(){val s=Gson().fromJson("""{"cashReconciliation":{"periodCollections":[{"currency":"USD","recordedAmount":12.05,"consistentRecordedAmount":0}]}}""",RiderFinancialStatement::class.java);assertEquals(BigDecimal("12.05"),s.cashReconciliation!!.periodCollections.single().recordedAmount)}
 @Test fun separatePeriodAndLifetimeCustodyWithoutCompensationOffset(){val text=cashReconciliationLines(cash).joinToString();assertTrue(text.contains("Selected period"));assertTrue(text.contains("All recorded periods"));assertTrue(text.contains("separate from compensation"));assertFalse(text.contains("170.00"));assertFalse(text.contains("270.00"));assertTrue(text.contains("payout execution is unavailable"))}
 @Test fun currenciesAreNotCombinedAndInconsistencyIsVisible(){val text=cashReconciliationLines(cash.copy(periodCollections=listOf(row,row.copy(currency="USD",consistentRecordedAmount=BigDecimal.ZERO,inconsistentRecordCount=1)))).joinToString();assertTrue(text.contains("INR ·"));assertTrue(text.contains("USD ·"));assertTrue(text.contains("1 of 1"))}
 @Test fun reassignmentAndOverlapAreReviewWarningsNotTransfers(){val text=cashReconciliationLines(cash.copy(collectionExceptionCount=1,collectionExceptions=listOf(CashCollectionException(4,7,listOf("ASSIGNMENT_RIDER_CHANGED"))),overlappingRemittanceCount=2,remittanceRecordCount=2)).joinToString();assertTrue(text.contains("ASSIGNMENT RIDER CHANGED"));assertTrue(text.contains("2 have potentially overlapping"))}
 @Test fun rawRemittanceDifferenceDoesNotBecomeVerifiedDebtAndHistoryLimitsAreExplicit(){val text=cashReconciliationLines(cash.copy(remittanceRecords=listOf(CashRemittanceDiagnostic(id=9,status="SETTLED",recordedDifference=BigDecimal("200"),warnings=listOf("UNVERIFIED_NO_CURRENCY_OR_COLLECTION_ALLOCATION"))),collectionExceptionsTruncated=true,remittanceHistoryTruncated=true)).joinToString();assertTrue(text.contains("currency unqualified; not cash due"));assertTrue(text.contains("Latest 40"));assertTrue(text.contains("Latest 20"));assertFalse(text.contains("₹200"))}
}
