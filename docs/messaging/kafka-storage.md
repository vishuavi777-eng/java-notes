# Kafka topics, partitions and log storage

Kafka is a distributed append-only log. Topics contain partitions; a partition has monotonically increasing offsets for records. Consumers read at positions and track progress independently. Reading does not delete a record.

![Kafka partitions and groups](../assets/diagrams/kafka-partitions-groups.svg)

A producer generally uses the key to select a partition (unless explicit partition/custom logic). Events with the same key under stable partition selection go to the same partition; Kafka orders records within the partition, not across a topic. Changing partition count can change the key-to-partition mapping; plan migrations and version checks for ordering-sensitive aggregate events. Null-key records use producer partitioning behavior, not necessarily a simple round robin.

Records are stored in log segments; older segments become eligible for deletion based on configured retention time/size and cleanup interval, not consumer ACK. A slow consumer can fall behind retention and lose access to earlier records. Log compaction retains a recent value for each key subject to cleanup timing; it is not a relational database or guaranteed immediate deduplication. Tombstones represent deletions in compacted topics and can expire. Policies can combine compact and delete.

The broker uses disk append, batching, OS page cache and efficient network paths for high throughput; it is not exclusively memory-based. Very large messages or skewed keys hurt throughput. Compression saves network/disk at CPU cost.

**Interview answer:** Kafka partitions provide ordered logs and parallelism. Consumer offsets are independent progress markers; retention/compaction govern storage. Choose keys by ordering boundary, watch skew and retention, not just partition count.

Reference: [Kafka design](https://kafka.apache.org/documentation/#design), [Topic configuration](https://kafka.apache.org/43/configuration/topic-configs/).
