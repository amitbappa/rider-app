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
Created On  : 27/09/26
Component   : NavigationDestinationTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.model.Address
import com.orangejumbo.bazaarilla.rider.model.NavigationDestination
import com.orangejumbo.bazaarilla.rider.model.navigationDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationDestinationTest {
    @Test
    fun coordinatesTakePriorityOverAddress() {
        val destination = Address(line1 = "Fallback", latitude = 22.5726, longitude = 88.3639)
            .navigationDestination()

        assertEquals(NavigationDestination.Coordinates(22.5726, 88.3639), destination)
    }

    @Test
    fun addressIsUsedWhenCoordinatesAreUnavailable() {
        val destination = Address(line1 = "Demo Restaurant", city = "Kolkata", state = "West Bengal")
            .navigationDestination()

        assertEquals(
            NavigationDestination.AddressQuery("Demo Restaurant, Kolkata, West Bengal"),
            destination,
        )
    }

    @Test
    fun missingLocationDoesNotProduceInvalidNavigation() {
        assertNull(Address(latitude = 0.0, longitude = 0.0).navigationDestination())
        assertNull(Address().navigationDestination())
    }
}
