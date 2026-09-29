# Rider Account and Role Model

`User` remains the unique authenticated person. A customer is not copied into a second identity. Rider access is modeled by an optional one-to-one `RiderProfile`.

```text
User
├── customer capability (existing order ownership)
└── optional RiderProfile
    ├── accountStatus
    ├── availabilityStatus
    ├── KYC/vehicle metadata
    └── operational and financial relationships
```

This means the same login can place orders in the Customer app and work deliveries in Rider. Admin users cannot be Rider profiles. Assignment explicitly rejects an order where `candidateRider.user.id == order.user.id`.

Account state is independent of availability:

- `PENDING_VERIFICATION`
- `ACTIVE`
- `INACTIVE`
- `SUSPENDED`
- `REJECTED`

Availability:

- `OFFLINE`
- `ONLINE`
- `BUSY`
- `ON_DELIVERY`

Existing `active` and `available` columns remain as compatibility projections for old Backend/Admin behavior. New code uses the explicit enums.
