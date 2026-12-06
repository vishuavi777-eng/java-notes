# Kafka consumer groups, offsets and rebalances

Each consumer group represents one logical subscriber. Consumers in a group split partitions; under normal group assignment at most one active member owns a partition. Separate groups can independently read the same events. Four partitions and six consumers in one group leaves at least two idle; six consumers across separate groups do not share progress.

A consumer's position is the next offset to fetch; the committed offset is the next offset to resume from. If offset 17 is successfully processed, commit 18. Offsets are stored by group/topic/partition; committing does not delete records. Consumer fetch may buffer records; committing the current position after processing only part of a batch can skip unprocessed records. Commit only safe progress per partition.

```properties
spring.kafka.consumer.group-id=notification-v1
spring.kafka.consumer.enable-auto-commit=false
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.listener.ack-mode=record
```

The lab uses a record listener; the container commits after successful processing (including configured recovery). `earliest` only applies when no valid committed offset exists, not on every restart; `latest` begins at end for such a group. Use a new group or explicit reset when replaying, subject to retention. Resetting production offsets is a coordinated operational action.

Rebalance occurs when group membership/partition changes or a member misses relevant timing; ownership moves. Classic and newer consumer group protocols have different heartbeat/assignment mechanics. max.poll.interval.ms bounds time between poll calls; slow processing can cause reassignment. Session/heartbeat settings and protocol matter. Keep poll processing bounded and avoid using the KafkaConsumer concurrently; safely commit only completed work on revocation.

Lag often means log-end offset minus committed offset for a partition. It is not always elapsed time or number of visible messages (compaction/transactions/offset gaps). Check event age, partition skew, rebalances and processing throughput.

**Interview answer:** Groups parallelize partitions, offsets record next safe resume position. I commit after durable processing, handle rebalances and replay with a new group or controlled reset. Duplicate processing is possible after a crash.

References: [Kafka consumer configuration](https://kafka.apache.org/43/configuration/consumer-configs/), [Spring Kafka listener containers](https://docs.spring.io/spring-kafka/reference/kafka/receiving-messages/message-listener-container.html).
