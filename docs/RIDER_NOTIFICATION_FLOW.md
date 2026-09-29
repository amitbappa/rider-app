# Rider Notification Flow

One Firebase project may register the Customer and Rider Android apps separately. The Rider Firebase app must use package `com.orangejumbo.bazaarilla.rider`.

```text
Admin assignment
  → transactional notification outbox (recipient RIDER)
  → dispatcher selects active device registrations with appType RIDER
  → Firebase Admin SDK
  → Bazaarilla Rider FCM service
  → deep link bazaarilla-rider://delivery/{deliveryId}
```

`notification_devices` now records `user_id`, installation identity, platform, token, `app_type`, active state, timestamps, and last seen time. Customer registrations default to CUSTOMER for backward compatibility; `POST /api/rider/devices` forces RIDER after applying the existing ownership/reassignment validation.

Rider push data includes `type`, `eventType`, `deliveryId`, title/body, notification identity, and aggregate metadata. The dispatcher filters CUSTOMER and RIDER recipients so a dual-role user can safely register both apps.

No `google-services.json` or service-account key is committed. Add the Rider Android app in Firebase, download its app-specific public configuration locally, and configure the Backend's existing Firebase Admin secret mechanism during deployment.
