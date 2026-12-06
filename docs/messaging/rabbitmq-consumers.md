# RabbitMQ consumers, prefetch and concurrency

Prefetch limits unacknowledged outstanding deliveries. With per-consumer prefetch 5 and four consumers, roughly 20 deliveries can be in flight (depending on channel/QoS configuration). It is not a thread count or message rate. A high value improves throughput for fast tasks but can hoard work, increase memory and redeliver a larger batch on crash. A low value helps fair dispatch for variable-duration tasks.

```properties
spring.rabbitmq.listener.simple.concurrency=2
spring.rabbitmq.listener.simple.max-concurrency=4
spring.rabbitmq.listener.simple.prefetch=5
spring.rabbitmq.listener.simple.acknowledge-mode=auto
spring.rabbitmq.listener.simple.default-requeue-rejected=false
```

Spring's simple listener container can increase consumers up to the configured maximum. Replicas multiply total worker count. Size from source connection pool, downstream quota and measured service time. Never increase consumers beyond the database or provider's capacity.

A queue can maintain enqueue/dequeue order in simple cases, but concurrent consumers, redelivery, requeue and variable processing times can change completion order. If same task updates must be processed in order, design per-key routing/serial execution and version-aware processing. Single active consumer is an option for an ordered queue, but reduces parallelism.

Observe messages_ready (waiting), messages_unacknowledged (delivered, not ACKed), delivery/ack rate, redeliveries, active consumers and oldest age. Ready growing with low unacked suggests insufficient consumption; high unacked and lag suggest slow downstream or too much prefetch.

**Interview answer:** Concurrency controls number of consumers; prefetch controls unacknowledged work per consumer in the normal setup. I balance fairness and throughput with bounded downstream capacity, and avoid assuming ordering with multiple consumers.

Reference: [RabbitMQ consumer prefetch](https://www.rabbitmq.com/docs/consumer-prefetch).
