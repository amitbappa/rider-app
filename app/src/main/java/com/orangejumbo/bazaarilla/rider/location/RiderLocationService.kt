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
Component   : RiderLocationService
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.location

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.LocationManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.PermissionChecker
import com.google.android.gms.location.*
import com.orangejumbo.bazaarilla.rider.MainActivity
import com.orangejumbo.bazaarilla.rider.R
import com.orangejumbo.bazaarilla.rider.data.RiderRepository
import com.orangejumbo.bazaarilla.rider.model.LocationUpload
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.time.Instant
import javax.inject.Inject

@AndroidEntryPoint
class RiderLocationService : Service() {
    @Inject lateinit var repository: RiderRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedLocation: FusedLocationProviderClient
    private var deliveryId: Long = -1
    private var lastUploaded: Location? = null
    private var lastUploadAt = 0L

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            RiderLocations.publish(location)
            if (shouldUpload(location)) scope.launch {
                runCatching {
                    repository.uploadLocation(location.toUpload(deliveryId))
                    lastUploaded = location
                    lastUploadAt = System.currentTimeMillis()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocation = LocationServices.getFusedLocationProviderClient(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        deliveryId = intent?.getLongExtra(EXTRA_DELIVERY_ID, -1) ?: -1
        if (deliveryId <= 0 || !hasPermission() || !locationEnabled()) {
            RiderLocations.issue.value = "Location tracking needs permission and device location enabled. Open this delivery to retry."
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } catch (_: SecurityException) {
            RiderLocations.issue.value = "Location tracking could not start. Open this delivery and check location permission."
            stopSelf()
            return START_NOT_STICKY
        } catch (_: IllegalStateException) {
            RiderLocations.issue.value = "Location tracking could not start. Reopen this delivery while the app is visible."
            stopSelf()
            return START_NOT_STICKY
        }
        RiderLocations.activeDeliveryId = deliveryId
        RiderLocations.issue.value = null
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 15_000L)
            .setMinUpdateIntervalMillis(8_000L)
            .build()
        try {
            fusedLocation.requestLocationUpdates(request, callback, mainLooper)
        } catch (_: SecurityException) {
            RiderLocations.issue.value = "Location permission was lost. Open this delivery to restart tracking."
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        fusedLocation.removeLocationUpdates(callback)
        RiderLocations.activeDeliveryId = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun shouldUpload(location: Location): Boolean {
        val elapsed = System.currentTimeMillis() - lastUploadAt
        return lastUploaded == null || elapsed >= 30_000L || location.distanceTo(lastUploaded!!) >= 20f
    }

    private fun hasPermission() = PermissionChecker.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PermissionChecker.PERMISSION_GRANTED || PermissionChecker.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PermissionChecker.PERMISSION_GRANTED

    private fun locationEnabled(): Boolean {
        val manager = getSystemService(LocationManager::class.java)
        return if (Build.VERSION.SDK_INT >= 28) manager.isLocationEnabled else
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun createChannel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.location_channel_name), NotificationManager.IMPORTANCE_LOW).apply {
                description = getString(R.string.location_channel_description)
                setShowBadge(false)
            },
        )
    }

    private fun notification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Bazaarilla active delivery")
            .setContentText("Location sharing is active for this delivery")
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun Location.toUpload(id: Long) = LocationUpload(
        deliveryId = id,
        latitude = latitude,
        longitude = longitude,
        accuracy = accuracy,
        speed = speed.takeIf { hasSpeed() },
        bearing = bearing.takeIf { hasBearing() },
        capturedAt = Instant.ofEpochMilli(time).toString(),
    )

    companion object {
        private const val CHANNEL_ID = "rider_active_delivery_location_v1"
        private const val NOTIFICATION_ID = 7101
        private const val EXTRA_DELIVERY_ID = "delivery_id"

        fun start(context: Context, deliveryId: Long) = context.startForegroundService(
            Intent(context, RiderLocationService::class.java).putExtra(EXTRA_DELIVERY_ID, deliveryId),
        )
        fun stop(context: Context) { context.stopService(Intent(context, RiderLocationService::class.java)) }
    }
}
