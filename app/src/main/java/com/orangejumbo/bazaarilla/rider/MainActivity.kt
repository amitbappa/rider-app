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
Component   : MainActivity
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.orangejumbo.bazaarilla.rider.ui.RiderApp
import com.orangejumbo.bazaarilla.rider.location.RiderAppVisibility
import com.orangejumbo.bazaarilla.rider.ui.theme.BazaarillaRiderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val pendingDeepLink = mutableStateOf(DeepLinkRequest())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        acceptDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            val request = pendingDeepLink.value
            BazaarillaRiderTheme { RiderApp(request.uri, request.sequence) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        acceptDeepLink(intent)
    }

    override fun onResume() {
        RiderAppVisibility.resumed = true
        super.onResume()
    }

    override fun onPause() {
        RiderAppVisibility.resumed = false
        super.onPause()
    }

    private fun acceptDeepLink(intent: Intent?) {
        val current = pendingDeepLink.value
        pendingDeepLink.value = DeepLinkRequest(intent?.data, current.sequence + 1)
    }

    private data class DeepLinkRequest(val uri: Uri? = null, val sequence: Long = 0)
}
