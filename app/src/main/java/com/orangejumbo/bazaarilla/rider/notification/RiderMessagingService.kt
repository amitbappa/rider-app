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
Component   : RiderMessagingService
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.orangejumbo.bazaarilla.rider.MainActivity
import com.orangejumbo.bazaarilla.rider.R
import com.orangejumbo.bazaarilla.rider.data.RiderRepository
import com.orangejumbo.bazaarilla.rider.location.RiderLocationRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class RiderMessagingService : FirebaseMessagingService() {
    @Inject lateinit var repository: RiderRepository
    @Inject lateinit var locations: RiderLocationRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch { runCatching { repository.registerDevice(token) } }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val type = message.data["type"] ?: return
        if (type !in SUPPORTED_TYPES) return
        if (stopsActiveTracking(type)) locations.stopTracking()
        val deliveryId = message.data["deliveryId"]?.toLongOrNull()
        val title = message.notification?.title ?: message.data["title"] ?: "Bazaarilla Rider"
        val body = message.notification?.body ?: message.data["body"] ?: "You have a Rider update"
        show(title, body, deliveryId, message.messageId ?: "$type:$deliveryId")
    }

    private fun show(title: String, body: String, deliveryId: Long?, stableId: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel_name), NotificationManager.IMPORTANCE_HIGH),
        )
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            deliveryId?.let { data = Uri.parse("bazaarilla-rider://delivery/$it") }
        }
        val contentIntent = PendingIntent.getActivity(
            this, stableId.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.notify(stableId.hashCode(), NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build())
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val CHANNEL_ID = "bazaarilla_rider_updates_v1"
        val SUPPORTED_TYPES = setOf(
            "DELIVERY_ASSIGNED", "ASSIGNMENT_CANCELLED", "ASSIGNMENT_CHANGED", "ORDER_READY",
            "PAYOUT_COMPLETED", "SETTLEMENT_UPDATE", "ADMIN_MESSAGE", "SUPPORT_MESSAGE",
            "RIDER_OFFICE_VERIFICATION_REQUIRED", "RIDER_OFFICE_VERIFICATION_CORRECTION",
            "RIDER_OFFICE_VERIFICATION_COMPLETED", "RIDER_ACCOUNT_APPROVED", "RIDER_ACCOUNT_REJECTED",
        )
    }
}

internal fun stopsActiveTracking(type: String): Boolean =
    type == "ASSIGNMENT_CANCELLED" || type == "ASSIGNMENT_CHANGED"
