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
Component   : RiderApp
Module      : Bazaarilla Rider
============================================================================
*/
package com.orangejumbo.bazaarilla.rider.ui

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.orangejumbo.bazaarilla.rider.model.RiderAccountStatus

private data class BottomDestination(val route: String, val label: String, val icon: ImageVector)
private val bottomDestinations = listOf(
    BottomDestination("home", "Home", Icons.Default.Home),
    BottomDestination("orders", "Orders", Icons.Default.ListAlt),
    BottomDestination("earnings", "Earnings", Icons.Default.AccountBalanceWallet),
    BottomDestination("notifications", "Updates", Icons.Default.Notifications),
    BottomDestination("profile", "Profile", Icons.Default.Person),
)

@Composable
fun RiderApp(deepLink: Uri?, deepLinkEvent: Long = 0, viewModel: RiderViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.resumeTrackingIfActive() }
    when (val session = state.session) {
        SessionState.Loading -> LoadingScreen()
        SessionState.SignedOut -> LoginScreen(state, viewModel::login)
        SessionState.NotRegistered -> RiderApplicationScreen(state, viewModel::apply, viewModel::logout)
        is SessionState.ServerUnavailable -> AccountStatusScreen(
            title = "Unable to verify Rider access",
            message = "Reconnect and retry. Bazaarilla must confirm your current account and verification status before Rider Home can open.",
            onLogout = viewModel::logout,
            actionLabel = "Retry",
            onAction = viewModel::refreshProfile,
        )
        is SessionState.Ready -> when (session.profile.parsedAccountStatus) {
            RiderAccountStatus.PENDING_VERIFICATION -> OfficeVerificationScreen(session.profile, viewModel::logout)
            RiderAccountStatus.SUSPENDED -> AccountStatusScreen(
                title = "Rider access suspended", message = "Delivery access is restricted. Contact Bazaarilla support for help.", onLogout = viewModel::logout,
            )
            RiderAccountStatus.REJECTED -> AccountStatusScreen(
                title = "Application update", message = session.profile.rejectionReason ?: "This Rider application was not approved. Contact support if you need clarification.", onLogout = viewModel::logout,
            )
            RiderAccountStatus.INACTIVE -> AccountStatusScreen(
                title = "Rider account inactive", message = "Operations has marked this Rider account inactive.", onLogout = viewModel::logout,
            )
            RiderAccountStatus.ACTIVE -> if (mayOpenRiderHome(session.profile)) AuthenticatedApp(state, deepLink, deepLinkEvent, viewModel) else LoadingScreen()
        }
    }
}

@Composable
private fun AuthenticatedApp(state: RiderUiState, deepLink: Uri?, deepLinkEvent: Long, viewModel: RiderViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBottomBar = route in bottomDestinations.map { it.route }
    LaunchedEffect(deepLinkEvent) {
        viewModel.refreshDashboard()
        deepLink?.lastPathSegment?.toLongOrNull()?.let { navController.navigate("delivery/$it") }
    }
    Scaffold(
        topBar = { if (!state.online) OfflineBanner() },
        bottomBar = {
            if (showBottomBar) NavigationBar {
                bottomDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = route == destination.route,
                        onClick = { navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        } },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
        snackbarHost = {
            (state.error ?: state.trackingWarning)?.let { error -> Snackbar { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(error, Modifier.weight(1f)); TextButton(onClick = viewModel::clearError) { Text("Dismiss") }
            } } }
        },
    ) { padding ->
        NavHost(navController, "home", Modifier.padding(padding)) {
            composable("home") { HomeScreen(state, viewModel::setOnline) { id -> viewModel.openDelivery(id); navController.navigate("delivery/$id") } }
            composable("orders") { OrdersScreen(state, viewModel::refreshDeliveries) { delivery -> viewModel.selectDelivery(delivery); navController.navigate("delivery/${delivery.id}") } }
            composable("earnings") { EarningsScreen(state, viewModel::loadEarnings) }
            composable("notifications") { NotificationsScreen(state, viewModel::loadNotifications, viewModel::readNotification) }
            composable("profile") { ProfileScreen(state, viewModel::logout) { navController.navigate("support") } }
            composable("delivery/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toLongOrNull()
                LaunchedEffect(id) { id?.let(viewModel::openDeliveryIfNeeded) }
                DeliveryDetailScreen(
                    state,
                    navController::popBackStack,
                    viewModel::transition,
                    viewModel::reject,
                    { id?.let(viewModel::openDelivery) },
                    viewModel::reportIssue,
                    viewModel::startTrackingIfActive,
                    viewModel::trackingPermissionDenied,
                    viewModel::refreshArrivalEligibility,
                )
            }
            composable("support") { SupportScreen(state, navController::popBackStack, viewModel::support) }
        }
    }
}

@Composable
private fun OfflineBanner() {
    Surface(color = MaterialTheme.colorScheme.errorContainer) {
        Text("Offline — actions are disabled until the server can confirm them", Modifier.fillMaxWidth().padding(10.dp), color = MaterialTheme.colorScheme.onErrorContainer)
    }
}
