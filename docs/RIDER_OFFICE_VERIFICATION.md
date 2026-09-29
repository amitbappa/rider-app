# Bazaarilla Rider Office Verification

## Purpose

Office verification is an in-person operational check performed at the OrangeJumbo office. It is separate from the Rider account status and does not involve a home visit. A successful office verification makes a Rider eligible for final approval; it does not activate the account automatically.

## Status model

| Status | Meaning |
|---|---|
| `NOT_STARTED` | A profile exists, but office verification has not been initiated. |
| `WAITING_FOR_RIDER` | The Rider must visit the OrangeJumbo office with the originals associated with the application. |
| `IN_PROGRESS` | Authorized staff started the in-person checks. |
| `VERIFIED` | All required checks passed; separate final Admin approval is still required. |
| `NEEDS_CORRECTION` | The Rider must address the safe Rider-facing correction reason. |
| `FAILED` | Verification failed and activation is blocked. |

The Rider account independently remains one of `PENDING_VERIFICATION`, `ACTIVE`, `INACTIVE`, `SUSPENDED`, or `REJECTED`. In particular, `VERIFIED` plus `PENDING_VERIFICATION` is valid and means that final approval is pending.

## Rider journey

1. The Rider authenticates with the existing Bazaarilla identity and submits the Rider application.
2. The Backend creates a `PENDING_VERIFICATION` Rider profile and a `WAITING_FOR_RIDER` office-verification record.
3. The Rider app explains the office visit and shows the documents relevant to the submitted vehicle/application.
4. The app shows distinct screens for waiting, in-progress, correction, failed, and verified-but-pending states.
5. Rider Home and availability controls are reachable only after the Backend returns account status `ACTIVE`. Cached profile data cannot unlock Home when the server cannot confirm access.

Riders can read only their safe status, correction reason, failure reason, and update timestamp. Internal remarks and staff identities are not returned by the Rider endpoint.

## Admin journey

The Rider detail modal contains an **Office Verification** section with identity, vehicle, and emergency-contact checks. The authorized flow is:

1. Start Verification (`WAITING_FOR_RIDER`, `NOT_STARTED`, or a corrected application to `IN_PROGRESS`).
2. Save checklist progress and internal remarks.
3. Record one decision: Request Correction, Mark Verified, or Mark Failed.
4. If verified, use the separate Approve Rider action.

Correction and failure decisions require a safe Rider-facing reason. A stale `expectedVersion` returns HTTP 409; the Admin client reloads the current record instead of overwriting it.

## Backend activation rule

Every existing route that can activate a Rider checks the same server-side rule. Activation requires:

- office verification status `VERIFIED`;
- the required application identity/contact/address/vehicle fields;
- KYC/document state `VERIFIED`.

All other office statuses reject activation with HTTP 409. Marking office verification `VERIFIED` updates the KYC result but deliberately leaves the account `PENDING_VERIFICATION`. Final approval records the approving Admin and activation time before changing the account to `ACTIVE` and leaving availability `OFFLINE`.

## APIs

Admin APIs (ADMIN role only):

- `GET /api/admin/riders/{riderId}/office-verification`
- `POST /api/admin/riders/{riderId}/office-verification/start`
- `PUT /api/admin/riders/{riderId}/office-verification`
- `POST /api/admin/riders/{riderId}/office-verification/correction`
- `POST /api/admin/riders/{riderId}/office-verification/verify`
- `POST /api/admin/riders/{riderId}/office-verification/fail`
- `POST /api/admin/riders/{riderId}/review` for the separate final account decision

Rider API:

- `GET /api/rider/office-verification`
- `GET /api/rider/me` includes the same safe verification summary for startup/navigation gating

Mutating Admin requests carry `expectedVersion`. Rider clients have no verification mutation endpoint.

## Notifications

The transactional notification outbox emits Rider-recipient events for:

- `RIDER_OFFICE_VERIFICATION_REQUIRED`
- `RIDER_OFFICE_VERIFICATION_CORRECTION`
- `RIDER_OFFICE_VERIFICATION_COMPLETED`
- `RIDER_ACCOUNT_APPROVED`
- `RIDER_ACCOUNT_REJECTED`

They use recipient type `RIDER`; dispatch therefore selects only active `appType=RIDER` device registrations and never Customer app tokens.

## Security and audit

`/api/admin/**` remains protected by the existing ADMIN authorization rule. A Rider can neither write checklist values nor submit `VERIFIED`, `FAILED`, or `ACTIVE` for themselves.

The office-verification record stores every current checklist value, start actor/time, completion actor/time, status, internal remarks, safe correction/failure reasons, creation/update timestamps, and an optimistic-lock version. The existing Rider review columns store the final approver and activation/review timestamp. Sensitive submitted document identifiers remain outside Rider-facing verification responses.

## Correction and approval behavior

`NEEDS_CORRECTION` retains the safe reason shown in the Rider app. An Admin can restart verification after the permitted application corrections, producing a new optimistic version. `FAILED` blocks approval and directs the Rider to support. `VERIFIED` enables—but never invokes—the separate final approval action.

## Migration and compatibility

Migration `V18__rider_office_verification.sql` adds the dedicated table, status constraint, foreign keys, indexes, and one-to-one Rider constraint. Existing active Riders are backfilled as verified to preserve operational compatibility; other existing profiles are backfilled as waiting. Existing Customer authentication, orders, payments, and API response fields are unchanged; the Rider response change is additive.
