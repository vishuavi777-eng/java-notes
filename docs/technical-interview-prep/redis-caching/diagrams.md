# Redis and Caching — Visual Revision

[Canonical lessons](../../redis-caching/index.md) · [Quick revision](../../quick-revision/redis-caching.md) · [Database-backed cache lab](../../redis-caching/employee-cache-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Follow a cache-aside request

![The app checks Redis first. A hit returns the cached value. A miss reads the backing store, fills Redis with a TTL, and returns the value. An update writes to the backing store first and then evicts the key.](../../assets/diagrams/redis-cache-aside.svg)

In the tutorial, the first request reads Engineering from the backing store and gives the Redis entry a 30-second TTL. A hit uses the existing expiry. After the update to Platform, the next request misses Redis and loads Platform. [Run the request and update](tutorial.md#3-observe-a-miss-a-hit-and-expiry)

**Recall check.** When does the app skip the backing store? What happens if Redis evicts the key early? How could a concurrent reader put the old value back after the update? [Review the invalidation race](deep.md#6-invalidate-after-the-database-changes)
