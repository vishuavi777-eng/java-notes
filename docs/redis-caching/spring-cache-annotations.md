# Spring Cache abstraction and annotations

Spring Cache abstracts a cache provider; `@EnableCaching` enables interception, CacheManager resolves named caches, and a key generator or SpEL expression selects the entry. RedisCacheManager stores entries in Redis. The default proxy mode intercepts calls through a Spring bean proxy, not calls from one method to another in the same object.

| Annotation | Method execution | Cache behavior |
| --- | --- | --- |
| @Cacheable | Skip on hit; execute on miss | Store allowed successful result |
| @CachePut | Always execute | Store returned result |
| @CacheEvict | Always execute | Remove matching entry, normally after successful return |
| @Caching | Always/conditional per combined annotations | Group multiple cache operations |
| @CacheConfig | N/A | Class-level common configuration |

```java
@Service
class DepartmentReads {
    @Cacheable(cacheNames="employee-departments", key="#p0",
               condition="#p0 > 0", unless="#result == null")
    public String read(long id) { return repository.findDepartment(id); }
}
```

`#p0` references first argument even without parameter-name discovery. Default key generation: no arguments uses SimpleKey.EMPTY, one non-null non-array argument uses the argument, otherwise a SimpleKey containing the arguments. Use explicit keys for multi-tenant results and reads/writes with different signatures. `condition` is evaluated before caching; `unless` evaluates the result afterward and can veto storage. An exception is not normally cached as a result.

```java
@CachePut(cacheNames="employee-departments", key="#p0")
public String refresh(long id, String department) {
    return writer.update(id, department);
}

@Caching(evict = {
    @CacheEvict(cacheNames="employee-departments", key="#p0"),
    @CacheEvict(cacheNames="department-summary", allEntries=true)
})
public void changeDepartment(long id, String dept) {
    writer.update(id, dept);
}
```

Here writer is a separate transactional bean; its update commits before the outer caching method returns (when there is no enclosing transaction). See [transaction timing](cache-consistency.md). Evicting a whole cache is expensive; prefer targeted or versioned list keys where possible. `beforeInvocation=true` evicts even if the method later throws and can reintroduce stale data during a write.

`@Cacheable(sync=true)` asks the provider to coordinate loads; it is a hint with provider-specific semantics, not a guaranteed per-key distributed lock. It supports a single cache, does not support unless and must not be combined with other cache operations on the method. Avoid placing @CachePut and @Cacheable on the same method because their execution goals conflict.

**Interview answer:** Cacheable skips the method on a hit; CachePut always executes and refreshes; CacheEvict removes a key. I call through a Spring proxy, match keys, choose the right transaction timing and verify concurrency behavior.

Reference: [Spring cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html).
