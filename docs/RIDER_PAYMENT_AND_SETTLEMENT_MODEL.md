# Rider Payment and Settlement Model

The implementation keeps these ledgers separate:

1. Customer order payment (`payment`)
2. Rider COD custody (`rider_cash_collections`)
3. Rider cash settlement (`rider_cash_settlements`)
4. Seller settlement (existing seller settlement tables)
5. Rider earnings (`rider_earnings`)
6. Rider payout (`rider_payouts`)
7. Customer refund (existing refund/payment flows)

For COD, the server verifies that the assigned Rider owns the active delivery, the delivery is `PAYMENT_PENDING`, the payment method is COD, the payment is pending, and the client-presented expected amount exactly equals the immutable server payment amount. The Rider cannot edit the collected amount. A unique delivery row and Rider/idempotency key prevent double collection.

Cash outstanding is `collected cash - approved settled cash`; it is never displayed as earnings. Settlement states are `PENDING`, `PARTIALLY_SETTLED`, `SETTLED`, and `DISPUTED`.

Earning entry types are `BASE`, `DISTANCE`, `INCENTIVE`, `BONUS`, `TIP`, `ADJUSTMENT`, and `DEDUCTION`. Payout states are `PENDING`, `PROCESSING`, `PAID`, `FAILED`, and `ON_HOLD`.

Riders cannot create gateway refunds, mark payouts paid, approve settlements, or overwrite earnings.
