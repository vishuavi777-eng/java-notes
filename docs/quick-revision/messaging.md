# RabbitMQ and Kafka Quick Revision

| Question | Spoken answer |
| --- | --- |
| Why broker? | Decouple slow downstream work from API; buffer load and handle retry, ordering and backlog explicitly. |
| RabbitMQ exchange types? | Direct exact key, fanout all bindings, topic wildcards, headers match attributes. |
| Connection vs channel? | Network connection vs lightweight AMQP session; delivery tags scoped to channel. |
| Confirm vs return vs ACK? | Confirm broker handling; return unroutable mandatory publish; consumer ACK successful processing. |
| Durable vs persistent? | Topology survives restart vs message persistence; quorum adds replication. |
| Requeue vs DLQ? | Requeue is redelivery; bounded retries and DLX route exhausted failures to DLQ. |
| Prefetch vs concurrency? | Outstanding unacked deliveries vs number of workers. |
| Kafka partition? | Ordered log segment sequence, key determines partition under stable routing; no topic-wide order. |
| Consumer group? | Shares partitions among members; separate groups have separate offsets. |
| Commit 18? | Resume at offset 18 after successfully processing through 17. |
| Retention vs compaction? | Time/size deletion vs retain recent values by key; consumption doesn't delete records. |
| ISR and acks all? | Wait for current ISR; min ISR gates reliable writes. |
| KRaft? | Metadata controller quorum; Kafka 4.x does not use ZooKeeper. |
| Producer idempotence? | Deduplicates supported producer retries, not arbitrary application sends. |
| Kafka transaction? | Atomic Kafka output plus input offsets; not an external SQL or HTTP transaction. |
| Outbox and inbox? | Task + outbox same DB commit; relay retries; consumer dedup marker + effect same commit. |
| Choose Rabbit or Kafka? | Routing/work queues vs retained event history/replay; decide by requirements. |
| Monitoring? | Backlog/lag age, unacked/commits, confirms, retries, dead letters, outbox and replication health. |

**Employee/Task answer:** A task API commits its task and outbox; Notification Service processes asynchronously. Publication success is not business success. I acknowledge/commit only after durable effect, handle retries with bounded backoff, inspect dead letters and deduplicate using event IDs.

[Detailed lessons](../messaging/index.md) · [Practical lab](../messaging/task-notification-lab.md) · [Tracker](../study-tracker/messaging-progress.md)
