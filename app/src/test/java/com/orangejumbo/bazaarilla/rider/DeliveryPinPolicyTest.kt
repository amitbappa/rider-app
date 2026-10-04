package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.model.Delivery
import com.orangejumbo.bazaarilla.rider.ui.canCompleteDelivery
import com.orangejumbo.bazaarilla.rider.ui.deliveryPinErrorMessage
import com.orangejumbo.bazaarilla.rider.ui.isDeliveryPinFormatValid
import com.orangejumbo.bazaarilla.rider.ui.isDeliveryPinLockActive
import com.orangejumbo.bazaarilla.rider.ui.normalizeDeliveryPinInput
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeliveryPinPolicyTest {
    @Test
    fun `PIN input accepts six digits only and arbitrary text cannot enable completion`() {
        assertEquals("123456", normalizeDeliveryPinInput("12a34-567"))
        assertFalse(isDeliveryPinFormatValid("sss"))
        assertFalse(isDeliveryPinFormatValid("12345"))
        assertTrue(isDeliveryPinFormatValid("123456"))
        assertFalse(canCompleteDelivery(delivery(proofRequired = true), "sss"))
        assertTrue(canCompleteDelivery(delivery(proofRequired = true), "123456"))
    }

    @Test
    fun `lockout blocks completion and Admin override removes only PIN gate`() {
        assertFalse(canCompleteDelivery(delivery(proofRequired = true, lockedUntil = "2099-10-04T12:00:00"), "123456"))
        assertTrue(isDeliveryPinLockActive("2026-10-04T12:00:00", LocalDateTime.parse("2026-10-04T11:59:59")))
        assertFalse(isDeliveryPinLockActive("2026-10-04T12:00:00", LocalDateTime.parse("2026-10-04T12:00:01")))
        assertTrue(canCompleteDelivery(delivery(proofRequired = false), ""))
    }

    @Test
    fun `wrong PIN and lockout backend errors remain actionable`() {
        assertEquals("Customer delivery PIN is incorrect",
            deliveryPinErrorMessage(422, "{\"message\":\"Customer delivery PIN is incorrect\"}"))
        assertEquals("Too many incorrect PIN attempts. Try again in a few minutes.",
            deliveryPinErrorMessage(429, null))
    }

    private fun delivery(proofRequired: Boolean, lockedUntil: String? = null) = Delivery(
        id = 1,
        orderId = 2,
        orderNumber = "ORD-2",
        riderId = 3,
        riderName = "Rider",
        status = "DELIVERY_CONFIRMATION",
        version = 1,
        assignedAt = "2026-10-04T10:00:00",
        paymentMethod = "RAZORPAY",
        paymentStatus = "SUCCESS",
        proofRequired = proofRequired,
        pinLockedUntil = lockedUntil,
    )
}
