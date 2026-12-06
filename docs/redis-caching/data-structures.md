# Redis data structures and command practice

Use keys according to the operation you need rather than treating Redis as only a JSON object cache. Run CLI examples on an isolated local instance (see [lab](employee-cache-lab.md)). All examples below use a lab namespace.

| Type | Use case | Complexity for typical operation |
| --- | --- | --- |
| String | Small DTO, counter, lease | GET/SET/INCR O(1) for key access; payload cost varies |
| Hash | Individual employee fields | HGET/HSET one field O(1); HGETALL O(N) |
| List | Ordered queue/deque | LPUSH/RPOP O(1) per element; random access/range costs grow |
| Set | Unique employee tags or IDs | SADD/SISMEMBER O(1) per member; intersection depends on sets |
| Sorted set | Score-ranked leaderboard, deadline ordering | ZADD O(log N) per member; ZRANGE O(log N + M) |
| Stream | Retained events with consumer groups | XADD, XREADGROUP, XACK; cost depends on records and options |

## String

```redis
SET lab:dept:1 Engineering EX 30
GET lab:dept:1
INCR lab:counter
INCRBY lab:counter 4
GET lab:counter
```

A string holds bytes; integer operations need an integer-compatible value. INCR is atomic on Redis, unlike application GET → increment → SET.

Spring: `redis.opsForValue().increment("lab:counter")`. Store objects as an explicit serialized value when the whole object is read together.

## Hash

```redis
HSET lab:employee:1 name Asha department Engineering
HGET lab:employee:1 department
HSET lab:employee:1 department Platform
HMGET lab:employee:1 name department
HGETALL lab:employee:1
HDEL lab:employee:1 name
```

Spring: `redis.opsForHash().put(key, "department", "Platform")`. HGETALL returns all fields; use HSCAN for incremental traversal of a large hash. TTL normally applies to the entire key; Redis 7.4+ also permits **individual hash-field expiry**:
```redis
HEXPIRE lab:employee:1 60 FIELDS 1 department
HTTL lab:employee:1 FIELDS 1 department
```

Overwriting a field using HSET clears its field-specific expiry; the key TTL itself is normally preserved. Older Redis versions do not support HEXPIRE.

## List

```redis
LPUSH lab:queue task-1
LPUSH lab:queue task-2
LRANGE lab:queue 0 -1
RPOP lab:queue
BRPOP lab:queue 2
```

LPUSH + RPOP is FIFO; LPUSH + LPOP is LIFO. BRPOP waits for work with a bounded timeout (0 waits indefinitely). A popped message can be lost if the consumer crashes before handling it. Use LMOVE/BLMOVE with a processing list and acknowledgement/recovery logic, or Streams/a message broker for reliable consumption. Spring: `redis.opsForList().leftPush(key, value)`.

## Set

```redis
SADD lab:team:a 1 2 2
SADD lab:team:b 2 3
SISMEMBER lab:team:a 1
SCARD lab:team:a
SINTER lab:team:a lab:team:b
```

Members are unique and unordered; adding 2 twice leaves two unique members. SINTER returns the common member 2. Use SSCAN rather than SMEMBERS for unbounded sets. Spring: `redis.opsForSet().add(key, "1")`.

## Sorted set

```redis
ZADD lab:score 80 employee-1 95 employee-2
ZINCRBY lab:score 20 employee-1
ZRANGE lab:score 0 -1 REV WITHSCORES
ZREVRANK lab:score employee-1
```

Each member is unique and has a score; ZADD can update its score. Rank is zero-based; ties have lexicographical member order in ascending order (reverse in descending order). The first member now has 100 points and rank 0. Spring: `redis.opsForZSet().incrementScore(key, "employee-1", 20)`.

Lists, sets, sorted sets do not have per-element TTL. Model expiry with a sorted-set score and explicit bounded cleanup when appropriate. A key has one type; applying a hash operation to a string yields WRONGTYPE. See [Streams and Pub/Sub](microservices.md) for event use.

**Interview answer:** Choose String for whole small objects, Hash for fields, List for sequences, Set for unique membership and Sorted Set for ranking. Use the corresponding atomic command instead of a client-side read-modify-write.

Reference: [Redis data types and commands](https://redis.io/docs/latest/develop/data-types/).
