# Rider Location Tracking

The Android app uses `FusedLocationProviderClient` behind `RiderLocationRepository`.

- OFFLINE: no tracking.
- ONLINE without assignment: no high-frequency tracking.
- Active trackable delivery: foreground service, persistent disclosure notification, 15-second target interval, 15-metre minimum displacement.
- Terminal delivery: tracking stops.

The app requests coarse/fine location and Android 13+ notifications. It does not request background-location permission because the active-delivery foreground service is sufficient for the current scope.

Uploads are throttled to at most roughly every 30 seconds unless movement exceeds 20 metres. Capture and upload are separated: GPS observations are published as a Flow, and network failure does not fabricate a successful update.

`POST /api/rider/location` validates:

- authenticated active Rider;
- assignment ownership;
- active, trackable delivery state;
- latitude/longitude/accuracy bounds;
- capture timestamp within the allowed freshness window.

Only one latest row per assignment is retained in `rider_latest_locations`, preventing unbounded tracking history. Admin marks data older than two minutes as stale. A future limited-history table requires an explicit retention/deletion policy.

External Google Maps/compatible navigation intents provide road routing. Any locally computed Haversine distance or ETA must be labeled “Approx.” and is not represented as road distance.
