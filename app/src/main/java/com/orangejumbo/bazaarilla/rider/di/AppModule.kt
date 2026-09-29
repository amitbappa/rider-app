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
Component   : AppModule
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.di

import com.google.gson.Gson
import com.orangejumbo.bazaarilla.rider.BuildConfig
import com.orangejumbo.bazaarilla.rider.data.RiderApi
import com.orangejumbo.bazaarilla.rider.data.SafeNetworkDiagnosticsInterceptor
import com.orangejumbo.bazaarilla.rider.data.SessionStore
import com.orangejumbo.bazaarilla.rider.location.AndroidRiderLocationRepository
import com.orangejumbo.bazaarilla.rider.location.RiderLocationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun gson(): Gson = Gson()

    @Provides
    @Singleton
    fun riderLocationRepository(implementation: AndroidRiderLocationRepository): RiderLocationRepository = implementation

    @Provides
    @Singleton
    fun authInterceptor(session: SessionStore) = Interceptor { chain ->
        val request = chain.request()
        val public = request.url.encodedPath == "/api/auth/login"
        val token = if (public) null else runBlocking { session.tokenNow() }
        val authenticated = if (token.isNullOrBlank()) request else request.newBuilder()
            .header("Authorization", "Bearer $token")
            .header("X-Bazaarilla-App", "RIDER")
            .build()
        val response = chain.proceed(authenticated)
        if (!public && response.code == 401) runBlocking { session.clear() }
        response
    }

    @Provides
    @Singleton
    fun okHttp(auth: Interceptor, diagnostics: SafeNetworkDiagnosticsInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(auth)
            .apply { if (BuildConfig.DEBUG) addInterceptor(diagnostics) }
            .retryOnConnectionFailure(true)
            .build()

    @Provides
    @Singleton
    fun retrofit(client: OkHttpClient, gson: Gson): Retrofit {
        require(BuildConfig.API_BASE_URL.endsWith('/')) {
            "Bazaarilla Rider API base URL must end with a trailing slash"
        }
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun riderApi(retrofit: Retrofit): RiderApi = retrofit.create(RiderApi::class.java)
}
