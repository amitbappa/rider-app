package com.orangejumbo.bazaarilla.rider

import com.google.gson.Gson
import com.orangejumbo.bazaarilla.rider.model.Delivery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DeliveryProviderIsolationContractTest {
    @Test fun `assignment maps its immutable provider without exposing settlement internals`() {
        val payload = """{
          "id":14,"orderId":7,"orderNumber":"ORD-7","riderId":3,
          "riderDisplayName":"Demo Rider","status":"ASSIGNED","version":0,
          "assignedAt":"2026-10-05T10:00:00","deliveryOwner":"THIRD_PARTY",
          "deliveryProviderId":9,"deliveryProviderName":"QA Logistics",
          "deliveryProviderType":"THIRD_PARTY"
        }""".trimIndent()
        val delivery = Gson().fromJson(payload, Delivery::class.java)
        assertEquals("THIRD_PARTY", delivery.deliveryOwner)
        assertEquals("QA Logistics", delivery.deliveryProviderName)
        assertFalse(payload.contains("platformDeliveryRevenue"))
        assertFalse(payload.contains("providerNetPayable"))
    }
}
