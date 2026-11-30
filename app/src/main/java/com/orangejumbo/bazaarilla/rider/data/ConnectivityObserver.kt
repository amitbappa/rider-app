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
Component   : ConnectivityObserver
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.data

import com.orangejumbo.bazaarilla.rider.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectivityObserver @Inject constructor(@ApplicationContext context: Context) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val localHealth = DebugLoopbackConnectivity.healthEndpoint(
        BuildConfig.DEBUG, BuildConfig.LOCAL_E2E_CONNECTIVITY_ENABLED, BuildConfig.API_BASE_URL
    )
    val online: Flow<Boolean> = if (localHealth != null) flow {
        while (currentCoroutineContext().isActive) {
            emit(DebugLoopbackConnectivity.reachable(localHealth))
            delay(2_000)
        }
    }.flowOn(Dispatchers.IO).distinctUntilChanged() else callbackFlow {
        fun current() = manager.activeNetwork?.let(manager::getNetworkCapabilities)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(current()) }
            override fun onLost(network: Network) { trySend(current()) }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) { trySend(current()) }
        }
        trySend(current())
        manager.registerDefaultNetworkCallback(callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
