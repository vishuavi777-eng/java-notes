# Parking lot — LLD case study

Requirements: entry assigns one compatible free spot; exit closes a ticket and frees spot; parking duration determines fee. A capacity invariant matters more than choosing patterns.

| Type | Responsibility |
| --- | --- |
| Vehicle | Plate and type |
| Spot | ID, size and free/occupied state |
| Ticket | Ticket ID, vehicle, spot, entry time, status |
| SpotSelectionPolicy | Nearest/first compatible spot strategy |
| PricingPolicy | Compute fee from duration/rates; money in integer minor units or BigDecimal |
| ParkingLot | Atomically issue/close ticket and maintain occupancy |

An entry request must not allocate the same spot twice or issue duplicate open tickets for the same vehicle. Use a unique active-ticket invariant, and release only when the ticket is open. If payment is external, model pending/paid/exit states and provider idempotency; do not hold a DB lock across payment. Fee rounding, minimum duration and lost ticket are explicit business rules.

A single JVM can synchronize around spot selection and ticket commit, but multiple replicas require a conditional DB update or locking transaction. Select a deterministic tie-break for spot choice. Separate pricing from selection; do not introduce abstract factories for every vehicle type unless creation varies.

**Test cases:** full lot, incompatible spot, concurrent entry for one spot, duplicate vehicle, exit twice, zero/partial-hour billing and invalid ticket. The Java lab includes an intentionally small parking model (no payments, fixed spot capacity) with those core invariants.

**Interview answer:** I model spot and ticket lifecycle, keep selection/pricing strategies separate, and preserve atomic occupancy and ticket uniqueness. Tests verify capacity, duplicates and valid exit rather than only class names.
