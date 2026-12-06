# Cache patterns and choosing the right strategy

![Cache-aside read and write paths](../assets/diagrams/redis-cache-aside.svg)

| Pattern | Read/write mechanism | Trade-off |
| --- | --- | --- |
| Cache-aside | Application checks cache; loads source on miss; invalidates after source commit | Simple, explicit; misses and stale refill race |
| Read-through | Cache layer invokes configured source loader on miss | Caller simpler, loader/provider responsible |
| Write-through | Cache layer writes source synchronously and updates cache | Read freshness improved, still two-system failures |
| Write-behind | Cache layer acknowledges before async source write | Lower initial latency; durability, order and replay hard |
| Write-around | Write to source without filling cache, invalidate older copies | Avoid pollution by rarely-read writes; next read misses |

Redis alone does not know how to query MySQL. Application code or a configured framework supplies the loader.

## Cache-aside worked example

```java
String getDepartment(long id) {
    String key = "employee:v1:department:" + id;
    String cached = redis.opsForValue().get(key);
    if (cached != null) return cached;
    String current = repository.findDepartment(id); // throws if absent
    redis.opsForValue().set(key, current, Duration.ofSeconds(30));
    return current;
}
```

This simple example propagates Redis errors. A production version distinguishes missing from failed cache access, budgets fallback reads and handles invalidation after source commit. See [failure handling](failure-handling.md) and [consistency](cache-consistency.md).

If 1,000 requests/second have a representative 90% hit rate, approximately 100 requests/second still load the source (excluding write traffic and retries). At 0% hit during outage, all 1,000 may try the source; a circuit breaker alone will not bound database concurrency.

A practice mistake is caching an expensive query that has no repeat requests. Measure hit ratio alongside actual source load and p95 latency; include Redis overhead and invalidation cost.

**Interview answer:** I use cache-aside for most read-heavy backend APIs. I read Redis first, load on miss, set a bounded TTL and invalidate after the authoritative write. I measure actual repeat traffic and design for outages.
