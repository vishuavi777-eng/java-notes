# Milestone 11 — Redis and Caching audit

## Scope and source review

Reviewed the original *Redis Caching Masterclass* (Parts 1–5 and the beginning/planned scope of Part 6), the existing Redis deep, compact, visual and hands-on tutorial pages, backend system design caching, Spring notes and trackers. The original conversation is the concept inventory, not published transcript content. Prior deep notes were generally sound but were compressed; the new module provides detailed canonical lessons and practical commands. Existing URLs and anchors are retained.

| Original/concept area | Baseline finding | Canonical target |
| --- | --- | --- |
| Redis vs DB/in-process cache, memory/thread architecture, RESP, client lifecycle | Adequate compressed theory, diagram missing | architecture; request-lifecycle diagram |
| Spring client configuration, StringRedisTemplate vs RedisTemplate, JDK/JSON serializers and key names | Partial; explain Boot 4/Jackson 3 names | keys-serialization |
| Strings, hashes, lists, sets and sorted sets, commands, complexity and Spring equivalents | Partial table only; hash field expiry version detail | data-structures; real command checks |
| TTL/PTTL, atomic expiry, KEEPTTL, in-place updates, active/passive expiry, TTI | Adequate summary, practice and new API details separate | ttl-expiration |
| Cache-aside, read-through, write-through/behind, write-around, DB load | Adequate summary | cache-patterns, quantitative example |
| Spring caching proxy, key generation, SpEL, condition/unless, sync, @Cacheable/@CachePut/@CacheEvict/@Caching | Partial | spring-cache-annotations |
| CacheManager, per-cache config, serializers, null, prefix, statistics, SCAN batch clearing, locking writer, dynamic TTL | Partial | cache-configuration |
| Transaction timing, rollback, concurrent stale refill, list invalidation/outbox | Adequate theory, practical rollback missing | cache-consistency; stale-refill diagram; JDBC lab |
| Cache failure vs miss, strict vs optional, bounded fallback, failed eviction | Adequate theory; existing tutorial only strict mode | failure-handling; explicit error handler and source semaphore |
| Penetration, stampede, avalanche, hot/big keys, negative caching, Bloom filter, jitter, local/distributed single-flight | Partial | load-problems; single-flight diagram |
| Capacity, policies, RSS, representative size, metrics | Partial | memory-eviction |
| Atomic commands, MULTI/EXEC/WATCH, NX/PX, Lua, lease renewal, Redisson, Redlock, fencing and alternatives | Adequate summary with more practice needed | distributed-locking; lease/fencing diagram; real Redis smoke |
| RDB, AOF, replica lag, Sentinel, Cluster slots, hash tags | Adequate compressed baseline | availability |
| Part 6 cross-service invalidation, Pub/Sub, Streams, sessions, rate limiting, idempotency | Partially covered in prior notes, planned in original | microservices; distinguish durable effects and retention |
| End-to-end Employee/Task implementation and revision | Minimal map-backed tutorial already exists | employee-cache-lab; actual JDBC transaction source and cache error policy; dedicated quick revision/tracker |

## Version-sensitive checks

- [Spring Boot cache auto-configuration](https://docs.spring.io/spring-boot/reference/io/caching.html), [Spring Cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html), [Spring Data Redis cache](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html) and [templates](https://docs.spring.io/spring-data/redis/reference/redis/template.html): Boot 4.1.0 baseline, explicit string serializers, cache writer locking scope, transaction awareness, TTI and statistics.
- [Redis hash field expiry](https://redis.io/docs/latest/commands/hexpire/): Redis 7.4+; HSET clears field-specific expiry when overwriting; key TTL is distinct.
- [Redis memory policy](https://redis.io/docs/latest/develop/reference/eviction/), [locking](https://redis.io/docs/latest/develop/use/patterns/distributed-locks/), and linked Redis command/topology docs: do not confuse eviction with expiry or leases with strict distributed mutual exclusion.
- Source data, lock and Redis availability behavior are differentiated; Redis is not an atomic extension of a relational transaction.

## Practical verification

- Eleven Python reference checks passed using SQLite transactions and deterministic cache/lease state, including hit and miss, expiry, committed update, real rollback, confirmed 404, strict/cache-optional failure, bounded fallback, failed eviction with committed source, stale refill race, lease ownership and fencing.
- Added separate real Redis 7.4+ command assertions and live Spring/H2/Redis HTTP smoke scripts. They require the corresponding installed runtime and are not claimed as passed.
- The JDBC lab deliberately omits persistent source/production authentication, durable outbox, fleet-wide single-flight, actual HA Redis deployment, and production telemetry. Their designs and caveats are covered in the lessons. The lab's source and counters reset on app restart.

- Static checks passed: all 18 new documentation pages appear in navigation (372 targets total); changed relative links, prior Redis headings/anchors, POM/SVG XML, YAML, Python syntax, and JavaScript syntax checked. The existing tracker gains one section and content root; other behavior is unchanged.
- Runtime attempts blocked by missing redis-server/redis-cli, Maven, and MkDocs module. The live Redis command test cannot start Redis, and the HTTP smoke test cannot start without the Maven-built jar. No claim of successful Java compilation or strict MkDocs rendering is made.
