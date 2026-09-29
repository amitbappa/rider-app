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
Component   : RiderMessagingPolicyTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.notification.stopsActiveTracking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RiderMessagingPolicyTest {
    @Test
    fun `cancelled or changed assignment stops active tracking`() {
        assertTrue(stopsActiveTracking("ASSIGNMENT_CANCELLED"))
        assertTrue(stopsActiveTracking("ASSIGNMENT_CHANGED"))
    }

    @Test
    fun `new assignment does not stop active tracking`() {
        assertFalse(stopsActiveTracking("DELIVERY_ASSIGNED"))
    }
}
