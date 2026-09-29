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
Component   : DistanceEta
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.util

import kotlin.math.*

object DistanceCalculator {
    fun kilometers(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double {
        val latDelta = Math.toRadians(toLat - fromLat)
        val lngDelta = Math.toRadians(toLng - fromLng)
        val a = sin(latDelta / 2).pow(2) + cos(Math.toRadians(fromLat)) *
            cos(Math.toRadians(toLat)) * sin(lngDelta / 2).pow(2)
        return 6371.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}

interface EtaProvider { fun minutes(distanceKilometers: Double): Int }

class LocalApproximateEtaProvider(
    private val averageKilometersPerHour: Double = 22.0,
    private val operationalBufferMinutes: Int = 8,
) : EtaProvider {
    override fun minutes(distanceKilometers: Double): Int =
        max(operationalBufferMinutes, ceil(distanceKilometers / averageKilometersPerHour * 60).toInt() + operationalBufferMinutes)
}
