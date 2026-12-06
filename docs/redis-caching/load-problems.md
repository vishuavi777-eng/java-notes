# Stampede, penetration, avalanche and hot keys

| Problem | Symptom | Mitigation |
| --- | --- | --- |
| Stampede (breakdown) | One popular key expires; many concurrent source loads | Per-key single-flight, bounded wait, recheck cache after lock, refresh-ahead |
| Penetration | Repeated lookup of non-existent IDs | Validate input, short negative cache for confirmed absence, rate limit, optional Bloom filter |
| Avalanche | Many expiries/outage create a burst of misses | TTL jitter, gradual warmup, fallback bulkhead, avoid synchronized full clear |
| Hot key | One value serves a disproportionate request share | Local cache if stale allowed, split read replicas/copies carefully, reduce payload |
| Big key | Large value/collection causes memory and latency cost | Bound size, paginate or partition, scan, use UNLINK for appropriate large deletions |

![Concurrent refill versus single-flight](../assets/diagrams/redis-single-flight.svg)

## Single-flight workflow

1. Read cache. If missing, acquire a per-key lock with bounded wait.
2. Recheck cache after acquisition; another caller may already have filled it.
3. If still absent, load once and fill with TTL.
4. Release ownership safely; waiting callers recheck. If wait budget expires, use an explicit fallback/error policy.

Local locks only coordinate one JVM. Keep lock-map size bounded or use striped locks; a hash collision can serialize unrelated keys. Distributed locks introduce failure and lease semantics; choose them only when duplicated loads are actually costly. See [distributed locking](distributed-locking.md). Jitter disperses expiry times but cannot solve an already-hot key alone.

A Bloom filter can reject definitely absent items and admits possible matches (false positives). Maintain it when records are created; stale filter state can incorrectly reject real records, so avoid treating it as authority without an update/rebuild contract. Negative caching stores confirmed absence briefly; invalidate on creation. Never store a timeout as a 404.

High hit ratio does not prove healthy Redis: a single Cluster slot can be hot, and large hits can be slow. Measure per-node latency, command stats and bounded sampled keys, source traffic and fallback counts. Do not run expensive global key scans during incidents indiscriminately.

**Interview answer:** Stampede is many requests for one expired key; avalanche is many keys or a whole-cache failure; penetration is repeated non-existing data. I coordinate fills, spread TTLs, cache confirmed misses briefly and protect the database.
