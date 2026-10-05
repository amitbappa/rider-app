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
Component   : RiderScreens
Module      : Bazaarilla Rider
============================================================================
*/
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.orangejumbo.bazaarilla.rider.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.orangejumbo.bazaarilla.rider.model.*
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDateTime
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }

@Composable
fun LoginScreen(state: RiderUiState, onLogin: (String, String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Bazaarilla", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
        Text("Rider Partner", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(20.dp))
        Button({ onLogin(email, password) }, Modifier.fillMaxWidth().height(52.dp), enabled = !state.busy) {
            if (state.busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Sign in")
        }
        Text(
            "Use your existing Bazaarilla account. Rider access is verified separately.",
            Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodySmall,
        )
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp)) }
    }
}

@Composable
fun RiderApplicationScreen(state: RiderUiState, onApply: (RiderApplicationRequest) -> Unit, onLogout: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }; var mobile by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }; var emergency by rememberSaveable { mutableStateOf("") }
    var vehicleType by rememberSaveable { mutableStateOf("BIKE") }; var vehicleNumber by rememberSaveable { mutableStateOf("") }
    var licence by rememberSaveable { mutableStateOf("") }; var identityLastFour by rememberSaveable { mutableStateOf("") }
    var upi by rememberSaveable { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Apply as a Bazaarilla Rider", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("This account is not registered as a Bazaarilla Rider. Complete the details below for operations review.")
        }
        item { FormField("Full name", name) { name = it }; FormField("Mobile", mobile) { mobile = it }; FormField("Current address", address) { address = it }; FormField("Emergency contact (optional)", emergency) { emergency = it } }
        item {
            Text("Vehicle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("BIKE", "SCOOTER", "BICYCLE").forEachIndexed { index, value ->
                    SegmentedButton(selected = vehicleType == value, onClick = { vehicleType = value }, shape = SegmentedButtonDefaults.itemShape(index, 3)) { Text(value.lowercase().replaceFirstChar(Char::uppercase)) }
                }
            }
            FormField("Vehicle number", vehicleNumber) { vehicleNumber = it.uppercase() }
            FormField("Driving licence number (if required)", licence) { licence = it.uppercase() }
        }
        item {
            Text("Identity and payout", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("For safety, only the last four characters of your identity document are collected here.", style = MaterialTheme.typography.bodySmall)
            FormField("Identity document last 4", identityLastFour) { identityLastFour = it.take(4) }
            FormField("Payout UPI ID (optional)", upi) { upi = it }
        }
        item {
            Button(
                onClick = { onApply(RiderApplicationRequest(name, mobile, null, address, emergency.ifBlank { null }, vehicleType, vehicleNumber, licence.ifBlank { null }, "GOVERNMENT_ID", identityLastFour.ifBlank { null }, upi.ifBlank { null })) },
                Modifier.fillMaxWidth().height(52.dp), enabled = !state.busy && name.isNotBlank() && mobile.isNotBlank() && address.isNotBlank() && vehicleNumber.isNotBlank(),
            ) { Text(if (state.busy) "Submitting…" else "Submit application") }
            TextButton(onClick = onLogout, Modifier.fillMaxWidth()) { Text("Use another account") }
        }
    }
}

@Composable
private fun FormField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text(label) }, singleLine = label != "Current address")
}

@Composable
fun AccountStatusScreen(title: String, message: String, onLogout: () -> Unit,
                        actionLabel: String? = null, onAction: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.VerifiedUser, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
        Text(title, Modifier.padding(top = 20.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(message, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
        actionLabel?.let { Button(onAction, Modifier.fillMaxWidth().padding(top = 24.dp)) { Text(it) } }
        OutlinedButton(onLogout, Modifier.padding(top = 24.dp)) { Text("Sign out") }
    }
}

@Composable
fun OfficeVerificationScreen(profile: RiderProfile, onLogout: () -> Unit) {
    val presentation = officeVerificationPresentation(profile)
    var showDocuments by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    if (showDocuments) {
        RequiredDocumentsScreen(profile, onBack = { showDocuments = false }, onLogout = onLogout)
        return
    }
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.VerifiedUser, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
        Text(presentation.title, Modifier.padding(top = 20.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(presentation.message, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
        Text("Status: ${presentation.statusLabel}", Modifier.fillMaxWidth().padding(top = 18.dp), fontWeight = FontWeight.Bold)
        presentation.reason?.let { Text("Reason: $it", Modifier.fillMaxWidth().padding(top = 12.dp), color = MaterialTheme.colorScheme.error) }
        presentation.action?.let { action ->
            Button({
                if (action == "Contact Support") {
                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@orangejumbo.com?subject=Bazaarilla%20Rider%20verification")))
                } else showDocuments = true
            }, Modifier.fillMaxWidth().padding(top = 24.dp)) { Text(action) }
        }
        OutlinedButton(onLogout, Modifier.padding(top = 12.dp)) { Text("Sign out") }
    }
}

@Composable
fun RequiredDocumentsScreen(profile: RiderProfile, onBack: () -> Unit, onLogout: () -> Unit) {
    val documents = buildList {
        add("Original identity proof submitted with your application")
        add("Mobile phone used for registration")
        if (profile.drivingLicenceRequired()) add("Original driving licence")
        if (!profile.vehicleNumber.isNullOrBlank()) add("Original vehicle registration/document, where applicable")
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text("Back") }
        Text("Documents to bring", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Bring the original documents already associated with your Bazaarilla Rider application to the OrangeJumbo office.", Modifier.padding(vertical = 16.dp))
        documents.forEach { Text("• $it", Modifier.padding(vertical = 7.dp)) }
        Text("Requirements depend on your vehicle and submitted application. Staff may ask for clarification of existing details.", Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onLogout, Modifier.fillMaxWidth().padding(top = 24.dp)) { Text("Sign out") }
    }
}

private fun RiderProfile.drivingLicenceRequired(): Boolean = !drivingLicenceNumberForDisplay().isNullOrBlank()
private fun RiderProfile.drivingLicenceNumberForDisplay(): String? = if (vehicleType in setOf("BIKE", "SCOOTER", "MOTORCYCLE", "CAR")) "required" else null

@Composable
fun HomeScreen(state: RiderUiState, onAvailability: (Boolean) -> Unit, onDelivery: (Long) -> Unit) {
    val dashboard = state.dashboard
    val profile = dashboard?.profile ?: (state.session as? SessionState.Ready)?.profile
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column { Text("Bazaarilla Rider", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary); Text("Hello, ${profile?.displayName.orEmpty()}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                FilterChip(
                    selected = profile?.parsedAvailability != RiderAvailability.OFFLINE,
                    onClick = { onAvailability(profile?.parsedAvailability == RiderAvailability.OFFLINE) },
                    label = { Text(profile?.availabilityStatus ?: "OFFLINE") },
                    leadingIcon = { Icon(Icons.Default.Circle, null, Modifier.size(12.dp)) },
                    enabled = !state.busy,
                )
            }
        }
        dashboard?.activeDelivery?.let { delivery -> item {
            ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) {
                Text("Active Delivery", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("#${delivery.orderNumber}", style = MaterialTheme.typography.headlineSmall)
                Text("${delivery.storeName.orEmpty()} → Customer", Modifier.padding(vertical = 6.dp))
                Text(delivery.deliveryProviderName ?: "Bazaarilla", style = MaterialTheme.typography.bodySmall)
                Text(if (delivery.isCod) "${money(delivery.amount)} COD" else "PAID ONLINE · Do not collect cash", fontWeight = FontWeight.Bold)
                Button({ onDelivery(delivery.id) }, Modifier.fillMaxWidth().padding(top = 14.dp)) { Text("Continue delivery") }
            } }
        } }
        item {
            Text("Today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Deliveries", "${dashboard?.completedToday ?: 0}", Modifier.weight(1f))
                MetricCard("Earnings", money(dashboard?.earningsToday), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Cash collected", money(dashboard?.cashCollectedToday), Modifier.weight(1f))
                MetricCard("To settle", money(dashboard?.cashOutstanding), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier) = OutlinedCard(modifier) {
    Column(Modifier.padding(14.dp)) { Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp); Text(label, style = MaterialTheme.typography.bodySmall) }
}

@Composable
fun OrdersScreen(state: RiderUiState, onLoad: () -> Unit, onOpen: (Delivery) -> Unit) {
    LaunchedEffect(Unit) { onLoad() }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Deliveries", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        if (state.deliveries.isEmpty()) item { EmptyMessage("No delivery assignments yet") }
        items(state.deliveries, key = Delivery::id) { DeliveryCard(it) { onOpen(it) } }
    }
}

@Composable
private fun DeliveryCard(delivery: Delivery, onOpen: () -> Unit) = ElevatedCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
    Column(Modifier.padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Text("#${delivery.orderNumber}", fontWeight = FontWeight.Bold); StatusPill(delivery.status) }
        Text(delivery.storeName.orEmpty(), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.titleMedium)
        Text(delivery.deliveryAddress?.display().orEmpty(), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("Delivery provider: ${delivery.deliveryProviderName ?: "Bazaarilla"}", style = MaterialTheme.typography.bodySmall)
        Text(if (delivery.isCod) "COD · Collect ${money(delivery.amount)}" else "PAID ONLINE · Do not collect cash", Modifier.padding(top = 8.dp), fontWeight = FontWeight.SemiBold)
        if (delivery.deliveredAt != null) {
            Text("Completed ${delivery.deliveredAt.replace('T', ' ').take(16)} · Earning ${money(delivery.riderEarning)}", style = MaterialTheme.typography.bodySmall)
            if (delivery.isCod) Text("COD collected ${money(delivery.codCollected)}", style = MaterialTheme.typography.bodySmall)
        } else {
            Text("Assigned ${delivery.assignedAt.replace('T', ' ').take(16)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatusPill(value: String) = Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
    Text(value.replace('_', ' ').lowercase().replaceFirstChar(Char::uppercase), Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
}

@Composable
fun DeliveryDetailScreen(
    state: RiderUiState,
    onBack: () -> Unit,
    onTransition: (String, String?, String?) -> Unit,
    onReject: (String) -> Unit,
    onRefresh: () -> Unit,
    onIssue: (String, String, String?) -> Unit,
    onTrackingAllowed: () -> Unit,
    onTrackingDenied: () -> Unit,
    onArrivalRefresh: (Long) -> Unit,
) {
    val delivery = state.selectedDelivery
    var showReject by remember { mutableStateOf(false) }; var showIssue by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val locationEnabled = rememberLocationEnabled()
    var permissionRequested by rememberSaveable(delivery?.id) { mutableStateOf(false) }
    val permissions = arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
    fun hasLocationPermission() = permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) onTrackingAllowed() else onTrackingDenied()
    }
    fun startOrRequestTracking() {
        if (delivery?.isTrackable != true || !locationEnabled) return
        if (hasLocationPermission()) onTrackingAllowed()
        else if (!permissionRequested) {
            permissionRequested = true
            permissionLauncher.launch(permissions)
        }
    }
    LaunchedEffect(delivery?.id, delivery?.isTrackable, locationEnabled) {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) startOrRequestTracking()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { startOrRequestTracking() }
    LaunchedEffect(delivery?.id, delivery?.status) {
        val current = delivery ?: return@LaunchedEffect
        if (current.parsedStatus !in setOf(DeliveryStatus.TO_RESTAURANT, DeliveryStatus.TO_CUSTOMER)) return@LaunchedEffect
        while (true) { onArrivalRefresh(current.id); delay(5_000) }
    }
    if (delivery == null) { LoadingScreen(); return }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TopAppBar(title = { Text("Delivery #${delivery.orderNumber}") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } }) }
        item { Column(Modifier.padding(horizontal = 18.dp)) {
            StatusPill(delivery.status)
            if (delivery.isTrackable && !locationEnabled) {
                ElevatedCard(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Location is turned off", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        Text("Turn on device location to share your position during this active delivery.")
                        TextButton(
                            onClick = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                            modifier = Modifier.align(Alignment.End),
                        ) { Text("Open location settings") }
                    }
                }
            }
            if (delivery.isTrackable && !hasLocationPermission()) {
                ElevatedCard(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Location permission needed", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        Text("Allow location while using Bazaarilla Rider to track this delivery.")
                        TextButton(onClick = { permissionRequested = false; startOrRequestTracking() }) { Text("Allow location") }
                    }
                }
            }
            AddressCard("Pickup", delivery.storeName.orEmpty(), delivery.pickupAddress, Icons.Default.Store)
            AddressCard("Customer", delivery.deliveryAddress?.name.orEmpty(), delivery.deliveryAddress, Icons.Default.LocationOn)
            NavigationActions(delivery)
        } }
        item { PaymentCard(delivery, onRefresh, state.busy) }
        item { Column(Modifier.padding(horizontal = 18.dp)) {
            if (delivery.parsedStatus in setOf(DeliveryStatus.TO_RESTAURANT, DeliveryStatus.TO_CUSTOMER)) {
                val eligibility = state.arrivalEligibility
                Text(eligibility?.guidance() ?: "Checking your current location…",
                    color = if (eligibility?.eligible == true) Color(0xFF177D43) else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium)
                eligibility?.let { value -> Text("Arrival radius: ${value.radiusMeters} m · GPS accuracy: ${value.accuracyMeters?.toInt()?.let { "±$it m" } ?: "—"} · Location age: ${value.locationAgeSeconds?.let { "$it s" } ?: "—"}",
                    style = MaterialTheme.typography.bodySmall) }
            }
            PrimaryDeliveryAction(delivery, state.busy || !state.online, state.arrivalEligibility, onTransition)
            if (delivery.parsedStatus == DeliveryStatus.ASSIGNED) TextButton({ showReject = true }, Modifier.fillMaxWidth()) { Text("Reject assignment") }
            OutlinedButton({ showIssue = true }, Modifier.fillMaxWidth()) { Icon(Icons.Default.ReportProblem, null); Spacer(Modifier.width(8.dp)); Text("Report an issue") }
            if (state.pendingOperation != null) Text("Pending server confirmation: ${state.pendingOperation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
        } }
    }
    if (showReject) ChoiceDialog("Reject assignment", listOf("TOO_FAR", "VEHICLE_ISSUE", "UNAVAILABLE", "CURRENT_DELIVERY_CONFLICT", "EMERGENCY", "OTHER"), { showReject = false }) { onReject(it); showReject = false }
    if (showIssue) ChoiceDialog("Report delivery issue", listOf("STORE_CLOSED", "ORDER_NOT_READY", "EXCESSIVE_WAITING", "PACKAGE_ISSUE", "CUSTOMER_UNREACHABLE", "INCORRECT_ADDRESS", "CUSTOMER_REFUSED_DELIVERY", "CUSTOMER_REFUSED_COD", "CUSTOMER_CLAIMS_ALREADY_PAID", "AMOUNT_MISMATCH", "CASH_COLLECTED_ORDER_CANCELLED", "PAYMENT_STATE_INCORRECT", "VEHICLE_PROBLEM", "EMERGENCY", "OTHER"), { showIssue = false }) { onIssue("DELIVERY", it, null); showIssue = false }
}

@Composable
private fun rememberLocationEnabled(): Boolean {
    val context = LocalContext.current
    val locationManager = remember(context) { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    fun currentValue(): Boolean = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    var enabled by remember { mutableStateOf(currentValue()) }
    DisposableEffect(context, locationManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receivedContext: Context?, intent: Intent?) {
                enabled = currentValue()
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION),
            ContextCompat.RECEIVER_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return enabled
}

@Composable
private fun AddressCard(label: String, name: String, address: Address?, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary); Column(Modifier.padding(start = 12.dp)) { Text(label, style = MaterialTheme.typography.labelMedium); Text(name, fontWeight = FontWeight.Bold); Text(address?.display().orEmpty()) }
    }
}

@Composable
private fun NavigationActions(delivery: Delivery) {
    val context = LocalContext.current
    val pickupDestination = delivery.pickupAddress?.navigationDestination()
    val customerDestination = delivery.deliveryAddress?.navigationDestination()
    fun navigate(destination: NavigationDestination) {
        val target = when (destination) {
            is NavigationDestination.Coordinates -> "${destination.latitude},${destination.longitude}"
            is NavigationDestination.AddressQuery -> Uri.encode(destination.address)
        }
        val google = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$target")).setPackage("com.google.android.apps.maps")
        val fallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$target"))
        runCatching { context.startActivity(google) }.getOrElse { context.startActivity(fallback) }
    }
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton({ pickupDestination?.let(::navigate) }, Modifier.weight(1f), enabled = pickupDestination != null) { Text("Navigate to store") }
        OutlinedButton({ customerDestination?.let(::navigate) }, Modifier.weight(1f), enabled = customerDestination != null) { Text("Navigate to customer") }
    }
    if (pickupDestination == null) Text("Pickup location is unavailable. Contact support before travelling.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    if (customerDestination == null) Text("Customer location is unavailable. Contact support before travelling.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    Text("Navigation and road ETA are provided by the selected maps app.", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun PaymentCard(delivery: Delivery, onRefresh: () -> Unit, busy: Boolean) = ElevatedCard(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
    Column(Modifier.padding(16.dp)) {
        Text("Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Order total: ${money(delivery.amount)}")
        if (delivery.orderStatus == "CANCELLED") {
            Text("Cancelled — no cash collection required", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        } else if (delivery.paymentStatus in setOf("REFUND_PENDING", "REFUNDED", "REFUND_FAILED")) {
            Text(when (delivery.paymentStatus) { "REFUND_PENDING" -> "Refund initiated"; "REFUNDED" -> "Refund completed"; else -> "Refund requires Admin review" }, fontWeight = FontWeight.Bold)
            Text("Refunds are handled by Bazaarilla operations; Riders cannot issue them.")
        } else if (delivery.isCod) {
            Text("Cash on delivery", fontWeight = FontWeight.Bold)
            Text("Amount to collect: ${money(delivery.amount)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            if (delivery.parsedStatus == DeliveryStatus.PAYMENT_PENDING) {
                if (delivery.paymentStatus == "SUCCESS") {
                    Text("Cash collection confirmed by Bazaarilla operations.", color = Color(0xFF177D43), fontWeight = FontWeight.Bold)
                } else {
                    Text("Awaiting Bazaarilla Admin confirmation. Do not mark this delivery complete yet.", fontWeight = FontWeight.Bold)
                    OutlinedButton(onRefresh, Modifier.fillMaxWidth().padding(top = 10.dp), enabled = !busy) {
                        Text("Refresh payment status")
                    }
                }
            }
        } else { Text("PAID ONLINE", color = Color(0xFF177D43), fontWeight = FontWeight.Bold); Text("Do not collect cash") }
    }
}

@Composable
private fun PrimaryDeliveryAction(delivery: Delivery, busy: Boolean, arrival: ArrivalEligibility?, onTransition: (String, String?, String?) -> Unit) {
    var proof by rememberSaveable(delivery.id) { mutableStateOf("") }
    val action = when (delivery.parsedStatus) {
        DeliveryStatus.ASSIGNED -> "accept" to "Accept delivery"
        DeliveryStatus.ACCEPTED -> "to-restaurant" to "Start trip to store"
        DeliveryStatus.TO_RESTAURANT -> "arrived-store" to "Reached store"
        DeliveryStatus.ARRIVED_RESTAURANT -> "waiting" to "Order not ready — start waiting"
        DeliveryStatus.WAITING_FOR_ORDER -> "pickup" to "Confirm pickup"
        DeliveryStatus.PICKED_UP -> "to-customer" to "Start trip to customer"
        DeliveryStatus.TO_CUSTOMER -> "arrived-customer" to "Reached customer"
        DeliveryStatus.ARRIVED_CUSTOMER -> if (delivery.isCod) "payment-pending" to "Proceed to cash collection" else "confirmation" to "Confirm handoff"
        DeliveryStatus.PAYMENT_PENDING -> codPaymentPendingAction(delivery.paymentStatus)
        DeliveryStatus.DELIVERY_CONFIRMATION -> "deliver" to "Complete delivery"
        else -> null
    }
    if (delivery.parsedStatus == DeliveryStatus.DELIVERY_CONFIRMATION && delivery.proofRequired) {
        val pinLocked = isDeliveryPinLockActive(delivery.pinLockedUntil)
        OutlinedTextField(
            value = proof,
            onValueChange = { proof = normalizeDeliveryPinInput(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("6-digit customer delivery PIN") },
            supportingText = {
                Text(if (!pinLocked) "Ask the Customer for the PIN shown in their app."
                    else "PIN attempts are temporarily locked. Wait before retrying.")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
        )
    } else if (delivery.parsedStatus == DeliveryStatus.DELIVERY_CONFIRMATION) {
        Text("Delivery PIN requirement overridden by Bazaarilla Admin.", style = MaterialTheme.typography.bodySmall)
    }
    action?.let { (endpoint, label) -> Button(
        { onTransition(endpoint, proof.takeIf(::isDeliveryPinFormatValid), null) }, Modifier.fillMaxWidth().height(52.dp),
        enabled = !busy && (endpoint !in setOf("arrived-store", "arrived-customer") || arrival?.eligible == true)
            && canCompleteDelivery(delivery, proof),
    ) { Text(label) } }
}

internal fun normalizeDeliveryPinInput(value: String): String = value.filter(Char::isDigit).take(6)

internal fun isDeliveryPinFormatValid(value: String): Boolean = value.length == 6 && value.all(Char::isDigit)

internal fun isDeliveryPinLockActive(value: String?, now: LocalDateTime = LocalDateTime.now()): Boolean =
    value?.let { encoded -> runCatching { LocalDateTime.parse(encoded).isAfter(now) }.getOrDefault(true) } ?: false

internal fun canCompleteDelivery(delivery: Delivery, proof: String): Boolean =
    delivery.parsedStatus != DeliveryStatus.DELIVERY_CONFIRMATION ||
        (!delivery.proofRequired || (isDeliveryPinFormatValid(proof) && !isDeliveryPinLockActive(delivery.pinLockedUntil)))

internal fun codPaymentPendingAction(paymentStatus: String?): Pair<String, String>? =
    if (paymentStatus == "SUCCESS") {
        "confirm-delivery" to "Continue to delivery confirmation"
    } else {
        null
    }

@Composable
private fun ChoiceDialog(title: String, choices: List<String>, onDismiss: () -> Unit, onChoice: (String) -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Column(Modifier.verticalScroll(rememberScrollState())) { choices.forEach { choice -> TextButton({ onChoice(choice) }, Modifier.fillMaxWidth()) { Text(choice.replace('_', ' ').lowercase().replaceFirstChar(Char::uppercase)) } } } }, confirmButton = {}, dismissButton = { TextButton(onDismiss) { Text("Cancel") } })
}

@Composable
fun EarningsScreen(state: RiderUiState, onLoad: (String) -> Unit) {
    var period by rememberSaveable { mutableStateOf("TODAY") }; LaunchedEffect(period) { onLoad(period) }
    val summary = state.earnings
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Earnings & cash", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(vertical = 16.dp)) { listOf("TODAY", "WEEK", "MONTH").forEachIndexed { index, item -> SegmentedButton(selected = period == item, onClick = { period = item }, shape = SegmentedButtonDefaults.itemShape(index, 3)) { Text(item.lowercase().replaceFirstChar(Char::uppercase)) } } }
        MoneyRow("Delivery earnings", summary?.deliveryEarnings); MoneyRow("Incentives", summary?.incentives); MoneyRow("Adjustments", summary?.adjustments); HorizontalDivider(); MoneyRow("Total earnings", summary?.totalEarnings, true)
        Text("Cash custody", Modifier.padding(top = 28.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        MoneyRow("Collected", summary?.cashCollected); MoneyRow("Already settled", summary?.cashSettled); MoneyRow("Pending settlement", summary?.cashOutstanding, true)
        summary?.payoutStatus?.let { Text("Latest payout: $it${summary.payoutReference?.let { reference -> " · $reference" }.orEmpty()}", Modifier.padding(top = 16.dp)) }
        Text("COD cash is separate from Rider earnings and payout.", Modifier.padding(top = 18.dp), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable private fun MoneyRow(label: String, amount: BigDecimal?, strong: Boolean = false) = Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween) { Text(label, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal); Text(money(amount), fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal) }

@Composable
fun NotificationsScreen(state: RiderUiState, onLoad: () -> Unit, onRead: (String) -> Unit) {
    LaunchedEffect(Unit) { onLoad() }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Notifications", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        if (state.notifications.isEmpty()) item { EmptyMessage("No Rider notifications") }
        items(state.notifications, key = RiderNotification::id) { notification -> OutlinedCard(Modifier.fillMaxWidth().clickable { if (!notification.read) onRead(notification.id) }) { Column(Modifier.padding(14.dp)) { Text(notification.title, fontWeight = if (notification.read) FontWeight.Normal else FontWeight.Bold); Text(notification.body); Text(notification.createdAt.replace('T', ' ').take(16), style = MaterialTheme.typography.bodySmall) } } }
    }
}

@Composable
fun ProfileScreen(state: RiderUiState, onLogout: () -> Unit, onSupport: () -> Unit) {
    val profile = (state.session as? SessionState.Ready)?.profile ?: return
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Icon(Icons.Default.AccountCircle, null, Modifier.size(84.dp).padding(top = 16.dp), tint = MaterialTheme.colorScheme.primary)
        Text(profile.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(profile.mobile ?: profile.email)
        ProfileRow("Rider ID", profile.riderCode ?: "BZ-R-${profile.id ?: "—"}"); ProfileRow("Status", profile.accountStatus); ProfileRow("Availability", profile.availabilityStatus); ProfileRow("Vehicle", listOfNotNull(profile.vehicleType, profile.vehicleNumber).joinToString(" · ")); ProfileRow("KYC", profile.kycStatus ?: "PENDING")
        OutlinedButton(onSupport, Modifier.fillMaxWidth().padding(top = 24.dp)) { Icon(Icons.Default.SupportAgent, null); Spacer(Modifier.width(8.dp)); Text("Help & support") }
        TextButton(onLogout, Modifier.fillMaxWidth()) { Text("Sign out") }
    }
}

@Composable private fun ProfileRow(label: String, value: String) = Row(Modifier.fillMaxWidth().padding(top = 12.dp), Arrangement.SpaceBetween) { Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(value, fontWeight = FontWeight.Medium) }

@Composable
fun SupportScreen(state: RiderUiState, onBack: () -> Unit, onSend: (String, String) -> Unit) {
    var category by rememberSaveable { mutableStateOf("ORDER_PROBLEM") }; var description by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Help & support") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } })
        Column(Modifier.padding(18.dp)) {
            Text("Category", fontWeight = FontWeight.Bold)
            val categories = listOf("ORDER_PROBLEM", "PAYMENT_PROBLEM", "CUSTOMER_PROBLEM", "STORE_PROBLEM", "APP_GPS_PROBLEM", "SETTLEMENT_PROBLEM", "EMERGENCY")
            categories.forEach { item -> FilterChip(category == item, { category = item }, { Text(item.replace('_', ' ').lowercase().replaceFirstChar(Char::uppercase)) }, Modifier.padding(end = 6.dp)) }
            OutlinedTextField(description, { description = it.take(1000) }, Modifier.fillMaxWidth().height(150.dp), label = { Text("Describe the problem") })
            Button({ onSend(category, description) }, Modifier.fillMaxWidth().padding(top = 16.dp), enabled = description.isNotBlank() && !state.busy) { Text("Submit support case") }
            Text("For immediate danger, contact local emergency services first.", Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable private fun EmptyMessage(message: String) = Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) { Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant) }

internal fun money(amount: BigDecimal?): String {
    val value = amount ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = if (value.stripTrailingZeros().scale() > 0) 2 else 0
        maximumFractionDigits = 2
    }.format(value)
}
