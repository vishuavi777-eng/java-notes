# TTL, expiration and time-to-idle

TTL is the remaining lifetime before a key becomes logically expired. Redis removes expired keys on access and through background expiration. Eviction for memory pressure is separate and may happen before TTL.

```redis
SET lab:dept:1 Engineering EX 30
TTL lab:dept:1
PTTL lab:dept:1
EXPIRE lab:dept:1 60
PERSIST lab:dept:1
TTL lab:dept:1
DEL lab:dept:1
TTL lab:dept:1
```

TTL returns seconds, PTTL milliseconds; -1 means the key exists without expiry, -2 means it does not exist. EXPIRE changes key lifetime; PERSIST removes expiry. SET with EX or PX establishes value and expiry atomically. An ordinary SET overwrite removes old expiry; use EX/PX or KEEPTTL. INCR, HSET and similar in-place changes normally preserve key TTL. Hash field expiry is a separate Redis 7.4+ feature.

```java
redis.opsForValue().set(key, value, Duration.ofSeconds(30));
redis.expire(key, Duration.ofMinutes(2));
Long seconds = redis.getExpire(key, TimeUnit.SECONDS);
```

A read does not normally refresh TTL. Time-to-idle (TTI) extends expiry on access. Spring Data Redis implements opt-in TTI-like behavior for cached reads using GETEX (Redis 6.2+); all access paths must use expiry-refreshing commands for consistent semantics. Frequently read stale values can then outlive the original freshness budget.

## Choose a TTL

- Reference data that changes rarely: minutes or longer, with invalidation as required.
- Dashboard summary: tens of seconds if business tolerates small lag.
- Confirmed missing record: short negative TTL, not a cached outage.
- Security token or lease: align with exact validity/failure policy, not generic cache behavior.

Give the value a maximum age, not just an arbitrary duration. Use random jitter to spread expiries without exceeding the permitted staleness window. A TTL of 25–30 seconds spreads reloads and never exceeds a 30-second target for each fill. TTL does not guarantee freshness relative to a concurrent database write.

**Interview answer:** TTL governs expiration; eviction is memory-pressure removal. I attach a TTL atomically, choose it by freshness and reload capacity, and use explicit invalidation for writes.

References: [SET](https://redis.io/docs/latest/commands/set/), [EXPIRE](https://redis.io/docs/latest/commands/expire/), [Spring Data Redis expiration](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html).
