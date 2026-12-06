# Distributed consistency: idempotency, outbox and saga

A local ACID transaction cannot atomically commit changes in two independent service databases through ordinary HTTP. Do not hold a database transaction open hoping a remote operation will roll back with it.

## Idempotency

A Task API accepts a stable operation key scoped to the authenticated caller. Persist a unique key, request fingerprint, result and task ID in the same local transaction as task creation. A duplicate with the same fingerprint returns the stored result; different payload returns 409. Concurrent duplicates must be resolved by a unique constraint or equivalent atomic operation, not just a pre-check. Expire keys only after the supported retry horizon. A lost response must not create another task.

A GET is designed to be safe; a POST is not inherently idempotent. A retry policy must account for ambiguous outcomes.

## Transactional outbox

![Transactional outbox](../assets/diagrams/microservices-outbox.svg)

1. Insert a task and an outbox event in the same local database transaction.
2. A relay polls or uses change data capture to publish the event.
3. Mark published only after broker acknowledgement; a crash before marking may publish twice.
4. Consumer updates its own data and stores a unique event ID in the same local transaction; duplicates become no-ops. Handle ordering explicitly by entity/version where required.

Outbox removes the local database/broker dual-write gap. It does not remove duplicate deliveries. Monitor pending age, failed publication and dead-letter handling.

## Saga

A saga coordinates local transactions and domain-specific compensations. Example: reserve assignment capacity, create task, then confirm reservation. If task creation fails, release reservation. Compensation is a separate business action, not a distributed rollback; it can fail and requires retry, durable state and human escalation.

| Approach | Trade-off |
| --- | --- |
| Choreography | Events drive next step; simple flows decouple ownership but complex flows become hard to trace |
| Orchestration | Durable coordinator tracks transitions; makes workflow visible but adds coordinator responsibility |

Eventual consistency is a business decision: define allowed delay, intermediate statuses, conflict handling and reconciliation. For employee deactivation, store the last processed employee version and avoid applying old events over newer state.

**Interview answer:** I use one transaction per service, outbox for reliable event publication, idempotent consumers for duplicates, and a saga when multiple local business actions must complete or compensate.

See [communication contracts](communication-contracts.md), [retry](retry.md), [transaction management](../spring/data-jpa/transactional.md) if applicable.

For detailed messaging reliability and the Spring Task/Notification lab, see [RabbitMQ and Kafka](../messaging/index.md).
