# Milestone 12 — RabbitMQ and Kafka audit

## Scope

Reviewed *Kafka vs RabbitMQ Usage* original learning conversation (architecture, exchange types, reliability, Kafka partitions/consumers/replication/producer internals, Spring Task and Notification implementation through observability), existing four technical-interview pages, system design async processing, Spring and revision/tracker. Existing notes were generally sound compressed theory; existing lab uses raw Java clients. Preserve their URLs and headings and add canonical details and a checked-in Spring example rather than publishing transcripts.

| Concept | Prior finding | Target |
| --- | --- | --- |
| Async, broker, message, command/event, API promise | Adequate summary | fundamentals |
| Rabbit exchange/queue/binding/routing, channels, connection, vhost, exchange types | Adequate summary | rabbitmq-routing + topology diagram |
| Confirm/return/consumer ACK, persistent messages, durable topology, quorum | Partial detail | rabbitmq-reliability + stages diagram |
| Reject/requeue, delayed retry, DLX/DLQ, poison messages | Partial | rabbitmq-retries + retry diagram |
| Prefetch, concurrency, competing consumers, ordering, dispatch | Partial | rabbitmq-consumers |
| Kafka topic/partition/key, retention/compaction, offset storage | Adequate compressed | kafka-storage + partition diagram |
| Groups, offset commits, replay, rebalance, poll limits and lag | Adequate compressed | kafka-consumers |
| ISR, acks/min ISR, failover, unclean election, KRaft vs ZooKeeper | Partial | kafka-replication |
| Serialization, partitioning, batching/linger, buffer, compression, retries and reorder | Adequate compressed | kafka-producers |
| Producer idempotence, transactional ID, zombie fencing, read_committed, consume/process/produce | Partial | kafka-transactions |
| At-most/at-least/exactly-once scope, outbox/inbox, durable idempotency | Partial | delivery-guarantees + diagram; JDBC lab |
| Rabbit/Kafka selection, work queues vs replay and streams | Adequate | broker-comparison |
| Spring templates/listeners, declares, confirms/returns and error handling | Raw-client tutorial only | spring-messaging and standalone Boot lab |
| Observability (broker, application, Prometheus/Grafana) | Partial | observability |
| Employee Task Notification service practical implementation | Raw Java client examples; Spring lab missing | task-notification-lab and checked-in example with selectable profiles |

## Official/version checks

- [Boot 4.1.0-M4 AMQP reversion](https://spring.io/blog/2026/03/26/spring-boot-4-1-0-m4-available-now/) and [4.1 AMQP documentation](https://docs.spring.io/spring-boot/4.1-SNAPSHOT/reference/messaging/amqp.html): retain spring-boot-starter-amqp for classic RabbitMQ under the pinned 4.1.0 project, not later starter naming.
- [Spring AMQP CorrelationData](https://docs.spring.io/spring-amqp/docs/current/api/org/springframework/amqp/rabbit/connection/CorrelationData.html) and [RabbitMQ confirms](https://www.rabbitmq.com/docs/confirms): Confirm record ack(), getReturned(), routing and processing independence.
- [Spring Kafka error handling](https://docs.spring.io/spring-kafka/reference/kafka/annotation-error-handling.html), [Boot Kafka](https://docs.spring.io/spring-boot/reference/messaging/kafka.html), [Kafka producer configs](https://kafka.apache.org/43/configuration/producer-configs/): compatible idempotence settings, record commit and DLT recovery semantics.
- [RabbitMQ quorum queues](https://www.rabbitmq.com/docs/quorum-queues), [DLX](https://www.rabbitmq.com/docs/dlx), [Kafka design](https://kafka.apache.org/documentation/#design): durability/replication and exactly-once boundaries.
- [Boot JSON](https://docs.spring.io/spring-boot/4.1/reference/features/json.html): use Jackson 3 JsonMapper and explicit String JSON payloads.

## Practical verification

- Twelve independent SQLite/Python reference checks passed: topic wildcards, atomic task and outbox rollback, confirm+return, unconfirmed pending, publication crash duplicates, lost consumer progress, consumer rollback, bounded retry/dead letter, Kafka independent group replay and next offset, ISR and parallelism. No claim of testing actual Spring or broker protocols.
- Added actual broker smoke script for both profiles, with HTTP assertions and DLQ/DLT evidence; runtime requires a Maven-built jar plus fresh isolated broker. The single-process lab includes H2 file store, one relay, simulated notification effect, bounded consumer retry and no real external delivery. Multi-instance claim/lease, durable external delivery, authentication, production HA, durable metrics/exporters and Kafka transaction runtime are covered as theory/production limitations, not part of the lab.
- Static validation passed: all 18 added documentation pages in navigation (390 targets total), changed relative links, prior RabbitMQ/Kafka headings/anchors, YAML, POM/SVG XML, Python syntax and tracker JavaScript syntax. One tracker section and content root added, no unrelated behavior changed.
- Runtime attempts blocked by missing Maven, Docker/broker runtime and MkDocs module. Both live smoke attempts could not start without the Maven-built jar. No successful Java compilation, real RabbitMQ/Kafka smoke, Compose CLI validation or strict MkDocs rendering is claimed.
