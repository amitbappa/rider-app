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
Component   : OfficeVerificationPresentationTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.model.*
import com.orangejumbo.bazaarilla.rider.ui.*
import org.junit.Assert.*
import org.junit.Test

class OfficeVerificationPresentationTest {
    @Test fun `maps every office status to a distinct Rider state`() {
        assertEquals("Verification Required", pending("WAITING_FOR_RIDER").title)
        assertEquals("Verification in Progress", pending("IN_PROGRESS").title)
        assertEquals("Action Required", pending("NEEDS_CORRECTION", "Bring the original ID").title)
        assertEquals("Bring the original ID", pending("NEEDS_CORRECTION", "Bring the original ID").reason)
        assertEquals("Verification Unsuccessful", pending("FAILED", failure = "Document could not be validated").title)
        assertEquals("Office Verification Complete", pending("VERIFIED").title)
    }

    @Test fun `only active account may open Rider Home`() {
        assertFalse(mayOpenRiderHome(profile("PENDING_VERIFICATION", "VERIFIED")))
        assertTrue(mayOpenRiderHome(profile("ACTIVE", "VERIFIED")))
    }

    private fun pending(status: String, correction: String? = null, failure: String? = null) =
        officeVerificationPresentation(profile("PENDING_VERIFICATION", status, correction, failure))

    private fun profile(account: String, office: String, correction: String? = null, failure: String? = null) =
        RiderProfile(accountStatus = account, officeVerification = OfficeVerification(
            status = office, correctionReason = correction, failureReason = failure,
        ))
}
