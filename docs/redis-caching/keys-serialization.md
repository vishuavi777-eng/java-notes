# Keys, serialization and Spring Data Redis

A Redis key is a binary-safe identifier; a colon is just a naming convention, not a folder. Names are case-sensitive. Use stable, scoped keys matching the query and the invalidation plan.

| Query | Example key |
| --- | --- |
| Employee department | `employee:v1:department:tenant-7:42` |
| Task list | `task:v2:list:tenant-7:status-open:page-0:size-20:sort-created-desc` |
| Lock | `employee:lock:department:tenant-7:42` |

Include all relevant inputs, environment/service namespace, tenant/permission scope where answers vary, and a schema version. Never use raw tokens, emails or secrets in keys. Authorization must still be checked before a cache hit is returned. Canonicalize query filters and ordering and keep key construction consistent.

## Spring client configuration

Use Boot's `spring-boot-starter-data-redis`. Example local configuration:

```properties
spring.data.redis.host=127.0.0.1
spring.data.redis.port=6380
spring.data.redis.connect-timeout=1s
spring.data.redis.timeout=1s
```

The connection factory creates/manages connections. RedisTemplate translates high-level operations (value, hash, list, set, sorted set). StringRedisTemplate is specialized for string keys/values, useful for plain strings, counters and explicit JSON. It is not the server.

```java
@Component
class DepartmentCache {
    private final StringRedisTemplate redis;
    DepartmentCache(StringRedisTemplate redis) { this.redis = redis; }

    void put(long id, String dept) {
        redis.opsForValue().set("employee:v1:department:" + id,
                                dept, Duration.ofSeconds(30));
    }

    String get(long id) {
        return redis.opsForValue().get("employee:v1:department:" + id);
    }
}
```

For typed values in Spring Data Redis 4.x, configure an explicit serializer; e.g. `JacksonJsonRedisSerializer<EmployeeView>` for a known DTO type. Choose the same representation for producers/consumers. Avoid Java native deserialization of untrusted data. Legacy tutorials may use Jackson 2 serializer names, which are version-specific; avoid copying their configuration into Boot 4 unverified. Store JSON as text using an explicitly configured JSON codec when cross-language compatibility is important. A generic JSON mapper without type information may decode into a map instead of a DTO.

Cache abstraction and RedisTemplate have independent serializers and key prefixes. Configuring a custom RedisTemplate does not automatically change RedisCacheManager.

Use TLS, ACLs, environment-injected secrets and network restrictions outside local development. Do not share cache and security/coordination keys indiscriminately under the same memory policy.

**Interview answer:** I define stable names and a versioned value format. RedisTemplate uses serializers and a connection factory; StringRedisTemplate is good for strings or explicitly encoded JSON. CacheManager has its own serialization configuration.

Reference: [Spring Data Redis templates and serializers](https://docs.spring.io/spring-data/redis/reference/redis/template.html).
