# Atomicity and distributed locking

Start with the simplest atomic operation: INCR, HINCRBY, SET with NX/PX or a server-side Lua script. A client-side GET then SET is not atomic. Redis MULTI queues commands until EXEC; they execute without interleaving, but command errors do not roll back successful commands. WATCH is optimistic check-and-retry; network ambiguity remains. Lua executes atomically relative to other commands, so keep scripts short.

## Single Redis lease

```redis
SET lab:lock:employee:1 unique-owner-a NX PX 5000
```

NX means only if absent; PX sets lease in milliseconds. A fresh UUID is required per acquisition. If the owner crashes, the lease expires. Do not acquire with SETNX then separately EXPIRE, which can leave a permanent lock.

```java
String token = UUID.randomUUID().toString();
Boolean acquired = redis.opsForValue()
    .setIfAbsent(key, token, Duration.ofSeconds(5));
if (!Boolean.TRUE.equals(acquired)) {
    // Return a bounded retry/recheck or busy response; never run the work.
    return;
}
try {
    loadIfStillMissing();
} finally {
    redis.execute(releaseScript, List.of(key), token);
}
```

Define releaseScript with `new DefaultRedisScript<>(lua, Long.class)` and Lua:

```lua
if redis.call("GET", KEYS[1]) == ARGV[1] then
    return redis.call("DEL", KEYS[1])
end
return 0
```

GET then DEL as separate commands is unsafe: A's lease expires, B acquires, A deletes B's lock. Lua checks owner and deletes atomically. A failed unlock may be ambiguous; expiry provides recovery, but monitor failure. Use bounded wait and granular locks.

## Lease expiry and fencing

![Lease expiry and stale owner](../assets/diagrams/redis-lock-fencing.svg)

A worker paused past its lease may resume after the next owner acquires. Even correct compare/delete does not prevent that old worker from writing. A fencing token increases at each acquisition using a strongly consistent sequence whose values cannot roll back; the protected database/resource rejects writes from tokens older than the last accepted token. A UUID is ownership identity, not a fencing token. A Redis counter on asynchronous failover may roll back; don't claim strict fencing with it alone.

Redisson offers reentrant locks and watchdog renewal for appropriate acquisition modes; fixed lease and watchdog mode differ. Renewal can fail during pauses/network partitions. Redlock coordinates multiple independent Redis nodes with majority acquisition and time constraints; safety depends on assumptions. Do not present it as universal correctness for critical writes. Async single-primary replication can lose a lock write before failover.

For critical business invariants prefer database unique constraints, conditional/versioned updates, optimistic or pessimistic locking, or a verified strongly consistent coordination system. Keep a DB transaction short and release coordination only after its outcome is known.

**Interview answer:** SET NX PX with a unique owner and atomic compare-and-delete is a useful lease for reducing duplicate work. It is not strict mutual exclusion through lease expiry or asynchronous failover. For correctness-critical writes I enforce invariants or fencing at the resource.

Reference: [Redis distributed locks](https://redis.io/docs/latest/develop/use/patterns/distributed-locks/), [Redis transactions](https://redis.io/docs/latest/develop/using-commands/transactions/).
