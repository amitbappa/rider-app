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
Component   : RiderLocationRepository
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.location

import android.content.Context
import android.Manifest
import android.location.LocationManager
import android.location.Location
import android.os.Build
import androidx.core.content.PermissionChecker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface RiderLocationRepository {
    fun startTracking(deliveryId: Long): TrackingStartResult
    fun stopTracking()
    fun requiredTrackingDeliveryId(): Long?
    fun observeLocation(): Flow<Location?>
    fun observeTrackingIssue(): Flow<String?>
}

enum class TrackingStartResult { STARTED, PERMISSION_REQUIRED, LOCATION_DISABLED, APP_NOT_VISIBLE, START_FAILED }

internal object RiderAppVisibility {
    @Volatile var resumed: Boolean = false
}

internal fun trackingStartResult(
    permissionGranted: Boolean,
    locationEnabled: Boolean,
    appResumed: Boolean,
    alreadyRunning: Boolean,
): TrackingStartResult = when {
    alreadyRunning -> TrackingStartResult.STARTED
    !permissionGranted -> TrackingStartResult.PERMISSION_REQUIRED
    !locationEnabled -> TrackingStartResult.LOCATION_DISABLED
    !appResumed -> TrackingStartResult.APP_NOT_VISIBLE
    else -> TrackingStartResult.STARTED
}

internal object RiderLocations {
    val latest = MutableStateFlow<Location?>(null)
    val issue = MutableStateFlow<String?>(null)
    @Volatile var activeDeliveryId: Long? = null
    fun publish(location: Location) { latest.value = location }
}

@Singleton
class AndroidRiderLocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : RiderLocationRepository {
    override fun startTracking(deliveryId: Long): TrackingStartResult {
        if (deliveryId <= 0) return TrackingStartResult.START_FAILED
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(REQUIRED_DELIVERY_ID, deliveryId).apply()
        val permissionGranted = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { PermissionChecker.checkSelfPermission(context, it) == PermissionChecker.PERMISSION_GRANTED }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locationEnabled = if (Build.VERSION.SDK_INT >= 28) manager.isLocationEnabled else
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        val result = trackingStartResult(permissionGranted, locationEnabled, RiderAppVisibility.resumed,
            RiderLocations.activeDeliveryId == deliveryId)
        if (result == TrackingStartResult.STARTED && RiderLocations.activeDeliveryId != deliveryId) {
            try {
                RiderLocationService.start(context, deliveryId)
            } catch (_: SecurityException) {
                RiderLocations.issue.value = "Location tracking could not start. Open this delivery and check location permission."
                return TrackingStartResult.START_FAILED
            } catch (_: IllegalStateException) {
                RiderLocations.issue.value = "Location tracking could not start. Reopen this delivery while the app is visible."
                return TrackingStartResult.START_FAILED
            }
        }
        RiderLocations.issue.value = when (result) {
            TrackingStartResult.STARTED -> null
            TrackingStartResult.PERMISSION_REQUIRED -> "Location permission is needed for active delivery tracking. Open the delivery to allow it."
            TrackingStartResult.LOCATION_DISABLED -> "Location is turned off. Open location settings, then return to the delivery."
            TrackingStartResult.APP_NOT_VISIBLE -> "Location tracking will resume when you reopen Bazaarilla Rider."
            TrackingStartResult.START_FAILED -> "Location tracking could not start. Reopen this delivery to retry."
        }
        return result
    }
    override fun stopTracking() {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(REQUIRED_DELIVERY_ID).apply()
        RiderLocationService.stop(context)
        RiderLocations.activeDeliveryId = null
        RiderLocations.issue.value = null
    }
    override fun requiredTrackingDeliveryId(): Long? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(REQUIRED_DELIVERY_ID, -1).takeIf { it > 0 }
    override fun observeLocation(): Flow<Location?> = RiderLocations.latest
    override fun observeTrackingIssue(): Flow<String?> = RiderLocations.issue

    private companion object {
        const val PREFS = "rider_location_tracking"
        const val REQUIRED_DELIVERY_ID = "required_delivery_id"
    }
}
