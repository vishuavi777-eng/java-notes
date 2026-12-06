# Messaging observability and production operations

Measure the broker, application and end-to-end business flow rather than only message throughput.

| Signal | RabbitMQ | Kafka |
| --- | --- | --- |
| Backlog | Ready messages, oldest message age | Group lag per partition and event age |
| In flight | Unacknowledged deliveries, prefetch | Poll batch, processing time, commit lag |
| Publication | Confirm latency/NACK/returns | Send latency/errors/retries/buffer pressure |
| Reliability | Redeliveries, dead-letter depth | Rebalances, failed/retried records, DLT |
| Broker HA | Queue leaders/quorum, alarms, disk | Under-replicated/offline partitions, ISR shrink, controller quorum |

Track outbox pending count/oldest age, consumer success/error counts, dedup hits and notification status. Propagate eventId, taskId and trace context in logs/headers; use bounded low-cardinality metrics tags (topic, queue, outcome), not high-cardinality IDs. Spring Boot Actuator/Micrometer provide application metrics and broker/client exporters provide broker metrics. Prometheus/Grafana dashboards should use metric names/labels verified in the live exporter; alert on sustained age, lag and failures rather than one transient spike.

Incident: if Ready or lag grows, compare publish vs process throughput. Inspect consumer health, downstream timeout/DB capacity, rebalances and partition skew. If a poison message floods retry, stop the loop, preserve it in DLQ/DLT, remediate, replay idempotently. Do not purge production queues or reset offsets without an explicit recovery plan. Protect brokers with ACLs, TLS, network boundaries, credential rotation and disk/retention limits.

**Interview answer:** I monitor lag/backlog age, processing latency, errors, retries, dead letters, confirms and replication health. Correlate producer-to-consumer by event ID and observe source/outbox too.

References: [RabbitMQ monitoring](https://www.rabbitmq.com/docs/monitoring), [Kafka monitoring](https://kafka.apache.org/43/operations/monitoring/).
