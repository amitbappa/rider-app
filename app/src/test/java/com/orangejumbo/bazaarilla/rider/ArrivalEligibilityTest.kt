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
Created On  : 02/10/26
Component   : ArrivalEligibilityTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.model.ArrivalEligibility
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalEligibilityTest {
    @Test fun eligibilityGuidanceIsNotAnAutomaticTransition() {
        val eligible = ArrivalEligibility(true, "PICKUP", 20.0, 100, 15.0, 2, true, "ELIGIBLE")
        assertTrue(eligible.guidance().contains("confirm arrival"))
    }

    @Test fun blockedReasonsAreClearAndDoNotInventCoordinates() {
        assertTrue(ArrivalEligibility(reasonCode = "POOR_ACCURACY").guidance().contains("accuracy"))
        assertTrue(ArrivalEligibility(reasonCode = "STALE_LOCATION").guidance().contains("stale"))
        assertTrue(ArrivalEligibility(reasonCode = "DWELL_NOT_SATISFIED").guidance().contains("Stay"))
        assertTrue(ArrivalEligibility(reasonCode = "TARGET_COORDINATES_MISSING").guidance().contains("Admin"))
        assertTrue(ArrivalEligibility(reasonCode = "TOO_FAR", distanceMeters = 180.0, radiusMeters = 150).guidance().contains("180 m"))
    }
}
