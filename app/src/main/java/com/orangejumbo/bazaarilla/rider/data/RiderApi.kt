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
Component   : RiderApi
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.data

import com.orangejumbo.bazaarilla.rider.model.*
import retrofit2.http.*

interface RiderApi {
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequest): LoginResponse
    @GET("api/rider/me") suspend fun profile(): RiderProfile
    @POST("api/rider/applications") suspend fun apply(@Body request: RiderApplicationRequest): RiderProfile
    @PATCH("api/rider/availability") suspend fun availability(@Body request: AvailabilityRequest): RiderProfile
    @GET("api/rider/dashboard") suspend fun dashboard(): Dashboard
    @GET("api/rider/deliveries") suspend fun deliveries(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30,
        @Query("sort") sort: String = "assignedAt,desc",
    ): PageResponse<Delivery>
    @GET("api/rider/deliveries/{id}") suspend fun delivery(@Path("id") id: Long): Delivery
    @POST("api/rider/deliveries/{id}/{action}") suspend fun action(
        @Path("id") id: Long,
        @Path("action") action: String,
        @Body request: DeliveryActionRequest,
    ): Delivery
    @POST("api/rider/deliveries/{id}/cash-collection") suspend fun collectCash(
        @Path("id") id: Long,
        @Body request: CashCollectionRequest,
    ): Delivery
    @POST("api/rider/deliveries/{id}/issues") suspend fun reportIssue(
        @Path("id") id: Long,
        @Body request: DeliveryIssueRequest,
    )
    @POST("api/rider/location") suspend fun uploadLocation(@Body request: LocationUpload)
    @GET("api/rider/earnings/summary") suspend fun earnings(@Query("period") period: String): MoneySummary
    @GET("api/rider/notifications") suspend fun notifications(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageResponse<RiderNotification>
    @PATCH("api/rider/notifications/{id}/read") suspend fun readNotification(@Path("id") id: String)
    @POST("api/rider/devices") suspend fun registerDevice(@Body request: DeviceRegistrationRequest): DeviceRegistrationResponse
    @POST("api/rider/support") suspend fun createSupportCase(@Body request: SupportRequest)
}
