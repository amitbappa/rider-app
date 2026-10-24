package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.data.DebugLoopbackConnectivity
import org.junit.Assert.*
import org.junit.Test
import java.net.InetSocketAddress
import java.net.URI
import com.sun.net.httpserver.HttpServer

class DebugLoopbackConnectivityTest {
    @Test fun releaseNeverUsesLocalConnectivityEvenWhenRequested() {
        assertNull(DebugLoopbackConnectivity.healthEndpoint(false, true, "http://127.0.0.1:18961/"))
    }
    @Test fun debugRequiresExplicitOptIn() {
        assertNull(DebugLoopbackConnectivity.healthEndpoint(true, false, "http://127.0.0.1:18961/"))
    }
    @Test fun onlyExactLoopbackTargetsAreAdmitted() {
        listOf("https://api.example/", "http://127.0.0.1.evil:1/", "http://0.0.0.0:1/", "http://10.0.2.2:1/",
            "http://user@127.0.0.1:1/", "http://127.0.0.1:1/?redirect=outside", "http://127.0.0.1:1/api/", "not a url")
            .forEach { assertNull(it, DebugLoopbackConnectivity.healthEndpoint(true, true, it)) }
        assertEquals(URI("http://127.0.0.1:18961/actuator/health"),
            DebugLoopbackConnectivity.healthEndpoint(true, true, "http://127.0.0.1:18961/"))
    }
    @Test fun localHealthMustActuallyRespondAndRedirectIsNotFollowed() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        var status = 200
        var body = "{\"status\":\"UP\"}"
        server.createContext("/actuator/health") { e ->
            e.responseHeaders.add("Location", "http://example.invalid/")
            val bytes = body.toByteArray(); e.sendResponseHeaders(status, bytes.size.toLong())
            e.responseBody.use { it.write(bytes) }
        }
        server.start()
        val endpoint = URI("http://127.0.0.1:${server.address.port}/actuator/health")
        try {
            assertTrue(DebugLoopbackConnectivity.reachable(endpoint))
            body = "{\"status\":\"DOWN\"}"; assertFalse(DebugLoopbackConnectivity.reachable(endpoint))
            status = 302; assertFalse(DebugLoopbackConnectivity.reachable(endpoint))
        } finally { server.stop(0) }
        assertFalse(DebugLoopbackConnectivity.reachable(endpoint))
        assertFalse(DebugLoopbackConnectivity.reachable(URI("http://example.invalid/actuator/health")))
    }
}
