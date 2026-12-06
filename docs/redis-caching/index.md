# Redis and Caching

A cache is a faster, usually disposable copy of data. Redis is a networked in-memory data-structure store that can serve as that cache, but not every Redis workload is disposable. Start with the source of truth, freshness requirements and the failure model.

| Stage | Lessons |
| --- | --- |
| Fundamentals | [Architecture and request lifecycle](architecture.md), [Keys, serialization and Spring Data Redis](keys-serialization.md), [Data structures](data-structures.md), [TTL and expiration](ttl-expiration.md) |
| Spring | [Cache patterns](cache-patterns.md), [Spring Cache annotations](spring-cache-annotations.md), [Cache manager configuration](cache-configuration.md), [Invalidation and transactions](cache-consistency.md) |
| Production | [Cache failure handling](failure-handling.md), [Stampede and other load problems](load-problems.md), [Memory and eviction](memory-eviction.md), [Distributed locking and atomicity](distributed-locking.md) |
| Distributed systems | [Persistence, replication, Sentinel and Cluster](availability.md), [Redis in microservices](microservices.md) |
| Practice | [Employee department lab](employee-cache-lab.md), [Quick revision](../quick-revision/redis-caching.md), [Study tracker](../study-tracker/redis-caching-progress.md) |

The code baseline is Java 17, Spring Boot 4.1.0, and a locally isolated Redis 7.4+ instance. Hash field expiration requires Redis 7.4 or later. The actual Maven/Redis runtime checks remain pending on a machine with the necessary tools.
