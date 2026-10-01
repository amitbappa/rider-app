# Bazaarilla Rider Flow

## Account flow

1. A user signs in with the existing Bazaarilla email/password JWT flow.
2. If no RiderProfile exists, the app offers “Apply as Rider.”
3. The application records minimal profile, vehicle, partial identity, and optional payout information.
4. Status is `PENDING_VERIFICATION` and availability is `OFFLINE`.
5. Admin approves, rejects, suspends, or reactivates with optimistic-version protection.
6. Only `ACTIVE` Riders can enter the operational app.

No fake OTP was added. A production mobile OTP flow should replace/augment existing authentication only when the platform has a verified OTP provider.

## Availability

- `OFFLINE`: no assignment and no location tracking.
- `ONLINE`: eligible for manual assignment.
- `BUSY`: reserved for controlled future scheduling.
- `ON_DELIVERY`: maintained by assignment lifecycle, not freely selected by the app.

## Delivery

`ASSIGNED → ACCEPTED → TO_RESTAURANT → ARRIVED_RESTAURANT → WAITING_FOR_ORDER → PICKED_UP → TO_CUSTOMER → ARRIVED_CUSTOMER → PAYMENT_PENDING (COD only) → DELIVERY_CONFIRMATION → DELIVERED`

For COD, `PAYMENT_PENDING → DELIVERY_CONFIRMATION` is gated by an Admin-confirmed customer
payment. The Rider app cannot confirm collection; it refreshes until the Backend reports
payment status `SUCCESS`.

Prepaid deliveries skip `PAYMENT_PENDING`. Compatibility endpoints continue supporting the prior `PICKED_UP → OUT_FOR_DELIVERY → DELIVERED` flow.

Terminal exceptions are `REJECTED`, `CANCELLED`, `FAILED`, and `RETURNED`; `RETURN_REQUIRED` remains active until resolved. Each transition is server validated and audited. Retried operations use an idempotency key or return the already-achieved state.

## Poor connectivity

The app shows an offline banner and can display the last server-confirmed dashboard snapshot. It does not claim success while offline. A pending operation label means the server has not yet confirmed the mutation. Safe reads can be retried; delivery mutations are not optimistically applied.
