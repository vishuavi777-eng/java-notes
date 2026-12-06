# Optimistic and Pessimistic Locking

## Why locks matter

An employee has version 3 and name Asha. Two operators load the same row, then both edit it. Without conflict detection the final writer can silently overwrite the first.

![Optimistic version check](../../assets/diagrams/jpa-optimistic-lock.svg)

## Optimistic version checking

```java
@Version
private Long version;
```

Hibernate generates SQL conceptually like:

```sql
update employees
set name = ?, version = ?
where id = ? and version = ?
```

T1 updates version 3 to 4; T2 still expects 3, so its update affects zero rows. The provider detects conflict (OptimisticLockException, potentially translated to Spring OptimisticLockingFailureException). It may surface at merge, flush or commit. Discard failed state and retry only if business semantics permit. For a user edit return a conflict (409, or 412 if using a failed HTTP If-Match precondition) rather than blindly replaying a stale edit. Expose a version/ETag and compare the client's expected version in the new transaction; @Version alone does not catch a stale client if the service reloads the newest row and overwrites it.

## Pessimistic locking

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select e from Employee e where e.id = :id")
Optional<Employee> findForUpdate(@Param("id") long id);
```

Call in an active write transaction and complete quickly. The provider requests DB locks (often SELECT ... FOR UPDATE). PESSIMISTIC_READ requests a shared-style lock when supported; database/provider may use stronger locks. Lock modes and timeout hints depend on database. Locks release on transaction end, not at method return if the method joined an outer transaction.

| | Optimistic | Pessimistic |
|---|---|---|
| Behavior | Detect competing writes | Prevent conflicting operations while holding lock |
| Good for | Low contention, interactive edits | Short critical updates with contention |
| Cost | Conflicts and retries | Waiting, deadlocks, pool pressure |
| Caution | Does not protect multi-row invariant by itself | Lock ordering, indexes, bounded timeout |

For counters, a conditional atomic UPDATE (e.g. stock decrement only when sufficient stock) can be simpler than loading entities. Check affected row count, handle version explicitly if mixing with versioned entities, and clear stale managed state. DB unique constraints are the right defense for duplicate email. For deadlocks, retry a bounded number of times from a fresh transaction with safe idempotent semantics; never retry inside an already failed transaction.

## Interview Answer

I use @Version to detect stale updates for normal edits, and pessimistic locks for short operations needing exclusive access. Both rely on the database; neither makes a remote request atomic or protects every multi-row invariant automatically.

[Jakarta Persistence locking](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2.html) · [Spring Data JPA locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html)
