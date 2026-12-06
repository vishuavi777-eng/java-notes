# Redis and Caching Quick Revision

| Question | Interview answer |
| --- | --- |
| Why Redis? | Memory-based data structures, fast common commands, shared reuse; network and serializing costs still apply. |
| What is RedisTemplate? | Spring high-level client; serializers convert objects to bytes, connection factory and Lettuce/Jedis execute commands. |
| String vs Hash? | Whole object or atomic counter vs fields accessed separately. |
| List vs Set vs ZSet? | Ordered sequence vs unique membership vs unique members ordered by score. |
| TTL vs eviction? | TTL is time-based expiration; eviction is memory-pressure removal. Redis 7.4+ supports hash-field expiration too. |
| Cache-aside? | Check cache, load source on miss, fill with TTL; commit source then evict on write. |
| Cacheable vs CachePut vs CacheEvict? | Skip method on hit; always execute and refresh; remove entry. |
| Self-invocation? | An internal call bypasses default Spring cache proxy. |
| Transaction timing? | Successful method return isn't necessarily commit. Transaction-aware cache defers ordinary changes; stale refill can still race. |
| Redis down? | Optional read cache can fall back with short timeout and bounded DB concurrency; failed eviction needs reconciliation. |
| Stampede vs avalanche? | One popular expired key vs many keys/outage; single-flight vs jitter and capacity. |
| Penetration? | Repeated missing IDs; validate, rate-limit, cache confirmed absence briefly. |
| Hot key vs big key? | Too much traffic to one key vs oversized data; high hit rate can hide either issue. |
| Distributed lock? | SET NX PX, unique owner, atomic compare-and-delete; lease expiry and failover can permit overlapping work. |
| Fencing? | Resource rejects stale monotonic tokens; ownership UUID isn't fencing. |
| RDB vs AOF? | Snapshots vs write log; both have durability/performance trade-offs. |
| Sentinel vs Cluster? | Failover of non-sharded primary/replica vs hash-slot sharding and failover. |
| Pub/Sub vs Streams? | Live broadcast without offline history vs retained event IDs and consumer-group pending acknowledgements. |

**Employee/Task answer:** Cache department labels by employee ID or correctly scoped query. Allow a bounded amount of stale data, invalidate after commit, and never treat Redis failure as confirmed absence. Keep employee ownership with Employee Service. Durable security and idempotency invariants need a separate failure policy.

[Detailed lessons](../redis-caching/index.md) · [Hands-on lab](../redis-caching/employee-cache-lab.md) · [Tracker](../study-tracker/redis-caching-progress.md)
