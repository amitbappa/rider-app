# Rider Payment and Settlement Model

The implementation keeps these ledgers separate:

1. Customer order payment (`payment`)
2. Rider COD custody (`rider_cash_collections`)
3. Rider cash settlement (`rider_cash_settlements`)
4. Seller settlement (existing seller settlement tables)
5. Rider earnings (`rider_earnings`)
6. Rider payout (`rider_payouts`)
7. Customer refund (existing refund/payment flows)

## COD authority

Bazaarilla Admin is the sole authority that confirms COD collection. The Rider app shows the
immutable amount due, but it cannot mark the payment paid and exposes no cash-collection
mutation endpoint. At `PAYMENT_PENDING`, the Rider waits for operations and refreshes the
server-owned payment state.

The Admin-protected collection endpoint validates the existing payment and order state, marks
the COD payment successful with the confirming Admin audit identity, and records the assigned
Rider's cash custody in `rider_cash_collections` in the same transaction. The ledger amount is
always copied from the Backend payment record. Its unique delivery constraint makes repeated
Admin confirmation idempotent. Only after payment status is `SUCCESS` may the Rider advance to
`DELIVERY_CONFIRMATION`.

Cash outstanding is `collected cash - approved settled cash`; it is never displayed as earnings. Settlement states are `PENDING`, `PARTIALLY_SETTLED`, `SETTLED`, and `DISPUTED`.

Earning entry types are `BASE`, `DISTANCE`, `INCENTIVE`, `BONUS`, `TIP`, `ADJUSTMENT`, and `DEDUCTION`. Payout states are `PENDING`, `PROCESSING`, `PAID`, `FAILED`, and `ON_HOLD`.

Riders cannot create gateway refunds, mark payouts paid, approve settlements, or overwrite earnings.
They also cannot confirm COD collection or directly change customer payment state.
