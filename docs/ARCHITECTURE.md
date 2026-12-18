# Bazaarilla Rider Architecture

## Scope

Bazaarilla Rider is a separate Android application at `/home/amit/AndroidStudioProjects/thinking/Rider/BazaarillaRider` with application ID `com.orangejumbo.bazaarilla.rider`. It consumes additive APIs in Order-Backend. The existing Customer OrderApplication remains unchanged.

## Android

The app is a single maintainable module using Kotlin, Jetpack Compose, Material 3, MVVM, Hilt, Retrofit/OkHttp, Coroutines/StateFlow, DataStore, Navigation Compose, Firebase Messaging, and Google Play Services Location.

- `RiderViewModel` owns screen state and makes repository operations explicit.
- `RiderRepository` is the application/data boundary. No screen calls Retrofit directly.
- `SessionStore` persists JWT, installation identity, and the last server-confirmed dashboard snapshot in DataStore. The snapshot is read-only while offline and is cleared on logout/session expiry.
- `RiderLocationRepository` controls a foreground location service independent of Retrofit capture logic.
- `ConnectivityObserver` drives the offline banner and blocks unconfirmed mutations.
- Transaction screens are outside the bottom-navigation route set, so bottom navigation visibility is centralized.

## Standard Rider development

Follow **Git pull → Open project → Build → Run → Test**. [Shared development standard](https://github.com/amitbappa/Order-Backend/blob/master/docs/project/DEVELOPMENT_WORKFLOW.md)

1. Update the canonical Rider checkout. Use a fast-forward-only pull on a clean baseline branch.
2. Open the project root in Android Studio and select the standard `app` Debug target (`com.orangejumbo.bazaarilla.rider`).
3. Build `:app:assembleDebug` with the Gradle wrapper. Set `-PBAZAARILLA_RIDER_DEBUG_API_BASE_URL=<approved-https-origin>/` in a project-local Gradle run configuration, using the approved origin with a trailing slash.
4. Run the resulting Debug APK on an approved device using the intended Rider environment and synthetic account.
5. Run the affected unit, lint and device checks. Record the target and environment.

Use the existing isolated loopback procedure when local E2E connectivity is in scope. Release uses the separate `BAZAARILLA_RIDER_API_BASE_URL` setting and the approved signing and deployment procedure.

## Backend

Spring Boot remains the source of truth. Flyway V17 adds Rider account, operational, financial, device-routing, issue, and location structures without removing or renaming customer-facing fields or endpoints.

The existing `User` remains the authenticated identity. `RiderProfile` is an optional capability owned by that user. Existing JWT authentication is reused because the platform has no production OTP service.

## Admin

The existing React/Vite Admin design is extended in its Riders screen. It supports application review, suspension/reactivation, operational inspection, current assignment, stale-aware location, delivery history, separated cash/earnings, settlements, payouts, and issues.

## Trust boundaries

The server validates Rider ownership, legal status transitions, optimistic versions, idempotency keys, COD amount, payment state, location age/accuracy, and customer ownership for tracking. Clients do not control final earnings, payout, settlement, refund, or payment-gateway state.
