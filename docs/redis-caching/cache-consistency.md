# Invalidation, transactions and stale reads

The source of truth remains the database. A Redis transaction does not join a MySQL transaction. A successful database commit followed by a successful cache delete can still leave stale data when reads race writes.

![Stale refill race](../assets/diagrams/redis-stale-refill.svg)

1. Reader misses cache, reads employee version 1 / Engineering.
2. Writer updates database to version 2 / Platform, commits, evicts Redis.
3. Reader resumes and writes its already-read version 1 into Redis.
4. Later reads receive Engineering until another invalidation/expiry.

Evicting before commit is worse: a reader may refill from the old committed row while the change is in progress. Prefer eviction after successful commit.

## Spring transaction timing

CacheEvict's default is after successful method return, not an unconditional after-database-commit guarantee. Advice order, enclosing transactions and rollbacks matter.

- Place transactional writer on another injected bean and call it from the outer cached service when no encompassing transaction exists.
- A transaction-aware CacheManager defers ordinary put/evict/clear within an active Spring transaction until after commit. Immediate operations such as putIfAbsent and evictIfPresent cannot in general be deferred; verify the exact API and behavior.
- An AFTER_COMMIT transactional event listener can trigger invalidation; in-memory events are not durable if the service crashes. Use a transactional outbox when delivery must recover after crashes.

For an employee move, invalidate the per-employee key and any affected department summaries/lists (old and new departments), not merely the entry you updated. Bulk clearing should be deliberate. CachePut can refresh a simple value but racing writers and lists still need a consistency strategy.

## Stronger mitigation

Use a monotonically increasing row version. A cache population must reject old versions in an atomic comparison against an authoritative or reliably maintained version marker; simply checking once in Java introduces another race. A marker in Redis can itself expire or be lost on failover, so do not claim strict consistency without guarantees. Durable outbox events carry version and ID, consumers are idempotent, and TTL provides a bounded per-fill backup. For security/financial/current-state invariants, read the authoritative store or enforce conditions there.

**Interview answer:** I commit the database first and invalidate afterward. Spring's transaction-aware cache or after-commit event helps with rollback timing, but not the read-fill race or cross-system atomicity. I use versioning/outbox for eventual consistency and bypass the cache for strict invariants.

References: [TransactionAwareCacheDecorator](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/cache/transaction/TransactionAwareCacheDecorator.html), [Distributed consistency](../microservices/distributed-consistency.md).
