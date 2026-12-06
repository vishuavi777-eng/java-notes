# Redis and Caching — Deep Preparation Notes

[Canonical lessons](../../redis-caching/index.md) · [Quick revision](../../quick-revision/redis-caching.md) · [Database-backed cache lab](../../redis-caching/employee-cache-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Cache-aside diagram](diagrams.md)

These notes follow the extracted Redis Caching Masterclass. Parts 1–2 cover Redis and its data types, Part 3 covers Spring caching, Part 4 covers cache design and failures, and Parts 5–6 introduce locks and shared Redis use across services. [Original conversation](https://chatgpt.com/share/6b105bfc-d034-83e8-a468-25d223344e6d)

## 1. What Redis does

A **cache** stores a copy of data so that repeated reads can finish faster and use less work from the source. A database, another service, or a slow calculation can be the source. First decide which reads are expensive, which requests reuse the same value, and how old that value can be. An employee's department label can often be cached. A privilege check may need more current information.

Redis keeps its working data in memory and provides commands for several data types. Java clients such as Lettuce and Jedis send commands over a network connection using the Redis protocol, RESP. Common commands avoid disk reads and do little work on the server. Network latency, serialization, and command cost still affect response time. Redis normally executes commands sequentially per server instance, while I/O and background work can use other threads or processes. A slow command can hold up unrelated commands on that instance. Use `SCAN` in batches when exploring a large keyspace and check command complexity before fetching a large collection. [Redis client protocols](https://redis.io/docs/latest/develop/reference/protocol-spec/) · [Redis latency guide](https://redis.io/docs/latest/operate/oss_and_stack/management/optimization/latency/)

An in-process cache is close to the caller and avoids a network trip. Each app instance holds its own copy, so different instances can see different values. A shared Redis cache lets app instances reuse entries. If you use both, plan how the application clears the local copy when a value changes.

## 2. Choose a data type and a key

| Redis type | When it fits | Commands to know |
| --- | --- | --- |
| String | One cached value, a serialized object, or a counter | `GET`, `SET`, `INCR` |
| Hash | An object whose individual fields need separate reads or updates | `HSET`, `HGET`, `HGETALL` |
| List | An ordered sequence where you add or take items at either end | `LPUSH`, `RPOP`, `BRPOP` |
| Set | Unique membership, such as a user's tags | `SADD`, `SISMEMBER`, `SINTER` |
| Sorted set | Members ranked by scores, such as leaderboard positions | `ZADD`, `ZRANGE`, `ZREVRANK` |
| Stream | A retained sequence of events with IDs and consumer groups | `XADD`, `XREADGROUP`, `XACK` |

A Redis string can hold plain text or bytes. Spring can store an entire JSON object as one string value. A Redis hash lets you address individual fields. Pick a hash if partial access matters. If every request reads one small object, one serialized value can be simpler. [Redis data types](https://redis.io/docs/latest/develop/data-types/)

A cache key needs to include every input that changes the answer. For example, `employee:v1:department:tenant-23:42` separates tenants and leaves room for a schema version. A list or search key may also depend on filters, page number, sort order, and locale. Keep key construction consistent between reads and invalidation. Include authorization scope when callers can receive different results, and perform the permission check for every request.

Agree on the value format before several services share a key. UTF-8 text works for a department name. For an object, use an explicit schema and agree on how to deploy schema changes. With separate key versions, plan how long to retain earlier versions.

## 3. TTL, expiration, and eviction

**TTL** is the time left before a key expires. `SET employee:42:department Engineering EX 30` sets the payload and a 30-second expiry in one command. This avoids leaving a key with no expiry if the app stops between setting the value and setting the timer. A plain `SET` that overwrites the key clears its old TTL. Use an expiry option for a fresh TTL, or `KEEPTTL` to keep the existing one. `TTL` returns seconds remaining, -1 for an existing key without expiry, and -2 for a missing key. `PTTL` reports milliseconds. [SET](https://redis.io/docs/latest/commands/set/) · [TTL](https://redis.io/docs/latest/commands/ttl/)

Redis recognizes expired keys when commands access them and also checks keys in the background. An ordinary `GET` leaves the expiry time alone. In the lab, TTL starts on each cache fill. Some designs use a **time to idle**, which extends an entry's lifetime on access. Extending lifetime can keep a frequently read value stale longer if invalidation fails. Choose TTL from the freshness requirement and source capacity. [Redis expiration](https://redis.io/docs/latest/commands/expire/) · [Spring Data Redis expiration](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html)

**Eviction** happens when Redis needs to make room under `maxmemory`. A key can be evicted before its TTL ends.

| Policy | How it chooses |
| --- | --- |
| `allkeys-lru` | Favors removing keys used least recently. Any key can be selected. |
| `allkeys-lfu` | Favors removing keys used least often. Any key can be selected. |
| `volatile-lru` and `volatile-lfu` | Apply recent or frequent use rules to keys with an expiry. |
| `volatile-ttl` | Favors removing keys that expire soonest. |
| `noeviction` | Keeps existing keys. Commands that would add memory can fail when the limit is reached. |

Redis approximates LRU and LFU. With a volatile policy, a server can reject writes when it needs memory and has no eligible keys. A cache can usually rebuild its keys. Sessions and coordination keys can have a higher cost if Redis drops them early. Separate workloads when their retention or eviction needs differ. Measure representative keys with `MEMORY USAGE` and leave room for metadata and server overhead. [Redis eviction policies](https://redis.io/docs/latest/develop/reference/eviction/) · [MEMORY USAGE](https://redis.io/docs/latest/commands/memory-usage/)

## 4. Pick a caching pattern

- **Cache-aside.** The caller checks Redis. On a miss it reads the source, fills Redis with a TTL, and returns the value. A source update usually invalidates the matching entry. This is the Spring Boot lab's flow.
- **Read-through.** The caller asks the cache, and a cache layer loads missing values through a configured loader.
- **Write-through.** A cache layer forwards writes to the source as part of the same request and updates the cached copy. Design how to recover when only one write succeeds.
- **Write-behind.** A layer accepts the write and sends it to the backing store later. It can reduce write latency. You need a durability plan for accepted writes and rules for ordering and retry.

Run the [hands-on tutorial](tutorial.md#3-observe-a-miss-a-hit-and-expiry) to see one miss, one hit, and another miss after expiry.

## 5. What Spring does on a cached method call

Enable caching with `@EnableCaching` and choose a cache implementation. In Spring Data Redis, a `RedisCacheManager` owns cache names and configuration such as prefixes, value serialization, and TTL. Spring intercepts calls through a proxy in the default mode. Calling a cacheable method from another method on the same object bypasses that proxy. A common fix is to move the cacheable operation to a separate injected service. [Spring cache annotations and proxy behavior](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html)

| Annotation | What happens |
| --- | --- |
| `@Cacheable` | Checks the key first. A hit returns the cached value. A miss calls the method and caches a successful result when allowed. |
| `@CachePut` | Always calls the method and can store its result under the specified key. |
| `@CacheEvict` | Removes a key. By default it runs after the method returns successfully. `beforeInvocation = true` evicts before the call, even if the method later fails. |

Use the same cache name and key inputs for a read and its update or eviction. A cache name prefix separates keys from different caches. Decide whether nulls belong in the cache. A cached not-found result can use a short TTL through a separate cache configuration. An exception, such as a timeout or the lab's 404, follows the method's error path.

`@Cacheable(sync = true)` asks the cache provider to coordinate concurrent loads. The behavior depends on the provider and its configuration. Verify protection across application instances before relying on it for a shared Redis cache. [Synchronized caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html#cache-annotations-cacheable-synchronized) · [Redis cache writer modes](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html)

## 6. Invalidate after the database changes

For a cache-aside write, update the source, commit its transaction, then delete the entry. If the cache is cleared before commit, a reader can miss, read the old committed row, and put it back into Redis. A transaction-aware cache can defer ordinary puts and evictions until after commit when they run inside a managed transaction. An `AFTER_COMMIT` event listener is another way to schedule invalidation. Verify the behavior when the transaction rolls back. [Transaction-aware cache decorator](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/cache/transaction/TransactionAwareCacheDecorator.html)

There is still a race between independent requests.

1. A reader misses the cache and reads Engineering from the database.
2. A writer commits Platform and evicts the Redis key.
3. The reader finishes late and stores Engineering.

A TTL limits how long that particular stored copy survives. For a stronger guarantee, use versions and make the cache population check an up-to-date version or stored version marker atomically. A rule that needs current data can read from the authoritative store. For cross-service invalidation, the service that owns the row can write an outbox record in the same transaction as the change. A publisher delivers the event and consumers clear or refresh their copies. Consumers should handle repeats and use versions if out-of-order events can overwrite a newer value. [Outbox and service boundaries](../microservices-architecture/deep.md)

## 7. When Redis is down

Treat a missing key and a failed Redis call differently. A miss is a normal lookup result. A timeout or connection failure means the app could not check the key. Spring's default cache error handler propagates that failure. [See the behavior in the lab](tutorial.md#5-stop-redis-and-observe-the-default-failure) · [Spring default cache error handler](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/cache/interceptor/SimpleCacheErrorHandler.html)

For an optional read cache, the app can **fail open** by letting the source serve the request when Redis fails. Set a short Redis timeout and limit concurrent source reads so an outage cannot send every request to the database at once. If the source reaches capacity, return an explicit error. Count fallback reads separately from normal misses.

A failed eviction is a different case. The source write may have committed and an old key may survive. Retry invalidation through a durable event or job when the business needs recovery, and keep TTL as a backup limit. Decide what the API should report based on which operations actually succeeded. [Timeouts, circuit breakers, and bulkheads](../resilience4j/deep.md)

## 8. Diagnose unusual load

| Problem | What you see | How to respond |
| --- | --- | --- |
| Cache stampede | Many callers miss the same popular key and load the source together. | Coordinate one load per key. If a caller waits for a lock, check the cache again after acquiring it. Bound the wait. |
| Cache penetration | Repeated requests ask for keys the source does not have. | Validate inputs, rate-limit repeated traffic, and briefly cache confirmed missing results if the business allows it. Reserve negative entries for confirmed misses. |
| Cache avalanche | Many entries expire together or Redis becomes unavailable, and source traffic jumps. | Spread expiries with small random delays, warm useful entries gradually, and limit fallback traffic. |
| Hot key | Requests focus on one key and overload the node that serves it, even with a high hit rate. | Measure traffic by key or key family. If short-lived copies are okay, use a local cache. A single Cluster key lives in one slot. |
| Big key | One value or collection uses a lot of memory or takes a long time to transfer or process. | Limit payload and collection size. Fetch in smaller batches where appropriate. |

Start with cache hit and miss counts, cache latency and errors, source request rate and latency, memory use, and expired and evicted keys. A rise in evictions suggests memory pressure. A fall in the hit rate with no eviction spike could come from a new deployment prefix, a synchronized wave of expiries, or a change in traffic. Track timeouts separately so they do not look like ordinary misses.

## 9. Distributed locks and atomic commands

Use one atomic command when one command can represent the change. For example, `INCR` updates a counter without an app-side read and write. When several app instances need to coordinate a cache refill, a short Redis lock can help them take turns.

With one Redis instance, acquire the lock using `SET lock-key unique-owner NX PX 5000`. `NX` requires the key to be absent. `PX` supplies the lease in milliseconds, so it can expire if the owner crashes. To release it, compare the stored owner token and delete in one atomic operation. A separate `GET` and `DEL` can delete a new owner's lock after the first owner's lease expires. The [lock exercise](tutorial.md#6-try-a-lock-with-a-lease) shows this ownership check with Lua. [Redis distributed locks](https://redis.io/docs/latest/develop/clients/patterns/distributed-locks/)

A stalled worker can resume after its lease expires. Async replication also means failover can lose a recently acquired lock. For a correctness-critical write, a **fencing token** is an increasing number attached to each acquisition. The resource being written must check it and reject an older token once it has accepted a newer one. Some Redisson locks can renew an active lease through a watchdog when acquired without a fixed lease. Where exclusivity matters, check worker pauses, failover, and protection at the resource itself. [Redisson lock behavior](https://redisson.pro/docs/data-and-services/locks-and-synchronizers/)

## 10. Persistence, replicas, and Cluster

**RDB** writes point-in-time snapshots. Recovery can lose changes made after the last snapshot. **AOF** records write operations and replays them on startup. Its possible data loss and write cost depend on when it syncs to disk. A disposable cache can rebuild from the source, although a cold restart can increase source load. [Redis persistence](https://redis.io/docs/latest/operate/oss_and_stack/management/persistence/)

**Replication** copies data from a primary to replicas asynchronously. A replica can serve an older value. A promoted replica can lack recent writes. **Sentinel** monitors primary-replica deployments and coordinates failover without sharding the keyspace. **Redis Cluster** splits keys across hash slots that are assigned to nodes. A client must follow slot ownership. If a multi-key command requires its keys in the same slot, a common hash tag such as `{employee:42}` groups those keys. [Replication](https://redis.io/docs/latest/operate/oss_and_stack/management/replication/) · [Sentinel](https://redis.io/docs/latest/operate/oss_and_stack/management/sentinel/) · [Redis Cluster](https://redis.io/docs/latest/operate/oss_and_stack/management/scaling/)

## 11. Other Redis use cases in services

**Pub/Sub** can tell currently connected app instances to drop a local entry. A subscriber that disconnects can miss the message, so a local TTL can help the copy recover. **Streams** keep messages according to their retention settings. A consumer group distributes messages and tracks pending deliveries until they are acknowledged. Consumers need a plan for abandoned pending messages and for repeated processing after a crash. [Redis Pub/Sub](https://redis.io/docs/latest/develop/pubsub/) · [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams/)

Redis can also hold shared sessions, rate-limit counters, or temporary idempotency results. For a rate-limit counter, set the window expiry as part of the atomic operation that starts the window. For idempotency, decide what happens if the key expires or is evicted and a client retries a successful write. Business operations that must never be duplicated often need a durable key recorded with the write.

For an interview design, name the source of truth, describe the hit and miss path, then explain how writes, concurrent fills, and Redis failures affect the answer. [Practice questions](compact.md#practice-questions)
