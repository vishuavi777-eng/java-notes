# RedisCacheManager configuration

Boot detects a cache provider when caching is enabled and no custom manager/resolver is supplied. Use starter-cache and starter-data-redis. For less control, select Redis with `spring.cache.type=redis` and set `spring.cache.redis.time-to-live=30s`. A custom manager bean overrides auto-configured cache manager behavior.

The following uses the RedisCacheConfiguration, RedisCacheManager, RedisCacheWriter and BatchStrategies classes in `org.springframework.data.redis.cache`, and SerializationPair from `RedisSerializationContext`.

```java
@Bean
RedisCacheManager cacheManager(RedisConnectionFactory factory) {
    var defaults = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofSeconds(30))
        .disableCachingNullValues()
        .computePrefixWith(name -> "employee:v1:" + name + ":")
        .serializeValuesWith(SerializationPair.fromSerializer(
            StringRedisSerializer.UTF_8));

    return RedisCacheManager.builder(
            RedisCacheWriter.nonLockingRedisCacheWriter(
                factory, BatchStrategies.scan(1000)))
        .cacheDefaults(defaults)
        .withCacheConfiguration("employee-departments", defaults)
        .withCacheConfiguration("department-summary",
            defaults.entryTtl(Duration.ofSeconds(10)))
        .disableCreateOnMissingCache()
        .transactionAware()
        .enableStatistics()
        .build();
}
```

This is a string value manager; do not write arbitrary DTOs into those caches. Use a suitable typed serializer for object caches. Prefixing prevents cross-cache name collision. A fixed list of cache names catches typos; disable null caching if absent values are not intended. A null result must not be submitted to a cache configured to reject nulls: use `unless="#result == null"` or a deliberate negative sentinel.

Default Redis cache config uses string keys, Java serialization for values, allows null, no expiry; default writer is non-locking with KEYS-based clearing and transaction awareness off. Explicit config makes behavior predictable. SCAN-based clearing rides a cursor and is supported with Lettuce; confirm driver/topology support. It is not atomic and concurrent writes may survive/appear during clearing.

Non-locking cache writer permits concurrent operations; multi-command operations can overlap. Locking writer adds a **cache-level** lock (not per-entry) and round trips; do not equate it to business correctness or distributed per-key single-flight. Dynamic TTL is supported via TtlFunction; verify version and null/value semantics before using it. enableStatistics gives local cache-instance snapshots, not a global Redis metric.

See [transaction-aware invalidation](cache-consistency.md), [expiration](ttl-expiration.md), and the [lab](employee-cache-lab.md) for explicit config. Reference: [Spring Data Redis caching](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html).
