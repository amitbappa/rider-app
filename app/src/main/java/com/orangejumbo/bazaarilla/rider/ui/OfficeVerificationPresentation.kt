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
Component   : OfficeVerificationPresentation
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.ui

import com.orangejumbo.bazaarilla.rider.model.*

data class OfficeVerificationPresentation(
    val title: String,
    val message: String,
    val statusLabel: String,
    val reason: String? = null,
    val action: String? = null,
)

fun officeVerificationPresentation(profile: RiderProfile): OfficeVerificationPresentation {
    val verification = profile.officeVerification
    return when (verification?.parsedStatus ?: OfficeVerificationStatus.NOT_STARTED) {
        OfficeVerificationStatus.NOT_STARTED, OfficeVerificationStatus.WAITING_FOR_RIDER -> OfficeVerificationPresentation(
            "Verification Required",
            "Your Bazaarilla Rider application has been submitted. Please visit the OrangeJumbo office with your original documents for in-person verification.",
            "Waiting for Office Verification", action = "View Required Documents",
        )
        OfficeVerificationStatus.IN_PROGRESS -> OfficeVerificationPresentation(
            "Verification in Progress", "Your in-person verification is currently being processed by OrangeJumbo.",
            "Verification in Progress",
        )
        OfficeVerificationStatus.NEEDS_CORRECTION -> OfficeVerificationPresentation(
            "Action Required", "Your Rider verification requires a correction.", "Correction Required",
            verification?.correctionReason, "View Application",
        )
        OfficeVerificationStatus.FAILED -> OfficeVerificationPresentation(
            "Verification Unsuccessful", "Your Rider verification could not be completed.", "Verification Unsuccessful",
            verification?.failureReason, "Contact Support",
        )
        OfficeVerificationStatus.VERIFIED -> OfficeVerificationPresentation(
            "Office Verification Complete", "Your in-person verification has been completed successfully. Final Bazaarilla approval is pending.",
            "Verification Completed",
        )
    }
}

fun mayOpenRiderHome(profile: RiderProfile) = profile.parsedAccountStatus == RiderAccountStatus.ACTIVE
