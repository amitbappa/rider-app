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
Component   : SafeNetworkDiagnosticsInterceptor
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.data

import android.util.Log
import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SafeNetworkDiagnosticsInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val safeUrl = "${request.url.scheme}://${request.url.host}${request.url.encodedPath}"
        return try {
            chain.proceed(request).also { response ->
                Log.d(TAG, "HTTP ${response.code} ${request.method} $safeUrl")
                if (!response.isSuccessful) {
                    responseErrorMessage(response)?.let { message ->
                        Log.w(TAG, "HTTP error ${response.code} ${request.method} $safeUrl message=$message")
                    }
                }
            }
        } catch (failure: IOException) {
            Log.w(TAG, "Network ${failure.javaClass.simpleName} ${request.method} $safeUrl")
            throw failure
        }
    }

    private fun responseErrorMessage(response: Response): String? = runCatching {
        val body = response.peekBody(MAX_ERROR_BYTES).string()
        val json = JsonParser.parseString(body).asJsonObject
        sequenceOf("message", "error")
            .mapNotNull { key -> json.get(key)?.takeIf { it.isJsonPrimitive }?.asString }
            .firstOrNull()
            ?.replace(Regex("[\\r\\n\\t]+"), " ")
            ?.take(MAX_ERROR_MESSAGE_LENGTH)
            ?.takeIf { it.isNotBlank() }
    }.getOrNull()

    private companion object {
        const val TAG = "BazaarillaNetwork"
        const val MAX_ERROR_BYTES = 16_384L
        const val MAX_ERROR_MESSAGE_LENGTH = 300
    }
}
