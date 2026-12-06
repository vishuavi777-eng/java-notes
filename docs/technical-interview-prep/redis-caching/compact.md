# Redis and Caching — Compact Interview Notes

[Canonical lessons](../../redis-caching/index.md) · [Quick revision](../../quick-revision/redis-caching.md) · [Database-backed cache lab](../../redis-caching/employee-cache-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Cache-aside diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Why use Redis as a cache?

A cache keeps a copy of data that is expensive to read or compute. When the application finds the key in the cache, it has a **hit** and can skip the source read. When the key is missing, it has a **miss** and can load the value from the source. The database or service that owns the value is the **source of truth**. Decide how old a cached copy can be before adding the cache.

Redis keeps data in memory and can share cached values across application instances. A local cache avoids a network call, but each app instance keeps its own copy. With both layers, a write can require invalidation in Redis and in the app instances. Redis usually runs commands sequentially on each server. One expensive command can delay other requests.

## Data types, keys, and values

| Type | What it stores |
| --- | --- |
| String | A value such as a label, a counter, or serialized JSON |
| Hash | Fields you can read or update individually |
| List | An ordered sequence you can add to or remove from at either end |
| Set | Unique values with a membership check |
| Sorted set | Unique members ordered by a score |
| Stream | Events that consumers can read and acknowledge |

Include every input that can change the result in the cache key. For example, a tenant ID and employee ID keep two tenants' data separate. If a shared cached value has a schema, agree on the format and how it can change. A prefix can identify the service, cache, and format version.

## Cache-aside and other patterns

In **cache-aside**, the application checks Redis first. On a miss, it reads from the source and fills the cache with a TTL. On a write, it updates the source and removes the cached copy, so the next read loads the new data.

In **read-through**, a cache layer loads the value on a miss. In **write-through**, the cache layer writes to the backing store as part of the request. In **write-behind**, it sends the write to the backing store later. Write-behind needs a plan to retain accepted writes and replay them safely.

## Expiry and eviction

**TTL** means time to live. After that time, the key expires. Redis reports -1 for a key with no expiry and -2 if the key is absent. Reading a key with `GET` leaves its expiry time unchanged. When you overwrite a key with a plain `SET`, Redis clears its old TTL. Set the value and TTL together when a cache entry needs an expiry.

**Eviction** frees memory when Redis reaches its configured limit. A key can be evicted before it expires. An **LRU** policy favors keeping recently used keys. An **LFU** policy favors keeping frequently used keys. `allkeys-*` can consider any key, while `volatile-*` only considers keys with a TTL. With `noeviction`, commands that need more memory can fail. [Redis eviction policies](https://redis.io/docs/latest/develop/reference/eviction/)

## Spring caching

`@Cacheable` can return a cached value and skip the method. On a miss it calls the method and can cache the result. `@CachePut` always calls the method and can cache its result. `@CacheEvict` removes the entry, by default after a successful method call. Use the same key on reads and writes.

Spring normally applies these annotations through a proxy. If one method calls another method on the same object, the call bypasses the proxy and caching can be skipped. A cache manager configures the Redis key prefix, value format, and TTL. `sync = true` asks the provider to coordinate loads. Check the provider's behavior across app instances before relying on it. [Spring cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html)

## Invalidation and Redis failures

Evict after the database commits. If you evict earlier, a request can miss and read the old database value before the new write is visible. A reader can also fetch old data before the commit and store it after the eviction. A TTL limits the life of that cached copy. Use versions or read from the source when a stale result could break a business rule. An outbox event can tell another service to clear its copy after the change commits.

A failed Redis lookup is different from a miss. By default, Spring propagates the cache error. If Redis is optional for reads, you can allow a database fallback, with a timeout and a limit on concurrent calls. A failed eviction can leave old data after a successful database write. Log the failure and retry invalidation when the business needs recovery.

## Common load problems

- **Stampede.** The same hot key expires and many callers load it together. Coordinate one load per key and recheck the cache after waiting.
- **Penetration.** Repeated requests look up values that do not exist in the source. Validate the request and consider a short TTL for confirmed not-found results. A timeout is a different result.
- **Avalanche.** Many keys expire together, or Redis becomes unavailable and traffic floods the source. Spread expiry times with a small random delay and limit fallback traffic.
- **Hot key.** One key receives a large share of requests and can overload its Redis node. Measure the traffic and consider a short-lived local copy if stale reads are acceptable.
- **Big key.** One key holds a large value or collection. It can take longer to transfer or process, so cap the size or read it in batches.

Check hit and miss counts, Redis latency and errors, expired and evicted keys, memory use, and database load. A high hit rate can still hide a hot key.

## Redis locks

A Redis lock can help several app instances avoid doing the same cache refill. Use `SET` with `NX` to acquire an absent key and `PX` to set a lease. Store a unique token for each acquisition. On release, compare the token and delete the key in one atomic operation so a previous owner cannot delete a new owner's lock.

The lease can expire while the original worker is still running. Failover can also lose a recent lock write. For a write that needs strict protection, the resource can check a fencing token and refuse work from an older owner. [Redis distributed locks](https://redis.io/docs/latest/develop/clients/patterns/distributed-locks/)

## Persistence, availability, and messaging

**RDB** saves snapshots at points in time. **AOF** records writes and replays them on startup. A pure cache can often rebuild after restart. Replication is asynchronous, so a replica can lag. **Sentinel** helps a primary-replica deployment fail over. **Redis Cluster** spreads keys across nodes using hash slots and can also use replicas for failover.

**Pub/Sub** sends messages to connected subscribers. A disconnected subscriber can miss a cache invalidation. **Streams** keep records according to a retention policy. Consumer groups track pending records and allow consumers to acknowledge processing. Redis can also store shared sessions, rate-limit counters, and temporary idempotency keys. Consider what expiry, eviction, or failover means for each of those values.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What happens on a cache-aside miss?"

    The app reads the source, writes the value into Redis with a TTL, and returns the result. A later request can use Redis while the key is present.

    **Follow-up** — What should a write do to the cached value?

??? question "2. Can a Redis key disappear before the TTL reaches zero?"

    Yes. Under memory pressure, Redis can evict the key if its policy allows it. The app can also delete the key during invalidation. Expiration removes the key when its configured time ends.

    **Follow-up** — Which policy can remove keys that have no TTL?

??? question "3. When would you use a hash instead of storing JSON as a string?"

    I'd use a hash when I need to access or update individual fields. A serialized string is simple when callers need the full small object. Either approach needs a shared format if several services use the data.

    **Follow-up** — What else should go into a key for a search result?

??? question "4. Why could a call to an @Cacheable method skip caching?"

    With Spring's default proxy mode, a call from another method on the same bean bypasses the proxy. I can move the cached method to another Spring bean and call it through the injected reference.

    **Follow-up** — How is @CachePut different?

??? question "5. Can the cache be stale after a successful database write and eviction?"

    Yes. A concurrent reader can read the old row, pause, and fill Redis after the writer evicts the key. TTL limits how long the entry lives. If old values are unsafe, I need stronger coordination, a version check, or a source read.

    **Follow-up** — Why is it also risky to evict before commit?

??? question "6. What should the app do when Redis stops responding?"

    If Redis is optional, the app can fall back to the source with a short cache timeout and a limit on source traffic. I would track fallback reads separately and handle failed evictions because a write may have already committed.

    **Follow-up** — What does Spring's default cache error handler do?

??? question "7. How do you tell a stampede from an avalanche?"

    A stampede is many callers trying to reload one popular key. An avalanche is a broad rise in misses or fallback calls, such as after many keys expire together. I would coordinate a load per key for a stampede and spread expiry times and protect the source for an avalanche.

    **Follow-up** — When is it safe to cache a not-found result?

??? question "8. Why do Redis locks need a unique owner token?"

    The original worker might lose its lease and another worker might acquire the lock. An atomic token check and delete prevents the original worker from releasing the new owner's lock.

    **Follow-up** — What can go wrong if the original worker keeps writing after its lease expires?

??? question "9. When would you use Streams for cache invalidation?"

    I'd use Streams when a consumer needs to catch up on retained events after a restart. It can acknowledge completed work and recover pending records. Pub/Sub is suitable when only connected consumers need the message and a missed message can be handled by expiry.

    **Follow-up** — How would you recover if a database change commits before you publish the event?
