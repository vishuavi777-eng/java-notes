# Persistence, replication, Sentinel and Cluster

Redis working data is in RAM but can be persisted; the persistence choice changes restart recovery, disk workload and possible loss.

| Feature | Role and trade-off |
| --- | --- |
| RDB | Point-in-time snapshots; compact backups, possible loss since latest snapshot |
| AOF | Records/replays writes; fsync policy controls loss/latency trade-offs, rewrite overhead |
| Primary/replica | Asynchronous replication, replica reads may lag |
| Sentinel | Monitors non-clustered primary/replica deployment, coordinates failover and provides discovery |
| Cluster | Shards keys across 16,384 hash slots; replicas can fail over; clients handle MOVED/ASK redirects |

RDB/AOF may both be enabled. AOF everysec usually limits loss in typical crashes to about one second, not a zero-loss guarantee. Persistence is not a backup strategy by itself; test restores. Forking snapshot/rewrite can create copy-on-write memory pressure. Pure caches can often rebuild, assuming backend capacity.

Replication is asynchronous. A primary can accept an acknowledged write and fail before replication; replica promotion may lose it, and reads from replicas may be stale. WAIT can improve acknowledgement confidence but does not make Redis strongly consistent. Sentinel requires a suitable independent quorum and majority authorization for failover. Cluster handles horizontal partitioning; it does not split one hot key among all nodes.

Multi-key commands, transactions or scripts touching multiple keys in Redis Cluster generally require those keys in the same slot. Hash tags such as `employee:{42}:profile` and `employee:{42}:version` co-locate the relevant keys. Do not assign all keys the same tag (defeats sharding). Cluster client discovery and reconnects matter; test failover with your actual driver configuration.

Choose topology from availability, memory and throughput needs, not buzzwords. Separate critical coordination state from evictable caches and plan persistence, ACL/TLS, monitoring and backup. Bare standalone lab deliberately disables persistence and has no failover.

**Interview answer:** RDB is snapshots, AOF records writes; replication provides copies. Sentinel handles failover for the non-sharded deployment; Cluster provides sharding and failover. Asynchronous failover can lose recent acknowledged writes, so design for that.

References: [Redis persistence](https://redis.io/docs/latest/operate/oss_and_stack/management/persistence/), [Replication](https://redis.io/docs/latest/operate/oss_and_stack/management/replication/), [Sentinel](https://redis.io/docs/latest/operate/oss_and_stack/management/sentinel/), [Cluster](https://redis.io/docs/latest/operate/oss_and_stack/management/scaling/).
