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
Component   : RiderRepository
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.data

import com.google.gson.Gson
import com.orangejumbo.bazaarilla.rider.model.*
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RiderRepository @Inject constructor(
    private val api: RiderApi,
    private val session: SessionStore,
    private val gson: Gson,
) {
    val token: Flow<String?> = session.token

    suspend fun login(email: String, password: String) {
        session.saveToken(api.login(LoginRequest(email.trim(), password)).token)
    }
    suspend fun logout() = session.clear()
    suspend fun profile() = api.profile()
    suspend fun apply(request: RiderApplicationRequest) = api.apply(request)
    suspend fun setAvailability(profile: RiderProfile, online: Boolean) = api.availability(
        AvailabilityRequest(if (online) "ONLINE" else "OFFLINE", profile.version),
    )
    suspend fun dashboard(): Dashboard = api.dashboard().also {
        session.cacheDashboard(gson.toJson(it))
    }
    suspend fun cachedDashboard(): Dashboard? = session.cachedDashboardNow()
        ?.let { runCatching { gson.fromJson(it, Dashboard::class.java) }.getOrNull() }
    suspend fun deliveries() = api.deliveries().content
    suspend fun delivery(id: Long) = api.delivery(id)
    suspend fun transition(delivery: Delivery, action: String, note: String? = null, proofCode: String? = null) =
        api.action(delivery.id, action, DeliveryActionRequest(
            expectedVersion = delivery.version,
            note = note,
            idempotencyKey = UUID.randomUUID().toString(),
            proofCode = proofCode,
        ))
    suspend fun reject(delivery: Delivery, reason: String) = api.action(
        delivery.id, "reject", DeliveryActionRequest(
            expectedVersion = delivery.version,
            reason = reason,
            idempotencyKey = UUID.randomUUID().toString(),
        ),
    )
    suspend fun collectCash(delivery: Delivery) = api.collectCash(
        delivery.id,
        CashCollectionRequest(delivery.amount ?: BigDecimal.ZERO, UUID.randomUUID().toString()),
    )
    suspend fun reportIssue(deliveryId: Long, category: String, reason: String, note: String?) = api.reportIssue(
        deliveryId, DeliveryIssueRequest(category, reason, note, UUID.randomUUID().toString()),
    )
    suspend fun uploadLocation(location: LocationUpload) = api.uploadLocation(location)
    suspend fun earnings(period: String) = api.earnings(period)
    suspend fun notifications() = api.notifications().content
    suspend fun readNotification(id: String) = api.readNotification(id)
    suspend fun registerDevice(token: String) = api.registerDevice(
        DeviceRegistrationRequest(token, session.installationIdNow()),
    )
    suspend fun support(category: String, description: String, deliveryId: Long?) = api.createSupportCase(
        SupportRequest(category, description, deliveryId, UUID.randomUUID().toString()),
    )
}
