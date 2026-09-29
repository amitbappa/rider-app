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
Created On  : 28/09/26
Component   : DeliveryActionGuardTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.ui.DeliveryActionGuard
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeliveryActionGuardTest {
    @Test
    fun `rapid second action is rejected across delivery stages`() {
        var now = 10_000_000_000L
        val guard = DeliveryActionGuard(clock = { now })

        assertTrue(guard.tryAcquire())
        now += 358_000_000L
        assertFalse(guard.tryAcquire())
    }

    @Test
    fun `deliberate later action is accepted`() {
        var now = 10_000_000_000L
        val guard = DeliveryActionGuard(clock = { now })

        assertTrue(guard.tryAcquire())
        now += 1_500_000_000L
        assertTrue(guard.tryAcquire())
    }
}
