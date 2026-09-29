# Customer App Future Integration

The Customer OrderApplication was intentionally not modified.

A future small Customer change should:

1. Add Rider-assigned, picked-up, and on-the-way presentation to order details.
2. Display the Rider's safe display name only.
3. Poll or stream `GET /api/orders/{orderId}/delivery-tracking` while an order is actively trackable.
4. Render latest Rider location and show the server-provided update time; clearly label stale data.
5. Label any local distance/ETA as approximate unless a routing provider is introduced.
6. Handle customer delivery notifications already emitted by the Backend.
7. Display/provide a delivery PIN only when a later Backend flow sets `proofRequired`.

Backend support available after this task:

- existing customer order and notification APIs;
- customer Rider-assigned/picked-up/out-for-delivery events;
- `GET /api/orders/{orderId}/delivery-tracking`;
- controlled assignment and full delivery lifecycle;
- latest authenticated Rider location;
- proof-required schema and server-side proof validation hook.

The tracking response deliberately omits phone, vehicle documents, home address, KYC, payout, cash settlement, and other private Rider data.
