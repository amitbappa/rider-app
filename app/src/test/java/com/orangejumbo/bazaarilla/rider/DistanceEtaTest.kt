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
Component   : DistanceEtaTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.util.DistanceCalculator
import com.orangejumbo.bazaarilla.rider.util.LocalApproximateEtaProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceEtaTest {
    @Test fun `haversine distance is symmetric and realistic`() {
        val outbound = DistanceCalculator.kilometers(22.5726, 88.3639, 22.5726, 88.4639)
        val inbound = DistanceCalculator.kilometers(22.5726, 88.4639, 22.5726, 88.3639)
        assertEquals(outbound, inbound, 0.0001)
        assertTrue(outbound in 9.0..12.0)
    }

    @Test fun `local ETA includes operational buffer`() {
        val provider = LocalApproximateEtaProvider(20.0, 8)
        assertEquals(38, provider.minutes(10.0))
        assertEquals(8, provider.minutes(0.0))
    }
}
