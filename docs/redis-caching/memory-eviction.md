# Redis memory, eviction and capacity

Expiration is time-based; eviction enforces memory policy. An expiring key can be evicted early. A cache should tolerate it; a lock/session/idempotency entry might not.

| Policy | Eligible keys / behavior |
| --- | --- |
| allkeys-lru / allkeys-lfu | Approximate least recent / least frequent, all keys |
| allkeys-random | Random among all keys |
| volatile-lru / volatile-lfu / volatile-random | Only keys with expiry |
| volatile-ttl | Favors keys with shortest remaining TTL |
| noeviction | Reject memory-growing writes when above limit; reads generally continue |

Volatile policies can reject writes when no eligible keys exist. Redis LRU/LFU are approximations, not an exact linked list. Check current policy with `CONFIG GET maxmemory-policy`; change only on authorized isolated environments. Do not combine disposable cache and critical locks under an allkeys policy.

```redis
INFO memory
INFO stats
MEMORY USAGE lab:employee:1
DBSIZE
```

used_memory reflects allocator-accounted usage; used_memory_rss is resident process memory as observed by the OS. Fragmentation, replication/AOF buffers, fork copy-on-write overhead, connections and allocator overhead affect capacity. maxmemory is not a strict process RSS cap.

Illustrative sizing: 500,000 representative entries averaging 600 bytes measured by MEMORY USAGE consume roughly 300 MB for those keys alone. Add overhead/buffers and free headroom based on load tests; replicas consume separate memory. Avoid giant JSON documents, unbounded lists/sets and unnecessary key length. Use scanning rather than fetching all keys in one blocking operation.

Monitor hit ratio = hits / (hits + misses) when denominator is nonzero. INFO keyspace hits/misses are instance-wide Redis lookups, not necessarily the application cache's logical ratio. Compare evicted_keys, expired_keys, memory, p95 cache latency, error rate, backend load, and replication lag. Rising evictions with increasing misses suggests capacity/policy pressure; synchronized expirations can increase misses without evictions.

**Interview answer:** I measure real entry size and working set, bound maxmemory, choose an eviction policy by workload, separate non-disposable state and monitor hit rate plus source load.

Reference: [Redis eviction policies and memory](https://redis.io/docs/latest/develop/reference/eviction/).
