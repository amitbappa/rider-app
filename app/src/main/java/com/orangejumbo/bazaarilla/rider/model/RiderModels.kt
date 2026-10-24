/*
============================================================================
Copyright (c) 2026 OrangeJumbo Pvt Ltd.
All Rights Reserved.
============================================================================

CONFIDENTIAL AND PROPRIETARY

This source code and all associated materials are the confidential and
proprietary information of OrangeJumbo Pvt Ltd.
Unauthorized copying, modification, distribution, disclosure, reproduction,
reverse engineering, or use of this file, in whole or in part, is strictly
prohibited without prior written authorization from OrangeJumbo Pvt Ltd.

Author      : Amit Kumar Das
Created On  : 24/09/26
Component   : RiderModels
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

enum class RiderAccountStatus { PENDING_VERIFICATION, ACTIVE, INACTIVE, SUSPENDED, REJECTED }
enum class RiderAvailability { OFFLINE, ONLINE, BUSY, ON_DELIVERY }
enum class OfficeVerificationStatus { NOT_STARTED, WAITING_FOR_RIDER, IN_PROGRESS, VERIFIED, NEEDS_CORRECTION, FAILED }
enum class DeliveryStatus {
    ASSIGNED, ACCEPTED, TO_RESTAURANT, ARRIVED_RESTAURANT, WAITING_FOR_ORDER,
    PICKED_UP, TO_CUSTOMER, ARRIVED_CUSTOMER, PAYMENT_PENDING,
    DELIVERY_CONFIRMATION, DELIVERED, REJECTED, CANCELLED, FAILED,
    RETURN_REQUIRED, RETURNED
}

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String)
data class PageResponse<T>(
    val content: List<T> = emptyList(),
    val number: Int = 0,
    val totalPages: Int = 0,
    val totalElements: Long = 0,
)

data class RiderProfile(
    val id: Long? = null,
    val userId: Long? = null,
    val displayName: String = "",
    val email: String = "",
    val mobile: String? = null,
    val riderCode: String? = null,
    val accountStatus: String = "PENDING_VERIFICATION",
    val availabilityStatus: String = "OFFLINE",
    val vehicleType: String? = null,
    val vehicleNumber: String? = null,
    val kycStatus: String? = null,
    val profileImageUrl: String? = null,
    val rejectionReason: String? = null,
    val officeVerification: OfficeVerification? = null,
    val active: Boolean = false,
    val available: Boolean = false,
    val version: Long = 0,
    val deliveryProviderId: Long? = null,
    val deliveryProviderName: String? = null,
    val deliveryProviderType: String = "PLATFORM",
) {
    val parsedAccountStatus get() = runCatching { RiderAccountStatus.valueOf(accountStatus) }.getOrDefault(RiderAccountStatus.PENDING_VERIFICATION)
    val parsedAvailability get() = runCatching { RiderAvailability.valueOf(availabilityStatus) }.getOrDefault(RiderAvailability.OFFLINE)
}

data class OfficeVerification(
    val status: String = "NOT_STARTED",
    val version: Long = 0,
    val correctionReason: String? = null,
    val failureReason: String? = null,
    val updatedAt: String? = null,
) {
    val parsedStatus get() = runCatching { OfficeVerificationStatus.valueOf(status) }
        .getOrDefault(OfficeVerificationStatus.NOT_STARTED)
}

data class RiderApplicationRequest(
    val fullName: String,
    val mobile: String,
    val dateOfBirth: String?,
    val address: String,
    val emergencyContact: String?,
    val vehicleType: String,
    val vehicleNumber: String,
    val drivingLicenceNumber: String?,
    val identityDocumentType: String?,
    val identityDocumentLastFour: String?,
    val payoutUpiId: String?,
)

data class AvailabilityRequest(val availability: String, val expectedVersion: Long)
data class DeliveryActionRequest(
    val expectedVersion: Long,
    val note: String? = null,
    val reason: String? = null,
    val idempotencyKey: String,
    val proofCode: String? = null,
)

data class Address(
    @SerializedName("fullName") val name: String? = null,
    val phone: String? = null,
    @SerializedName("addressLine1") val line1: String? = null,
    @SerializedName("addressLine2") val line2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
) {
    fun display() = listOfNotNull(line1, line2, city, state, postalCode).filter(String::isNotBlank).joinToString(", ")
}

sealed interface NavigationDestination {
    data class Coordinates(val latitude: Double, val longitude: Double) : NavigationDestination
    data class AddressQuery(val address: String) : NavigationDestination
}

fun Address.navigationDestination(): NavigationDestination? {
    val latitudeValue = latitude
    val longitudeValue = longitude
    if (latitudeValue != null && longitudeValue != null
        && latitudeValue.isFinite() && longitudeValue.isFinite()
        && latitudeValue in -90.0..90.0 && longitudeValue in -180.0..180.0
        && !(latitudeValue == 0.0 && longitudeValue == 0.0)
    ) {
        return NavigationDestination.Coordinates(latitudeValue, longitudeValue)
    }
    return display().takeIf(String::isNotBlank)?.let(NavigationDestination::AddressQuery)
}

data class Delivery(
    val id: Long,
    val orderId: Long,
    val orderNumber: String,
    val orderStatus: String = "",
    val riderId: Long,
    @SerializedName("riderDisplayName") val riderName: String,
    val status: String,
    val storeName: String? = null,
    val deliveryOwner: String = "PLATFORM",
    val deliveryProviderId: Long? = null,
    val deliveryProviderName: String? = null,
    val deliveryProviderType: String = "PLATFORM",
    val pickupAddress: Address? = null,
    val deliveryAddress: Address? = null,
    val paymentMethod: String? = null,
    val paymentStatus: String? = null,
    @SerializedName("paymentAmount") val amount: BigDecimal? = null,
    val currency: String = "INR",
    val version: Long,
    val assignedAt: String,
    val acceptedAt: String? = null,
    val pickedUpAt: String? = null,
    val deliveredAt: String? = null,
    val riderEarning: BigDecimal? = null,
    val codCollected: BigDecimal? = null,
    val proofRequired: Boolean = false,
    val failedPinAttempts: Int = 0,
    val pinLockedUntil: String? = null,
) {
    val parsedStatus get() = runCatching { DeliveryStatus.valueOf(status) }.getOrDefault(DeliveryStatus.ASSIGNED)
    val isCod get() = paymentMethod == "CASH_ON_DELIVERY"
    val isTrackable get() = parsedStatus in setOf(
        DeliveryStatus.ACCEPTED, DeliveryStatus.TO_RESTAURANT, DeliveryStatus.ARRIVED_RESTAURANT,
        DeliveryStatus.WAITING_FOR_ORDER, DeliveryStatus.PICKED_UP, DeliveryStatus.TO_CUSTOMER,
        DeliveryStatus.ARRIVED_CUSTOMER, DeliveryStatus.PAYMENT_PENDING, DeliveryStatus.DELIVERY_CONFIRMATION,
    )
}

data class ArrivalEligibility(
    val eligible: Boolean = false,
    val targetType: String? = null,
    val distanceMeters: Double? = null,
    val radiusMeters: Int = 0,
    val accuracyMeters: Double? = null,
    val locationAgeSeconds: Long? = null,
    val dwellSatisfied: Boolean = false,
    val reasonCode: String = "NO_LOCATION",
) {
    fun guidance(): String = when (reasonCode) {
        "ELIGIBLE" -> "Reached ${if (targetType == "PICKUP") "pickup" else "customer"} area — you can confirm arrival"
        "TOO_FAR" -> "${distanceMeters?.toInt() ?: 0} m away — move within ${radiusMeters} m"
        "POOR_ACCURACY" -> "GPS accuracy is poor — wait for a better location signal"
        "STALE_LOCATION" -> "Location is stale — waiting for your current position"
        "DWELL_NOT_SATISFIED" -> "Stay in the arrival area briefly to confirm your position"
        "TARGET_COORDINATES_MISSING" -> "Location coordinates unavailable — contact Bazaarilla Admin for an override"
        "WRONG_STATE" -> "Arrival is not available in this delivery state"
        else -> "Waiting for your location"
    }
}

data class Dashboard(
    val profile: RiderProfile,
    val activeDelivery: Delivery? = null,
    val completedToday: Int = 0,
    val earningsToday: BigDecimal = BigDecimal.ZERO,
    val cashCollectedToday: BigDecimal = BigDecimal.ZERO,
    val cashOutstanding: BigDecimal = BigDecimal.ZERO,
    val statement: RiderFinancialStatement? = null,
)

data class MoneySummary(
    val deliveryEarnings: BigDecimal = BigDecimal.ZERO,
    val incentives: BigDecimal = BigDecimal.ZERO,
    val adjustments: BigDecimal = BigDecimal.ZERO,
    val totalEarnings: BigDecimal = BigDecimal.ZERO,
    val cashCollected: BigDecimal = BigDecimal.ZERO,
    val cashSettled: BigDecimal = BigDecimal.ZERO,
    val cashOutstanding: BigDecimal = BigDecimal.ZERO,
    val statement: RiderFinancialStatement? = null,
    val payoutStatus: String? = null,
    val payoutReference: String? = null,
)

data class RiderNotification(
    val id: String,
    val type: String,
    val title: String,
    val body: String,
    val aggregateId: Long? = null,
    val read: Boolean = false,
    val createdAt: String,
)

data class LocationUpload(
    val deliveryId: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val speed: Float?,
    val bearing: Float?,
    val capturedAt: String,
)

data class DeviceRegistrationRequest(
    val token: String,
    val installationId: String,
    val platform: String = "ANDROID",
    val allowInstallationReassignment: Boolean = false,
    val reassignmentDeviceId: String? = null,
)

data class DeviceRegistrationResponse(val id: String, val active: Boolean)
data class DeliveryIssueRequest(val category: String, val reason: String, val note: String?, val idempotencyKey: String)
data class SupportRequest(val category: String, val description: String, val deliveryId: Long? = null, val idempotencyKey: String)
