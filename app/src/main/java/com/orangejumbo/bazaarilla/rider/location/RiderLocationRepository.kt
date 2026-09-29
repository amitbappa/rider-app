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
import android.location.Location
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface RiderLocationRepository {
    fun startTracking(deliveryId: Long)
    fun stopTracking()
    fun observeLocation(): Flow<Location?>
}

internal object RiderLocations {
    val latest = MutableStateFlow<Location?>(null)
    fun publish(location: Location) { latest.value = location }
}

@Singleton
class AndroidRiderLocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : RiderLocationRepository {
    override fun startTracking(deliveryId: Long) { RiderLocationService.start(context, deliveryId) }
    override fun stopTracking() { RiderLocationService.stop(context) }
    override fun observeLocation(): Flow<Location?> = RiderLocations.latest
}
