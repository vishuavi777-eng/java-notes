# RabbitMQ and Kafka — Compact Interview Notes

[Canonical lessons](../../messaging/index.md) · [Quick revision](../../quick-revision/messaging.md) · [Spring Task/Notification lab](../../messaging/task-notification-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Comparison diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Why use a message broker?

A broker lets one service hand work to another without waiting for it to finish. Task Service can save an assignment and let Notification Service send the email later. The notification can still be waiting when the API returns success for the assignment. Decide what the API promises and how to show work that is delayed or failed.

A **command** asks a service to do something. An **event** reports something that already happened. `TaskAssigned` is an event. Notification and audit can each use it for different work. Give each event a stable ID so a consumer can recognize it if it arrives again.

## RabbitMQ — exchanges, queues, and routing

The producer sends a message to an **exchange** with a routing key. A **binding** is a rule that connects an exchange to a queue. The exchange applies the bindings to pick the destination queues. Workers on the same queue share the work. Two services that each need a copy can use separate queues.

| Type | What it matches |
| --- | --- |
| Direct | One exact routing key |
| Topic | A pattern made from parts of a routing key |
| Fanout | Every queue bound to the exchange |
| Headers | Values in the message headers |

A durable queue can be recovered after a restart. Publish persistent messages when the queue needs restart protection for its contents. A **quorum queue** also uses replicas so it can keep working when it still has a majority and some replicas fail. [RabbitMQ exchanges](https://www.rabbitmq.com/docs/exchanges) · [Quorum queues](https://www.rabbitmq.com/docs/quorum-queues)

## RabbitMQ — confirms, returns, and consumer acknowledgements

A **publisher confirm** reports whether RabbitMQ handled the publish. With the **mandatory** flag, the broker returns the message when no queue matches. A publish can get both a positive confirm and a return. Check both when the routing outcome matters.

A **consumer acknowledgement** records that a delivery has been handled. The consumer should acknowledge after its business work succeeds. If its connection closes before that, the message can be redelivered. If a producer retries after losing a confirm, it can also publish a duplicate. [RabbitMQ confirms and acknowledgements](https://www.rabbitmq.com/docs/confirms)

## RabbitMQ — retries, dead letters, and worker speed

Retry temporary failures a limited number of times, with a delay between attempts. Requeueing immediately after every failure can create a loop. A **dead-letter exchange** can send a rejected message to a failure queue when requeue is turned off. Keep enough information to find out why it failed and decide whether it is safe to replay. [RabbitMQ dead lettering](https://www.rabbitmq.com/docs/dlx)

**Prefetch** limits how many unacknowledged deliveries a subscribed consumer holds. **Concurrency** is how many consumers work in parallel. A high prefetch can leave jobs waiting behind one slow worker. Multiple workers can also finish jobs in a different order from the one in which RabbitMQ delivered them.

## Kafka — topics, partitions, and retention

A **topic** is a named stream of events. It has one or more **partitions**, each with an ordered log. An **offset** is the position of a record inside a partition. Use a stable key, such as the task ID, so related records go to the same partition with the usual partitioner and a fixed partition count. Ordering applies within that partition.

Kafka retains records independently of consumption. A new group can start reading older records that are still available. Time and size policies can remove old records. **Log compaction** is useful for keeping the latest state for each key. Use a suitable retention policy when you need the full event history. [Kafka design](https://kafka.apache.org/43/design/design/)

## Kafka — groups, offset commits, and rebalances

A **consumer group** shares the partitions. One partition is assigned to one member of a standard group at a time. If a topic has three partitions, a fourth consumer in the same group will have nothing to read from that topic. Another group can read the same records using its own offsets.

A **committed offset** tells the group where to resume. After processing offset 7, the consumer can commit 8. If it finishes the work and crashes before the commit, the group can read the same record again. **Earliest** offset reset applies when the group has no valid commit. A **rebalance** changes partition ownership when members join, leave, or stop responding. Slow processing can also trigger a rebalance if the consumer stops polling for too long. [Kafka consumer settings](https://kafka.apache.org/43/configuration/consumer-configs/)

## Kafka — producers, replication, and acknowledgements

The producer can group records into batches and compress them. Batching can improve throughput. Waiting to fill a batch can add latency. To handle a send failure, check the send result. A retry can be safe at the broker level when producer idempotence is enabled. Publishing the same business event twice still needs a stable event ID and consumer deduplication.

A partition's **leader** accepts writes and its followers copy the log. Kafka calls the replicas that are caught up enough **in-sync replicas** (ISR). With `acks=0`, the producer does not wait for a reply. With `acks=1`, it waits for the leader. With `acks=all`, it waits for the current ISR, and `min.insync.replicas` sets how many in-sync copies are required for the write. The **KRaft** controller quorum tracks metadata such as which broker leads each partition. [Kafka replication](https://kafka.apache.org/43/design/design/) · [Producer settings](https://kafka.apache.org/43/configuration/producer-configs/)

## Delivery guarantees and safe retries

- **At most once.** Recording progress first can skip work if the consumer crashes before doing it.
- **At least once.** Doing the work first allows recovery, but it can repeat after a crash. Use an idempotent consumer so reprocessing has the same business effect as processing once.
- **Exactly once within a defined scope.** Kafka transactions can commit Kafka output and consumed offsets together. A separate database or an email provider needs its own protection.

For a database change, save a unique processed event ID with the change in the same transaction. For a service that saves an assignment and must also publish its event, use a **transactional outbox**. Write the event row in the same transaction as the assignment. A relay can publish the event later and safely retry using the same event ID when the result is uncertain.

## Spring, monitoring, and choosing a broker

Spring uses `RabbitTemplate` and `@RabbitListener` for RabbitMQ. It uses `KafkaTemplate` and `@KafkaListener` for Kafka. Choose when the listener records progress and how it handles temporary and permanent errors. For RabbitMQ, watch ready messages, unacknowledged deliveries, returns, and the dead-letter queue. For Kafka, watch producer failures, rebalances, and **consumer lag**, the distance from the group's committed offset to the end of a partition.

RabbitMQ queues are a good fit when you need to route work to a set of competing workers. Kafka topics are a good fit when several services need their own view of a retained event history. Compare ordering, replay, scaling, and failure recovery for the actual use case. RabbitMQ also offers Streams for retained data. [RabbitMQ Streams](https://www.rabbitmq.com/docs/streams)

## Practice questions

Answer each question aloud before opening it.

??? question "1. Why put a broker between Task Service and Notification Service?"

    Task Service can save the assignment without waiting for the email provider. Notification work can wait and retry in the background. I would make clear that the API response confirms the assignment, while the notification may still be pending.

    **Follow-up** — What if the task commits but the event cannot be published?

??? question "2. How can two RabbitMQ services each receive the same event?"

    Give each service its own queue and bind both queues to an exchange with rules that match the event. Two consumers on the same queue compete for deliveries.

    **Follow-up** — When would you choose a topic exchange?

??? question "3. Can a RabbitMQ publish get an ACK when no queue receives the message?"

    Yes. The publisher confirm means the exchange handled the publish. A mandatory publish with no matching queue is also returned. I would track confirms and returns together.

    **Follow-up** — When does the consumer's acknowledgement happen?

??? question "4. What should happen when a notification keeps failing?"

    I would retry a temporary failure with backoff and a limit. Once the limit is reached, I would send it to the failure path, keep the reason visible, and replay it only when the cause is fixed and replay is safe.

    **Follow-up** — What can go wrong if you always requeue immediately?

??? question "5. How does prefetch affect a slow RabbitMQ consumer?"

    With high prefetch, the consumer can hold many unacknowledged jobs while it works on one. A smaller prefetch can help other available workers pick up more of the work. I would check job wait time and throughput.

    **Follow-up** — How is prefetch different from concurrency?

??? question "6. How do you preserve order for one task in Kafka?"

    Use the task ID as the key so its records go to the same partition with a stable partition count. Then process those records in order. Separate partitions can progress independently.

    **Follow-up** — Why might adding partitions change where a key goes?

??? question "7. How can Kafka audit replay events that notifications already processed?"

    The audit consumer uses a different group ID, so it has its own offsets. It can start at the earliest retained record. Notification commits only record notification progress.

    **Follow-up** — How many consumers are active in one group for a topic with three partitions?

??? question "8. What happens with acks=all and min.insync.replicas=2 if only one replica is in sync?"

    The broker cannot accept that write with the requested guarantee. It needs at least two in-sync copies. A publisher should handle the failure and retry only within its policy.

    **Follow-up** — What does acks=1 tell you?

??? question "9. What if a worker writes to the database and crashes before it records broker progress?"

    The work can be delivered again. I'd use a unique event ID and store the processed marker with the business change in the same transaction, so the same event cannot apply that change twice.

    **Follow-up** — How would you handle an external email API?

??? question "10. When would you choose Kafka over RabbitMQ queues?"

    I'd look at Kafka when independent consumers need to read and replay a shared event history. I'd look at RabbitMQ queues for routing jobs to workers that consume them from a backlog.

    **Follow-up** — How would you tell whether either system is falling behind?
