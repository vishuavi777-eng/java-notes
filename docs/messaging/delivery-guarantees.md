# Delivery guarantees, outbox and idempotent consumers

| Guarantee | Failure path |
| --- | --- |
| At-most-once | Record progress before processing or do not retry; possible loss |
| At-least-once | Retry until accepted and progress recorded after processing; duplicates possible |
| Exactly-once effect | Duplicate attempts produce one business effect through atomic state, deduplication or a scoped transaction |

![Transactional outbox and consumer inbox](../assets/diagrams/messaging-outbox-inbox.svg)

Task API saves task and outbox event in the same database transaction. A relay publishes the event with stable eventId. It marks outbox sent after RabbitMQ confirm/no return or Kafka successful send result. If it crashes after broker acceptance before marking, the next relay can publish again. If DB commit fails, neither task nor outbox should exist. Do not keep a DB transaction open across a broker wait.

Consumer records a unique (consumerName,eventId) and its database effect in the same local transaction. If commit succeeds but ACK/offset commit is lost, replay sees that marker and skips the effect. A pre-check alone is racy; a unique constraint/atomic insert decides ownership. Rollback must remove marker and effect together.

External email/SMS cannot be atomically committed with local DB by ordinary HTTP. Use provider idempotency where available, a delivery ledger with explicit statuses and reconciliation, and avoid claiming exactly-once irreversible effects. Inbox retention must cover possible replay horizon. Event IDs are not partition keys: use task ID for ordering and event ID for deduplication.

Use outbox batching, bounded retries/backoff, claim/lease rows atomically across multiple relay workers, alert on pending age, and handle poison events explicitly. An outbox does not provide instant publication; use durable DB, recovery and retention policy. See [distributed consistency](../microservices/distributed-consistency.md).

**Interview answer:** I solve the DB/broker dual-write gap with an outbox. Publish after DB commit, mark after broker acceptance, then idempotently process duplicates with a unique marker and business effect committed together before acknowledgement.
