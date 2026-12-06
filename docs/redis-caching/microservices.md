# Redis in microservices

Each service owns its cache namespace and schema. A shared Redis deployment is an infrastructure choice, not a shared business data model. Employee Service owns employee department changes; Task Service may cache a derived employee label only with an agreed freshness policy. Do not use Redis to bypass service APIs and ownership.

## Cross-service invalidation

Employee Service commits a row and outbox event together. A relay publishes EmployeeDepartmentChanged(id, version, eventId). Task Service processes it idempotently and invalidates its own derived cache; a local L1 cache also needs invalidation or short TTL. Deliveries may be duplicated or out of order. Compare versions before replacing a value; use replay/reconciliation if the event channel loses messages.

| Mechanism | Semantics |
| --- | --- |
| Pub/Sub | Live broadcast to connected subscribers; disconnected consumers miss messages |
| Streams | Retained records, IDs, consumer group pending entries/acknowledgements and replay subject to retention |
| Kafka/RabbitMQ | Dedicated messaging options; select by independent delivery/replay requirements |

```redis
SUBSCRIBE lab:employee-changed
PUBLISH lab:employee-changed "employee-1"
```

Use separate clients for subscribe and publish. Do not rely on Pub/Sub alone as a durable invalidation mechanism.

```redis
XGROUP CREATE lab:events workers 0 MKSTREAM
XADD lab:events * employeeId 1 version 2
XREADGROUP GROUP workers worker-a COUNT 1 STREAMS lab:events >
XACK lab:events workers <returned-entry-id>
```

Replace the placeholder with the actual returned ID. Process before ACK; unacknowledged entries can be recovered with XPENDING / XAUTOCLAIM (Redis 6.2+). Retention/trimming must not discard unprocessed payloads accidentally. A crash after business processing before acknowledgement can repeat the effect; use idempotency. A consumer group distributes work to its members; independent services use separate groups if each needs a copy.

## Sessions, rate limiting and idempotency

Sessions: configure explicit expiry, permissions and failure policy, protect session data. Rate limiting: a fixed-window INCR and initial expiry should execute atomically, e.g. Lua performs INCR then EXPIRE if result is 1. A fixed window can admit a burst across boundaries. Use appropriate key scope and Cluster co-location for multi-key scripts. Idempotency: cache a durable operation result if useful; never make an evictable Redis key the sole guarantee against duplicate irreversible writes. Scope, fingerprint, retention, atomic source commit and failover matter.

**Interview answer:** I use Redis in services for shared read acceleration, temporary state and bounded coordination. Ownership and durable business effects stay with the appropriate service. Pub/Sub broadcasts live, Streams retain events and allow pending recovery, but neither means exactly-once effects.

See [microservices consistency](../microservices/distributed-consistency.md). References: [Redis Pub/Sub](https://redis.io/docs/latest/develop/pubsub/), [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams/).
