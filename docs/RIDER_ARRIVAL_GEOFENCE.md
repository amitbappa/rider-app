# Rider arrival validation

Arrival is a location check, not proof of handoff. The Rider explicitly confirms arrival after the Backend reports eligibility; the Backend repeats the check under the assignment lock before changing state. Payment authority remains with Admin for COD, and final handoff/PIN is separate.

Pickup uses the immutable order pickup latitude/longitude snapshot. Store pickup edits affect new orders only. The current customer shipping-address snapshot contains address text but no reliable coordinates. Customer Rider arrival therefore returns `TARGET_COORDINATES_MISSING` and requires a reasoned Admin override until customer coordinates can be captured and snapshotted in a later, separately scoped change. Neither the app nor Backend geocodes or fabricates coordinates.

V22 stores an Admin-configurable policy (pickup radius 100 m, customer radius 150 m, maximum accuracy 100 m, location age 120 s, dwell 15 s), two-point dwell state on the latest Rider location, and append-only Admin override audit. Policy ranges are checked by Backend and database. Dwell uses server receipt time; at least two acceptable points must span the configured period. Leaving the radius or reporting poor accuracy resets dwell. A stale point, poor accuracy, or missing target blocks Rider confirmation. The Backend computes Haversine distance from its own order snapshot and latest assignment-owned location; it ignores any client distance or target.

Contracts:

- `GET /api/rider/deliveries/{id}/arrival-eligibility` — Rider-owned active assignment only.
- Existing `POST /api/rider/deliveries/{id}/arrived-store` and `/arrived-customer` — explicit Rider action; eligibility rechecked under lock.
- Older direct `pickup` from `ACCEPTED` and `deliver` from `OUT_FOR_DELIVERY` routes also require arrival eligibility; they cannot bypass the geofence. Admin may override the corresponding arrival first when GPS/target data is unavailable.
- `GET /api/admin/orders/{orderId}/delivery-assignment/arrival-eligibility` — Admin diagnostics.
- `POST /api/admin/orders/{orderId}/delivery-assignment/arrival-override` — Admin only; `targetType`, mandatory `reason`, and `expectedVersion` required. Actor, assignment, status change, reason, distance and accuracy are audited.
- The detailed override reason is retained in the Admin audit table, not copied into Rider-visible delivery history.
- `GET`/`PUT /api/admin/rider-arrival-settings` — Admin policy read/update.

Eligibility reasons: `NO_LOCATION`, `STALE_LOCATION`, `POOR_ACCURACY`, `TOO_FAR`, `TARGET_COORDINATES_MISSING`, `DWELL_NOT_SATISFIED`, `WRONG_STATE`, `ELIGIBLE`.

This first version does not detect GPS spoofing. A compromised device could submit false coordinates through the existing upload API. Android mock-location flags, device attestation, and anomalous movement analysis are future hardening, not guarantees made by this geofence.
