# RabbitMQ and Kafka — Deep Preparation Notes

[Canonical lessons](../../messaging/index.md) · [Quick revision](../../quick-revision/messaging.md) · [Spring Task/Notification lab](../../messaging/task-notification-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Comparison diagram](diagrams.md)

The extracted messaging conversation starts with asynchronous communication, moves through RabbitMQ routing and Kafka's producer and consumer internals, and ends with Task Service sending messages to Notification Service. Use the same task assignment to follow both systems. [Original conversation](https://chatgpt.com/share/6b105c5f-8df8-83ec-b24a-abc444df7bf1)

## 1. What the broker changes

In the Employee Task app, a task assignment must be saved before the API reports success. Sending an email can happen later. With a broker between Task Service and Notification Service, a slow email provider does not have to hold the task assignment request open. When the notification worker is unavailable, work accumulates until it recovers or reaches a limit. Choose what the API promises, how long a delay is acceptable, and how to show a pending or failed result. [Service communication](../microservices-architecture/deep.md) · [Async processing and queues](../../backend-system-design/async-processing-queues.md)

A **command** asks for work, such as `SendAssignmentNotification`. An **event** records something that happened, such as `TaskAssigned`. Different services can react to the same event. Give an event a stable ID, a type, and the business ID it belongs to. Agree on a value format and how its fields can evolve while older producers and consumers are still running.

## 2. RabbitMQ routing

A producer publishes to an **exchange** with a routing key and message properties. An exchange uses bindings to choose which queues receive a copy. Workers on the same queue compete for deliveries. To let another service receive its own copy, bind a separate queue. [RabbitMQ exchanges](https://www.rabbitmq.com/docs/exchanges) · [RabbitMQ queues](https://www.rabbitmq.com/docs/queues)

| Exchange | Routing rule | Example |
| --- | --- | --- |
| Direct | Routing key equals the binding key. | `task.assigned` goes to the notification queue. |
| Topic | Match dot-separated words. `*` matches one word and `#` matches zero or more. | `task.*` matches `task.assigned`. `task.#` also matches `task.assigned.email`. |
| Fanout | Send to all bound queues. | Notification and audit each receive a copy. |
| Headers | Match message headers according to the binding's arguments. | Route on fields such as event type and scope. |

The default exchange is a built-in direct exchange with an empty name. RabbitMQ automatically binds a queue to it using the queue name as the routing key. A **connection** is a network connection to the broker. A **channel** is a protocol session on that connection. Delivery tags and publisher confirm tracking are scoped to a channel. A Java service can reuse connections and let its client or framework manage channels.

## 3. RabbitMQ confirms, returns, and acknowledgements

The producer and the consumer get separate signals.

1. A **publisher confirm** tells the producer how the broker handled the publish. A positive confirm can also arrive for an unroutable message because the exchange processed it.
2. A **return** tells the producer that a publish with `mandatory` set matched no destination queue. RabbitMQ sends the return before the confirm for that publish. Correlate both outcomes to the same event.
3. A **consumer acknowledgement** tells the broker that the consumer has processed a delivery. With manual acknowledgements, acknowledge on the channel that delivered it, after the business work succeeds. If the channel closes with an unacknowledged delivery, RabbitMQ can requeue it.

If the network fails after the broker accepts a publish, the producer can miss the confirm. A retry can publish the event again. Use a stable event ID across retries and design the consumer to handle duplicates. Durable queues and persistent messages help with restart recovery. Use a replicated **quorum queue** for high availability when its guarantees and costs fit. A confirmed quorum queue publish needs a quorum of replicas to accept it. [Publisher confirms and consumer acknowledgements](https://www.rabbitmq.com/docs/confirms) · [Quorum queues](https://www.rabbitmq.com/docs/quorum-queues)

The [RabbitMQ lab](tutorial.md#2-rabbitmq-route-confirm-and-acknowledge) shows the same program getting a broker confirm, an unroutable return, and a consumer delivery.

## 4. RabbitMQ retries, prefetch, and ordering

A temporary provider failure can be retried using a limit and **backoff**, which adds a delay between attempts. An invalid message can go straight to a failure path. A reject with requeue enabled can cause an immediate redelivery. Repeating that choice can create a tight loop. After the retry limit, reject without requeue. A configured **dead-letter exchange** can route the failed message to a dead-letter queue. Check that the destination and binding exist. Default dead-letter transfer can lose messages in some failures. Quorum queues provide an optional at-least-once dead-letter mode. [RabbitMQ dead lettering](https://www.rabbitmq.com/docs/dlx) · [Quorum queue dead lettering](https://www.rabbitmq.com/docs/quorum-queues)

**Prefetch** limits how many unacknowledged deliveries a subscribed consumer can hold. It is different from **concurrency**, the number of consumers that can work in parallel. A larger prefetch can help keep fast workers busy. It can also leave many deliveries waiting at a slow worker. For slow jobs, start with a small prefetch and measure throughput, wait time, and downstream capacity.

Queue delivery order and completion order can differ. Multiple workers can complete jobs at different speeds. Requeueing and priorities can also change the order you observe. If strict ordering is needed, consider one active consumer and sequential handling, then decide how a failed message affects the messages behind it. [Queue ordering](https://www.rabbitmq.com/docs/queues) · [Consumer prefetch](https://www.rabbitmq.com/docs/consumer-prefetch)

## 5. Kafka topics, partitions, keys, and retention

A **topic** is a named stream of events. Each topic contains one or more **partitions**. A partition is an append-only log. A record's **offset** identifies its position in that partition. Producers append records and consumers fetch data from positions they track. Kafka keeps records independently of which groups have read them, so a new group can start with existing data while it is retained. [Kafka introduction](https://kafka.apache.org/43/getting-started/introduction/) · [Kafka design](https://kafka.apache.org/43/design/design/)

Kafka orders records within a partition. With the usual keyed partitioning and a stable partition count, use `taskId` as the key so a task's assignment and completion go to the same partition. Increasing the number of partitions can change which partition receives new records for a key. A very busy key can also create a hot partition, which extra consumers in the same group cannot split.

With delete retention, Kafka removes old log segments according to time or size settings. **Log compaction** eventually keeps the latest record for each key within a compacted log, subject to its policy. A record with a key and a null value acts as a deletion marker. Use compaction when a consumer needs to rebuild current state from keys, and use a suitable retained history when it needs every state change. [Kafka log compaction and retention](https://kafka.apache.org/43/design/design/)

## 6. Kafka consumer groups, commits, and rebalances

A **consumer group** shares a subscription. In a standard Kafka consumer group, one member owns a given partition at a time. One member can own several partitions. With three partitions and four members in the group for that one topic, at least one has no partition to read. A different group can read the same partitions independently. [Kafka introduction and consumer groups](https://kafka.apache.org/43/getting-started/introduction/)

The **consumer position** is where the current consumer will fetch or return records next. The **committed offset** is where the group can resume after a restart or reassignment. If the last successfully processed record was offset 7, commit 8 as the next offset. If a poll returns several records, commit only through completed work for each partition. If offsets 7 and 8 finish in parallel and 7 still needs a retry, committing 9 can skip 7 on restart.

A **rebalance** changes which members own partitions as members join, leave, or become unavailable. Slow processing can exceed the allowed time between polls and cause a member to lose its assignment. Bound record and batch work, tune poll settings for expected processing time, and account for partitions being reassigned before committing. `auto.offset.reset=earliest` is a starting policy when a group has no valid committed offset. An existing valid commit takes priority. [Kafka consumer configuration](https://kafka.apache.org/43/configuration/consumer-configs/)

The [Kafka lab](tutorial.md#4-kafka-commit-progress-and-replay-with-another-group) shows one group resuming and a new group reading the same retained records.

## 7. Kafka replication and producer acknowledgements

A partition has a **leader** and can have follower replicas. The leader handles writes. Followers copy the leader's log. The **in-sync replicas** (ISR) are the replicas considered sufficiently caught up, including the leader. Kafka can elect a new leader when the current leader fails. The **KRaft** controller quorum maintains cluster metadata, including the partition assignments and leaders. The controller quorum and the replicas that hold a topic's records have different roles. [Kafka replication design](https://kafka.apache.org/43/design/design/) · [KRaft](https://kafka.apache.org/43/operations/kraft/)

| Producer setting | What success tells you |
| --- | --- |
| `acks=0` | The producer does not wait for a broker reply. |
| `acks=1` | The leader accepted the write. It can be lost if the leader fails before replication. |
| `acks=all` | The current in-sync replicas acknowledged the write. `min.insync.replicas` sets the minimum ISR required for such writes. |

With replication factor 3, `min.insync.replicas=2`, and `acks=all`, writes can continue with two healthy in-sync copies. If the ISR drops below two, the producer gets an error for writes requiring that guarantee. This trades write availability for stronger durability. The acknowledgement is separate from a consumer committing progress. [Kafka producer configuration](https://kafka.apache.org/43/configuration/producer-configs/) · [Kafka topic configuration](https://kafka.apache.org/43/configuration/topic-configs/)

## 8. Kafka producer work before the broker replies

The producer serializes the key and value, chooses a partition, and buffers records in batches. A background sender sends batches to their partition leaders. `batch.size` controls how much can be buffered in one batch. `linger.ms` allows a short wait for more records when a batch has room. Compression can reduce network and storage use at the cost of CPU. A larger batch can help throughput, while waiting for a batch can add latency at low traffic. [Kafka producer configuration](https://kafka.apache.org/43/configuration/producer-configs/)

The producer reports the result through a future or callback. Handle success, a final failure, and a timeout with an unknown outcome. Kafka's idempotent producer uses producer identifiers and sequence tracking to avoid duplicate log entries from its retries. A separate application publish of the same business event can still create another record. The lab waits for each send so you can read the partition and offset in the logs. Services can send asynchronously and track the result.

## 9. Delivery guarantees and idempotency

| Guarantee | Common failure case |
| --- | --- |
| At most once | The consumer records progress before doing the work. If it stops between those steps, the effect can be lost. |
| At least once | The consumer completes the work before it acknowledges or commits. If it stops before recording progress, the work can be delivered again. |
| Exactly once within a defined scope | Kafka transactions can commit output records and the consumed offsets together for a Kafka-to-Kafka flow. Downstream consumers use `read_committed` to avoid seeing aborted transaction output. |

Exactly-once Kafka processing does not automatically cover an email call or a write to a separate database. For an idempotent database effect, insert a processed-event record with a unique key such as `(consumer_name, event_id)` and write the business change in the same database transaction. If the event is delivered again, the existing marker prevents a second effect. An idempotency key accepted by the external provider can help for requests such as sending an email. Each boundary needs its own recovery plan. [Kafka delivery semantics](https://kafka.apache.org/43/design/design/)

The **transactional outbox** handles the producer side. Store the task update and an event row in the same database transaction. A relay publishes the saved event and marks it sent after the broker outcome is known. If it fails after the broker accepts but before the relay marks it sent, it can publish again. Keep the event ID stable and deduplicate at the consumer. [Microservices and outbox](../microservices-architecture/deep.md)

## 10. Map the lab to Spring and watch it run

| Task | Spring AMQP | Spring for Apache Kafka |
| --- | --- | --- |
| Publish | `RabbitTemplate`, with correlated confirms and returns when routing must be checked | `KafkaTemplate`, with the record key and a checked send result |
| Consume | `@RabbitListener` on a queue | `@KafkaListener` on a topic with its group ID |
| Record progress | Configure the listener acknowledgement mode. Spring AMQP's `AUTO` lets the container acknowledge after successful handling. | Choose a listener ack mode. For example, `RECORD` commits after the record listener handles one record successfully. |
| Recover failures | Bounded retry, then reject for broker dead lettering or use a recoverer | An error handler can apply backoff and send a failed record to a dead-letter topic. Decide when to advance its offset. |

Retrying in place preserves a partition's processing sequence at the cost of delaying later records. Sending a record to a separate retry topic lets the main flow move on, which can change business processing order. Test the behavior for a permanent failure and for a worker crash after its business write. [Spring AMQP publishing](https://docs.spring.io/spring-amqp/reference/amqp/template.html) · [Spring AMQP acknowledgements](https://docs.spring.io/spring-amqp/reference/amqp/containerAttributes.html) · [Spring Kafka listener modes](https://docs.spring.io/spring-kafka/reference/kafka/receiving-messages/message-listener-container.html) · [Spring Kafka error handling](https://docs.spring.io/spring-kafka/reference/kafka/annotation-error-handling.html)

For RabbitMQ, watch ready deliveries, unacknowledged deliveries, returns, redeliveries, and the dead-letter queue. A rise in ready messages often means workers cannot keep up. Rising unacknowledged deliveries can point to slow or blocked workers. For Kafka, check lag by group and partition, send errors, rebalances, and processing time. Lag is the distance between the group's committed position and the end of the log. Use the event ID and task ID to trace one message in the producer and consumer logs. [RabbitMQ monitoring](https://www.rabbitmq.com/docs/monitoring) · [Kafka monitoring](https://kafka.apache.org/43/operations/monitoring/)

## 11. Choose for the work

Use RabbitMQ queues when you need routing rules and workers that share a backlog of jobs such as email delivery. Use Kafka topics when multiple systems need an event history they can read or replay independently, such as notifications, audit, and reporting. Compare your ordering requirement, retention period, failure policy, throughput, and operating cost. RabbitMQ also offers retained streams, and Kafka supports background processing through consumer groups. Explain which feature your use case depends on. [RabbitMQ Streams](https://www.rabbitmq.com/docs/streams) · [Kafka use cases](https://kafka.apache.org/uses/)

For a design question, describe who owns the event, where it is stored, when the consumer records progress, what happens after a crash, and which signals tell you that workers have fallen behind. [Practice questions](compact.md#practice-questions)
