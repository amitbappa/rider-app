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
Component   : RiderViewModel
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orangejumbo.bazaarilla.rider.data.ConnectivityObserver
import com.orangejumbo.bazaarilla.rider.data.RiderRepository
import com.orangejumbo.bazaarilla.rider.location.RiderLocationRepository
import com.orangejumbo.bazaarilla.rider.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.google.firebase.messaging.FirebaseMessaging
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data object NotRegistered : SessionState
    data class ServerUnavailable(val cachedProfile: RiderProfile?) : SessionState
    data class Ready(val profile: RiderProfile) : SessionState
}

data class RiderUiState(
    val session: SessionState = SessionState.Loading,
    val online: Boolean = true,
    val busy: Boolean = false,
    val pendingOperation: String? = null,
    val error: String? = null,
    val dashboard: Dashboard? = null,
    val deliveries: List<Delivery> = emptyList(),
    val selectedDelivery: Delivery? = null,
    val trackingWarning: String? = null,
    val arrivalEligibility: ArrivalEligibility? = null,
    val earnings: MoneySummary? = null,
    val earningsLoading: Boolean = false,
    val earningsError: String? = null,
    val notifications: List<RiderNotification> = emptyList(),
)

@HiltViewModel
class RiderViewModel @Inject constructor(
    private val repository: RiderRepository,
    connectivity: ConnectivityObserver,
    private val locations: RiderLocationRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(RiderUiState())
    private val deliveryActionGuard = DeliveryActionGuard()
    private val earningsLoader = EarningsLoader(viewModelScope, repository::earnings) { result ->
        mutable.update { it.copy(earnings = result.summary, earningsLoading = result.loading, earningsError = result.error) }
    }
    val state: StateFlow<RiderUiState> = mutable.asStateFlow()

    init {
        viewModelScope.launch { connectivity.online.collect { mutable.update { state -> state.copy(online = it) } } }
        viewModelScope.launch { locations.observeTrackingIssue().collect { issue ->
            mutable.update { it.copy(trackingWarning = issue) }
        } }
        viewModelScope.launch {
            repository.token.collectLatest { token ->
                earningsLoader.clear()
                if (token.isNullOrBlank()) mutable.update { it.copy(session = SessionState.SignedOut, busy = false,
                    dashboard = null, selectedDelivery = null, trackingWarning = null) }
                else refreshProfile()
            }
        }
    }

    fun login(email: String, password: String) = perform("Signing in") {
        require(email.isNotBlank() && password.isNotBlank()) { "Email and password are required" }
        repository.login(email, password)
    }

    fun logout() = viewModelScope.launch {
        locations.stopTracking()
        repository.logout()
    }

    fun refreshProfile() = viewModelScope.launch {
        mutable.update { it.copy(session = SessionState.Loading, error = null) }
        try {
            val profile = repository.profile()
            mutable.update { it.copy(session = SessionState.Ready(profile)) }
            registerCurrentDevice()
            if (profile.parsedAccountStatus == RiderAccountStatus.ACTIVE) refreshDashboard()
        } catch (failure: HttpException) {
            if (failure.code() == 404) mutable.update { it.copy(session = SessionState.NotRegistered) }
            else mutable.update { it.copy(
                session = SessionState.ServerUnavailable(repository.cachedDashboard()?.profile),
                error = "Bazaarilla could not confirm your current Rider access (${failure.code()}).",
                busy = false,
            ) }
        } catch (failure: Throwable) {
            val cached = repository.cachedDashboard()
            mutable.update { it.copy(
                session = SessionState.ServerUnavailable(cached?.profile),
                dashboard = null,
                selectedDelivery = null,
                error = "Reconnect so Bazaarilla can confirm your current Rider access.",
                busy = false,
            ) }
        }
    }

    fun apply(request: RiderApplicationRequest) = perform("Submitting application") {
        val profile = repository.apply(request)
        mutable.update { it.copy(session = SessionState.Ready(profile)) }
        registerCurrentDevice()
    }

    fun refreshDashboard() = perform("Refreshing dashboard", showBusy = false) {
        val dashboard = repository.dashboard()
        mutable.update { it.copy(dashboard = dashboard, session = SessionState.Ready(dashboard.profile)) }
        val active = dashboard.activeDelivery?.takeIf { it.isTrackable }
        val requiredId = locations.requiredTrackingDeliveryId()
        if (active == null) locations.stopTracking()
        else {
            if (requiredId != null && requiredId != active.id) locations.stopTracking()
            locations.startTracking(active.id)
        }
    }

    fun registerCurrentDevice() {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                viewModelScope.launch { runCatching { repository.registerDevice(token) } }
            }
        }
    }

    fun setOnline(online: Boolean) {
        val profile = (state.value.session as? SessionState.Ready)?.profile ?: return
        perform(if (online) "Going online" else "Going offline") {
            val updated = repository.setAvailability(profile, online)
            mutable.update { current -> current.copy(session = SessionState.Ready(updated), dashboard = current.dashboard?.copy(profile = updated)) }
        }
    }

    fun refreshDeliveries() = perform("Loading deliveries", showBusy = false) {
        mutable.update { it.copy(deliveries = repository.deliveries()) }
    }

    fun openDelivery(id: Long) = perform("Loading delivery", showBusy = false) {
        mutable.update { it.copy(selectedDelivery = repository.delivery(id), arrivalEligibility = null) }
    }

    fun openDeliveryIfNeeded(id: Long) {
        if (state.value.selectedDelivery?.id != id) openDelivery(id)
    }

    fun selectDelivery(delivery: Delivery) { mutable.update { it.copy(selectedDelivery = delivery, arrivalEligibility = null) } }

    fun refreshArrivalEligibility(id: Long) = viewModelScope.launch {
        runCatching { repository.arrivalEligibility(id) }.onSuccess { result ->
            mutable.update { current -> if (current.selectedDelivery?.id == id) current.copy(arrivalEligibility = result) else current }
        }.onFailure {
            mutable.update { current -> if (current.selectedDelivery?.id == id) current.copy(arrivalEligibility = null) else current }
        }
    }

    fun startTrackingIfActive() {
        state.value.selectedDelivery?.takeIf { it.isTrackable && locations.requiredTrackingDeliveryId() == it.id }
            ?.let { locations.startTracking(it.id) }
    }

    fun resumeTrackingIfActive() {
        if (state.value.session !is SessionState.Ready) return
        refreshDashboard()
    }

    fun trackingPermissionDenied() {
        mutable.update { it.copy(trackingWarning = "Location permission is needed for active delivery tracking. Allow it from the delivery screen.") }
    }

    fun transition(action: String, proofCode: String? = null, note: String? = null) {
        val delivery = state.value.selectedDelivery ?: return
        if (!deliveryActionGuard.tryAcquire()) return
        perform("Updating delivery") {
            val updated = try { repository.transition(delivery, action, note, proofCode) }
            catch (failure: HttpException) {
                if (action in setOf("arrived-store", "arrived-customer") && failure.code() == 409) {
                    refreshArrivalEligibility(delivery.id)
                    throw IllegalArgumentException("Arrival was not confirmed. Your location check is refreshing; wait for eligibility and retry.")
                }
                if (action == "deliver" && failure.code() in setOf(422, 429)) {
                    val message = deliveryPinErrorMessage(failure.code(), failure.response()?.errorBody()?.string())
                    if (failure.code() == 429) {
                        runCatching { repository.delivery(delivery.id) }.onSuccess { refreshed ->
                            mutable.update { current -> current.copy(
                                selectedDelivery = refreshed,
                                deliveries = current.deliveries.map { if (it.id == refreshed.id) refreshed else it },
                            ) }
                        }
                    }
                    throw IllegalArgumentException(message)
                }
                throw failure
            }
            mutable.update { current -> current.copy(
                selectedDelivery = updated,
                arrivalEligibility = null,
                deliveries = current.deliveries.map { if (it.id == updated.id) updated else it },
            ) }
            if (updated.isTrackable) locations.startTracking(updated.id) else locations.stopTracking()
            refreshDashboard()
        }
    }

    fun reject(reason: String) {
        val delivery = state.value.selectedDelivery ?: return
        if (!deliveryActionGuard.tryAcquire()) return
        perform("Rejecting assignment") {
            val updated = repository.reject(delivery, reason)
            mutable.update { it.copy(selectedDelivery = updated) }
            locations.stopTracking()
            refreshDashboard()
        }
    }

    fun reportIssue(category: String, reason: String, note: String?) {
        val id = state.value.selectedDelivery?.id ?: return
        perform("Sending issue report") { repository.reportIssue(id, category, reason, note) }
    }

    fun loadEarnings(period: String) = earningsLoader.load(period, state.value.online)

    fun loadNotifications() = perform("Loading notifications", showBusy = false) {
        mutable.update { it.copy(notifications = repository.notifications()) }
    }

    fun readNotification(id: String) = perform("Marking notification read", showBusy = false) {
        repository.readNotification(id)
        mutable.update { current -> current.copy(notifications = current.notifications.map { if (it.id == id) it.copy(read = true) else it }) }
    }

    fun support(category: String, description: String) = perform("Sending support request") {
        repository.support(category, description, state.value.selectedDelivery?.id)
    }

    fun clearError() { mutable.update { it.copy(error = null) } }

    private fun perform(label: String, showBusy: Boolean = true, block: suspend () -> Unit) = viewModelScope.launch {
        if (!state.value.online) {
            mutable.update { it.copy(error = "You are offline. Nothing was changed; reconnect and retry.") }
            return@launch
        }
        mutable.update { it.copy(busy = showBusy, pendingOperation = label, error = null) }
        try { block() } catch (failure: Throwable) { fail(failure) }
        finally { mutable.update { it.copy(busy = false, pendingOperation = null) } }
    }

    private fun fail(failure: Throwable) {
        val message = when (failure) {
            is HttpException -> when (failure.code()) {
                401 -> "Your session expired. Please sign in again."
                409 -> "This delivery changed. Refresh and try again."
                else -> "Server request failed (${failure.code()}). No change was confirmed."
            }
            is IllegalArgumentException -> failure.message ?: "Please check the entered details."
            else -> "Could not reach Bazaarilla. No change was confirmed."
        }
        mutable.update { it.copy(error = message, busy = false) }
    }
}

internal fun deliveryPinErrorMessage(status: Int, responseBody: String?): String {
    val backendMessage = responseBody
        ?.let { Regex("\\\"message\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").find(it)?.groupValues?.getOrNull(1) }
        ?.replace("\\n", " ")
        ?.takeIf(String::isNotBlank)
    return when (status) {
        429 -> backendMessage ?: "Too many incorrect PIN attempts. Try again in a few minutes."
        422 -> backendMessage ?: "The delivery PIN was not accepted. Check it with the Customer and try again."
        else -> "Delivery could not be confirmed. Refresh and try again."
    }
}

internal class DeliveryActionGuard(
    private val minimumIntervalNanos: Long = 1_500_000_000L,
    private val clock: () -> Long = System::nanoTime,
) {
    private var lastAcceptedAt = Long.MIN_VALUE

    @Synchronized
    fun tryAcquire(): Boolean {
        val now = clock()
        if (lastAcceptedAt != Long.MIN_VALUE && now - lastAcceptedAt < minimumIntervalNanos) return false
        lastAcceptedAt = now
        return true
    }
}
