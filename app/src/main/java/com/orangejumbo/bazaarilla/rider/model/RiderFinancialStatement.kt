package com.orangejumbo.bazaarilla.rider.model

import java.math.BigDecimal

data class RiderFinancialStatement(
    val period: String = "", val fromInclusive: String = "", val toExclusive: String = "",
    val currencies: List<RiderCurrencyTotals> = emptyList(), val entries: List<RiderFinancialEntry> = emptyList(),
    val historyTruncated: Boolean = false, val exceptionCount: Long = 0,
    val exceptions: List<RiderFinancialException> = emptyList(), val legacyPayouts: List<RecordedRiderPayout> = emptyList(),
    val cashCollections: List<RecordedCashCollection> = emptyList(), val unverifiedCashRecords: List<UnverifiedCashRecord> = emptyList(),
    val warnings: List<String> = emptyList(),
    val cashReconciliation: RiderCashReconciliation? = null,
    val controlledPayouts: List<ControlledRiderPayout>? = null,
    val controlledRemittances: List<ControlledRiderRemittance>? = null,
    val availablePayables: List<AvailableRiderPayable>? = null,
)
data class RiderCurrencyTotals(
    val riderId: Long = 0, val currency: String = "", val grossDeliveryEarnings: BigDecimal = BigDecimal.ZERO,
    val capturedServiceFees: BigDecimal = BigDecimal.ZERO, val recordedNetDeliveryEarnings: BigDecimal = BigDecimal.ZERO,
    val netByStatus: Map<String, BigDecimal> = emptyMap(), val entryCount: Long = 0,
)
data class RiderFinancialEntry(
    val id: Long = 0, val orderId: Long = 0, val assignmentId: Long? = null, val currency: String = "",
    val gross: BigDecimal = BigDecimal.ZERO, val capturedFee: BigDecimal = BigDecimal.ZERO, val net: BigDecimal = BigDecimal.ZERO,
    val status: String = "", val calculationVersion: String = "", val reconciliation: String = "",
    val recordedAt: String? = null, val internallyMarkedPaidAt: String? = null,
)
data class RiderFinancialException(val assignmentId: Long? = null, val settlementId: Long? = null, val reason: String = "")
data class RecordedRiderPayout(val id: Long = 0, val amount: BigDecimal = BigDecimal.ZERO, val currency: String = "", val status: String = "", val reference: String? = null, val processedAt: String? = null)
data class RecordedCashCollection(val currency: String = "", val status: String = "", val recordedAmount: BigDecimal = BigDecimal.ZERO, val recordCount: Long = 0)
data class UnverifiedCashRecord(val id: Long = 0, val status: String = "", val recordedCollected: BigDecimal = BigDecimal.ZERO, val recordedRemitted: BigDecimal = BigDecimal.ZERO, val reference: String? = null)

data class RiderCashReconciliation(
    val periodCollections: List<CashCurrencyStatus> = emptyList(), val lifetimeCollections: List<CashCurrencyStatus> = emptyList(),
    val collectionExceptionCount: Long = 0, val collectionExceptions: List<CashCollectionException> = emptyList(),
    val remittanceRecordCount: Long = 0, val overlappingRemittanceCount: Long = 0,
    val remittanceRecords: List<CashRemittanceDiagnostic> = emptyList(),
    val collectionExceptionsTruncated: Boolean = false, val remittanceHistoryTruncated: Boolean = false,
)
data class CashCurrencyStatus(
    val currency: String = "", val status: String = "", val recordedAmount: BigDecimal = BigDecimal.ZERO,
    val consistentRecordedAmount: BigDecimal = BigDecimal.ZERO, val recordCount: Long = 0, val inconsistentRecordCount: Long = 0,
)
data class CashCollectionException(val collectionId: Long = 0, val orderId: Long = 0, val reasons: List<String> = emptyList())
data class CashRemittanceDiagnostic(
    val id: Long = 0, val periodStart: String = "", val periodEnd: String = "", val status: String = "",
    val recordedCollected: BigDecimal = BigDecimal.ZERO, val recordedRemitted: BigDecimal = BigDecimal.ZERO,
    val recordedDifference: BigDecimal = BigDecimal.ZERO, val warnings: List<String> = emptyList(),
)

data class ControlledRiderPayout(val id: Long, val currency: String, val amount: BigDecimal, val status: String, val reviewedAt: String?,
    val reservationReleased: Boolean? = null, val priorRecoveredPayouts: List<Long>? = null)
data class ControlledRiderRemittance(val id: Long, val orderId: Long, val currency: String, val amount: BigDecimal, val status: String)
data class AvailableRiderPayable(val currency: String, val amount: BigDecimal)
