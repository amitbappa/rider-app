# Rider API Contract

All Rider endpoints require `Authorization: Bearer <jwt>`.

## Identity and profile

- `POST /api/auth/login` — existing login.
- `GET /api/rider/me` — Rider profile and account/availability state.
- `POST /api/rider/applications` — authenticated self-application.
- `PATCH /api/rider/availability` — OFFLINE/ONLINE with expected version.
- `GET /api/rider/dashboard` — active delivery and daily operational/financial metrics.

## Deliveries

- `GET /api/rider/deliveries`
- `GET /api/rider/deliveries/{id}`
- `POST /api/rider/deliveries/{id}/accept`
- `POST /api/rider/deliveries/{id}/{action}` for controlled operational actions.
- `POST /api/rider/deliveries/{id}/issues`

Mutation requests contain `expectedVersion` and, for the new operational endpoints, `idempotencyKey`. Proof code is required only when `proof_required` is set server-side.

COD confirmation is intentionally not a Rider API. The authoritative mutation is the
Admin-protected `POST /api/admin/orders/{orderId}/payments/cash-on-delivery/collect` endpoint.
The Rider may advance from `PAYMENT_PENDING` only after the delivery response reports the
server-owned payment status as `SUCCESS`.

## Location and finance

- `POST /api/rider/location` — owned active assignment only.
- `GET /api/rider/earnings/summary?period=TODAY|WEEK|MONTH`
- `POST /api/rider/support`

## Notifications

- `GET /api/rider/notifications`
- `PATCH /api/rider/notifications/{id}/read`
- `POST /api/rider/devices` — registers an Android token as app type RIDER.

## Admin

- `GET /api/admin/riders`
- `POST /api/admin/riders`
- `PATCH /api/admin/riders/{id}` — legacy-compatible update.
- `POST /api/admin/riders/{id}/review`
- `GET /api/admin/riders/{id}/operations`
- `GET /api/admin/riders/deliveries/{deliveryId}/location`
- Existing admin assignment/reassignment/cancellation endpoints remain in place.

## Future customer tracking

- `GET /api/orders/{orderId}/delivery-tracking`

It returns only the authenticated customer's order, display-safe Rider name, delivery state, latest location, and freshness data.
