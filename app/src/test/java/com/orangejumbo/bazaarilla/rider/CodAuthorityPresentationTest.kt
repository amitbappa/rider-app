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
Created On  : 01/10/26
Component   : CodAuthorityPresentationTest
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.ui.codPaymentPendingAction
import com.orangejumbo.bazaarilla.rider.ui.money
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CodAuthorityPresentationTest {
    @Test
    fun `pending COD exposes no Rider confirmation action`() {
        assertNull(codPaymentPendingAction("PENDING"))
    }

    @Test
    fun `Admin-confirmed COD permits delivery confirmation`() {
        assertEquals(
            "confirm-delivery" to "Continue to delivery confirmation",
            codPaymentPendingAction("SUCCESS"),
        )
    }

    @Test
    fun `COD display preserves the exact customer amount including paise`() {
        assertTrue(money(BigDecimal("312.50")).contains("312.50"))
        assertTrue(money(BigDecimal("312.05")).contains("312.05"))
    }
}
