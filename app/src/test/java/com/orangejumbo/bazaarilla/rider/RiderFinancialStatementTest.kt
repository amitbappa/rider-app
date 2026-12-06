package com.orangejumbo.bazaarilla.rider

import com.google.gson.Gson
import com.orangejumbo.bazaarilla.rider.model.*
import com.orangejumbo.bazaarilla.rider.ui.*
import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class RiderFinancialStatementTest {
 private val gson=Gson()
 private fun statement()=gson.fromJson("""{"period":"TODAY","currencies":[{"riderId":1,"currency":"INR","grossDeliveryEarnings":60,"capturedServiceFees":10,"recordedNetDeliveryEarnings":50,"netByStatus":{"PENDING":50}}]}""",RiderFinancialStatement::class.java)
 @Test fun oldApiKeepsLegacyGrossAndDoesNotInventNet(){val old=gson.fromJson("""{"totalEarnings":60,"deliveryEarnings":60}""",MoneySummary::class.java);assertEquals(BigDecimal("60"),old.totalEarnings);assertNull(old.statement);assertTrue(financialStatementLines(old.statement).single().contains("unavailable"))}
 @Test fun newApiDeserializesDecimalsAndKeepsLegacyMeaning(){val money=gson.fromJson("""{"totalEarnings":60,"statement":{"currencies":[{"riderId":1,"currency":"INR","grossDeliveryEarnings":60,"capturedServiceFees":10,"recordedNetDeliveryEarnings":50.05}]}}""",MoneySummary::class.java);assertEquals(BigDecimal("60"),money.totalEarnings);assertEquals(BigDecimal("50.05"),money.statement!!.currencies.single().recordedNetDeliveryEarnings)}
 @Test fun grossFeesNetAreDistinctAndNotAddedOrDeductedAgain(){val text=financialStatementLines(statement()).joinToString("\n");assertTrue(text.contains("Gross delivery earnings"));assertTrue(text.contains("Captured service-fee deductions"));assertTrue(text.contains("Recorded net earned"));assertFalse(text.contains("110.00"));assertFalse(text.contains("40.00"));assertTrue(text.contains("not bank-verified"))}
 @Test fun actualStatesAreQualifiedWithoutNewEligibilityStates(){val text=financialStatementLines(statement()).joinToString();internalSettlementLabels.values.forEach{assertTrue(text.contains(it))};assertEquals(6,internalSettlementLabels.size);assertFalse(internalSettlementLabels.containsKey("AVAILABLE"));assertFalse(internalSettlementLabels.containsKey("UNKNOWN"))}
 @Test fun currenciesAreSeparatedWithoutConversion(){val s=statement();val text=financialStatementLines(s.copy(currencies=s.currencies+ s.currencies.single().copy(currency="USD"))).joinToString();assertTrue(text.contains("INR ·"));assertTrue(text.contains("USD ·"));assertTrue(statementMoney(BigDecimal("12.05"),"USD").contains("12.05"));assertTrue(statementMoney(BigDecimal("-200"),"INR").contains("-"))}
 @Test fun zeroAndInvalidCurrencyAreSafe(){assertTrue(statementMoney(BigDecimal.ZERO,"INR").contains("0.00"));assertTrue(statementMoney(BigDecimal.TEN,"").contains("unqualified"))}
 @Test fun exceptionsAndLegacyAmountsAreExplicitAndNotInferredAsPayable(){val text=financialStatementLines(statement().copy(exceptionCount=1,exceptions=listOf(RiderFinancialException(reason="MISSING_PAYABLE")),legacyPayouts=listOf(RecordedRiderPayout(id=2,amount=BigDecimal("50"),currency="INR",status="PAID",reference="TEST")))).joinToString();assertTrue(text.contains("excluded from totals"));assertTrue(text.contains("MISSING PAYABLE"));assertTrue(text.contains("uncorrelated"));assertTrue(text.contains("Reference: TEST"))}
 @Test fun cod220DoesNotBecomeIncome270OrVerifiedCashDue(){val text=financialStatementLines(statement().copy(cashCollections=listOf(RecordedCashCollection("INR","COLLECTED",BigDecimal("220"),1)),unverifiedCashRecords=listOf(UnverifiedCashRecord(status="SETTLED",recordedRemitted=BigDecimal("300"))))).joinToString();assertTrue(text.contains("220.00"));assertFalse(text.contains("270.00"));assertTrue(text.contains("currency unqualified"));assertTrue(text.contains("No cash-due balance"))}
 @Test fun emptyHistoryAndTruncationAreClear(){assertTrue(financialStatementLines(RiderFinancialStatement()).joinToString().contains("No reconciled"));assertTrue(financialStatementLines(statement().copy(historyTruncated=true)).joinToString().contains("Latest 50"))}
 @Test fun releasedReservedAndReplacementPayoutsAreDistinct(){
    val payload="""{"controlledPayouts":[{"id":1,"currency":"INR","amount":50,"status":"FAILED","reservationReleased":true},
      {"id":2,"currency":"INR","amount":50,"status":"PENDING","priorRecoveredPayouts":[1]},
      {"id":3,"currency":"INR","amount":50,"status":"FAILED","reservationReleased":false},
      {"id":4,"currency":"INR","amount":50,"status":"FAILED"}],
      "availablePayables":[{"currency":"INR","amount":20}]}"""
    val lines=financialStatementLines(gson.fromJson(payload,RiderFinancialStatement::class.java))
    assertTrue(lines.any { it.contains("Payout 1:") && it.contains("reservation released") })
    assertTrue(lines.any { it.contains("Payout 2:") && it.contains("released allocations from payout #1") })
    assertTrue(lines.any { it.contains("Payout 3:") && it.contains("reserved for reconciliation") })
    assertTrue(lines.any { it.contains("Payout 4:") && it.contains("reservation status unavailable") })
    assertTrue(lines.any { it.contains("Eligible unreserved payable") && it.contains("20.00") })
 }
}
