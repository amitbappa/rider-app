package com.orangejumbo.bazaarilla.rider.data

import java.net.HttpURLConnection
import java.net.URI

/** Explicit local debug transport only. It never grants authentication or confirms a financial action. */
internal object DebugLoopbackConnectivity {
    fun healthEndpoint(debug: Boolean, enabled: Boolean, baseUrl: String): URI? {
        if (!debug || !enabled) return null
        val uri = runCatching { URI(baseUrl) }.getOrNull() ?: return null
        if (uri.scheme != "http" || uri.host !in setOf("127.0.0.1", "localhost") || uri.port !in 1..65535 ||
            uri.rawUserInfo != null || uri.rawQuery != null || uri.rawFragment != null || uri.path != "/") return null
        return uri.resolve("actuator/health")
    }

    fun reachable(endpoint: URI): Boolean {
        // Revalidate even internal callers; redirects cannot escape the loopback restriction.
        if (healthEndpoint(true, true, endpoint.resolve("/").toString())?.equals(endpoint) != true) return false
        return runCatching {
            val connection = endpoint.toURL().openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 1_000
                connection.readTimeout = 1_000
                connection.instanceFollowRedirects = false
                connection.requestMethod = "GET"
                connection.responseCode == 200 && connection.inputStream.bufferedReader().use {
                    "\"status\":\"UP\"" in generateSequence { it.read().takeIf { code -> code >= 0 }?.toChar() }.take(4_096).joinToString("").filterNot(Char::isWhitespace)
                }
            } finally { connection.disconnect() }
        }.getOrDefault(false)
    }
}
