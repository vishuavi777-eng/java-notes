# RabbitMQ vs Kafka — choose for the workflow

| Dimension | RabbitMQ conventional queues | Kafka topics |
| --- | --- | --- |
| Model | Exchange routes to queues | Partitioned retained log |
| Consumption | Broker delivers to consumers | Consumers poll and record offsets |
| Parallelism | Competing workers and prefetch | Consumer-group partition assignment |
| Replay | ACKed queue message normally removed | Replay within retention using offsets/groups |
| Routing | Direct/topic/fanout/headers exchanges | Topic, key and partition; routing commonly app-managed |
| Ordering | Queue delivery ordering subject to concurrency/redelivery | Per partition |
| Failure isolation | Reject/requeue, DLX/DLQ | Retry/recoverer, DLT/retry topics |
| HA | Quorum queues and cluster design | Partition replication, ISR, KRaft |

For an Employee/Task notification worker, RabbitMQ is a natural choice if job dispatch, routing and per-queue backpressure matter. Kafka is natural when task events are retained for audit, reporting, projections and independent subscriber replay. Both can process jobs/events; RabbitMQ Streams also provide retained log semantics. Avoid fixed claims that one is always faster or better; measure actual payload, durability, throughput, latency and operations.

Kafka partitions limit parallel group ownership; RabbitMQ concurrency need not correspond to a partition count. Neither eliminates business idempotency. Both need quotas, retention/backlog monitoring and security. Choose a broker only if the workflow needs it; a synchronous REST call or DB job queue may suffice for small workloads.

**Interview answer:** RabbitMQ is a routing and work-queue fit, Kafka is a partitioned replayable event-log fit. I choose based on retention, replay, routing, ordering, load and operating requirements.

Reference: [RabbitMQ Streams](https://www.rabbitmq.com/docs/streams), [Kafka use cases](https://kafka.apache.org/uses/).
