package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.location.TrackingStartResult
import com.orangejumbo.bazaarilla.rider.location.trackingStartResult
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackingStartupPolicyTest {
    @Test fun `missing permission blocks new service`() {
        assertEquals(TrackingStartResult.PERMISSION_REQUIRED,
            trackingStartResult(false, true, true, false))
    }

    @Test fun `disabled device location blocks new service`() {
        assertEquals(TrackingStartResult.LOCATION_DISABLED,
            trackingStartResult(true, false, true, false))
    }

    @Test fun `background app defers new service even with permission`() {
        assertEquals(TrackingStartResult.APP_NOT_VISIBLE,
            trackingStartResult(true, true, false, false))
    }

    @Test fun `visible app can start with permission and location enabled`() {
        assertEquals(TrackingStartResult.STARTED,
            trackingStartResult(true, true, true, false))
    }

    @Test fun `existing service may continue when app backgrounds or screen locks`() {
        assertEquals(TrackingStartResult.STARTED,
            trackingStartResult(true, true, false, true))
    }
}
