# Kafka replication, ISR and KRaft

Replication is per partition. A leader accepts producer writes and normal consumer fetches; followers replicate. ISR contains replicas sufficiently caught up by Kafka's criteria, not necessarily identical at every moment.

| Setting | Meaning |
| --- | --- |
| Replication factor | Total copies per partition including leader |
| acks=0 | No broker acknowledgement |
| acks=1 | Leader acknowledges without waiting for other ISR |
| acks=all | Leader waits for current ISR acknowledgement; min.insync.replicas gates writes |
| min.insync.replicas | Required ISR size for writes with acks=all |

Example replication factor 3, min ISR 2, acks all: at ISR size 3 writes accepted when acknowledged by ISR; at size 2 still accepted; at size 1 broker rejects reliable writes until ISR recovers. This trades availability for durability. acks all does not mean all configured replicas if some have left ISR. The high watermark represents replicated progress visible to ordinary consumers; transactional read_committed additionally respects the last stable offset and filters aborted records.

Kafka elects a new eligible leader when one fails. Unclean leader election can restore availability with a stale replica and lose acknowledged data; decide that trade-off explicitly. Network partitions, disk failures and configuration affect durability. Do not claim impossible data loss.

KRaft stores metadata in a controller quorum rather than ZooKeeper. Modern Kafka 4.x is KRaft-only; older clusters used ZooKeeper. Controller roles manage metadata and election; broker roles serve partition data. Combined single-node controller/broker is useful for a local lab but not an HA topology. Use dedicated controller quorum and multiple brokers in production as appropriate.

**Interview answer:** Replication protects data per partition. ISR and acks all with min ISR trade availability for safer writes. KRaft controller quorum manages metadata without ZooKeeper in Kafka 4.x.

References: [Kafka design and replication](https://kafka.apache.org/documentation/#design_replicatedlog), [KRaft](https://kafka.apache.org/43/operations/kraft/).
