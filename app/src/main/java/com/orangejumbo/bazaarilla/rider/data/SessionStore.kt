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
Component   : SessionStore
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.riderDataStore by preferencesDataStore("rider_session")

@Singleton
class SessionStore @Inject constructor(@ApplicationContext private val context: Context) {
    val token: Flow<String?> = context.riderDataStore.data.map { it[TOKEN] }
    val installationId: Flow<String> = context.riderDataStore.data.map { preferences ->
        preferences[INSTALLATION_ID].orEmpty()
    }
    val cachedDashboard: Flow<String?> = context.riderDataStore.data.map { it[CACHED_DASHBOARD] }

    suspend fun tokenNow(): String? = token.first()
    suspend fun saveToken(value: String) = context.riderDataStore.edit { it[TOKEN] = value }
    suspend fun cacheDashboard(value: String) = context.riderDataStore.edit { it[CACHED_DASHBOARD] = value }
    suspend fun cachedDashboardNow(): String? = cachedDashboard.first()
    suspend fun clear() = context.riderDataStore.edit {
        it.remove(TOKEN)
        it.remove(CACHED_DASHBOARD)
    }
    suspend fun installationIdNow(): String {
        val current = installationId.first()
        if (current.isNotBlank()) return current
        val generated = UUID.randomUUID().toString()
        context.riderDataStore.edit { it[INSTALLATION_ID] = generated }
        return generated
    }

    private companion object {
        val TOKEN = stringPreferencesKey("jwt_token")
        val INSTALLATION_ID = stringPreferencesKey("installation_id")
        val CACHED_DASHBOARD = stringPreferencesKey("cached_dashboard")
    }
}
