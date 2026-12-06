# Redis architecture and request lifecycle

A database is the authoritative durable store in most service designs. A cache stores a reusable result to avoid repeated expensive work. Redis can also model counters, sessions, queues and temporary coordination state; the required durability of these workloads differs.

| Store | Access path | Advantages | Trade-offs |
| --- | --- | --- | --- |
| In-process cache (e.g. Caffeine) | Java heap, no network | Very low latency | Per-instance state, heap pressure, invalidation across replicas |
| Redis | Network to shared memory store | Shared reuse, data structures, expiry | Network latency, independent availability, memory cost |
| MySQL | Database query and storage engine | Constraints, transactions, joins, authoritative durable state | Query work, I/O, contention |

Redis commands normally execute sequentially on an instance's main execution thread. Network I/O, background persistence and freeing memory can use other threads/processes. In-memory access, compact representations and efficient commands make many operations fast; one expensive command, large payload or slow network can still dominate latency.

![Redis request lifecycle](../assets/diagrams/redis-request-lifecycle.svg)

1. A Spring service calls StringRedisTemplate or RedisTemplate.
2. Serializers turn the key and value into bytes. The template uses RedisConnectionFactory and a client such as Lettuce (the usual Boot default) or Jedis.
3. The client encodes a command in Redis Serialization Protocol (RESP) and sends it over a reused connection.
4. Redis finds the key, checks expiry and executes the command on the appropriate structure; sends a RESP reply.
5. The client decodes the reply and Spring deserializes it. A missing GET result is null, not the same as connection failure.

Pipelining sends multiple commands before waiting for replies, reducing round trips; it does not make them a transaction. Use bounded batches. Avoid `KEYS *` in production: use `SCAN` with cursor/batches (not a consistent snapshot, duplicates possible). Check latency and command complexity before retrieving an entire large collection.

**Interview answer:** Redis is fast primarily because working data lives in memory and common commands are efficient. Command execution is largely sequential per instance, but I/O and background tasks can be concurrent. I still account for network, serialization, memory and expensive operations.

References: [Redis protocol](https://redis.io/docs/latest/develop/reference/protocol-spec/), [Redis latency](https://redis.io/docs/latest/operate/oss_and_stack/management/optimization/latency/).
