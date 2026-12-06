# Persistence Context, Entity Lifecycle, Dirty Checking and Flush

## Why a persistence context exists

If two queries load employee ID 42 inside one context, editing two independent objects would cause conflicting writes. The context is an identity map and unit of work: one managed instance per entity identity, change tracking, pending database operations. An EntityManager manages it, and Hibernate's Session implements this contract. Neither is thread-safe; EntityManagerFactory is shared. In a usual Spring service transaction, the injected proxy resolves a transaction-bound context; Open EntityManager in View can extend context lifetime outside it.

![Entity state transitions](../../assets/diagrams/jpa-entity-states.svg)

| State | Meaning | Transition |
|---|---|---|
| New/transient | Java object, not tracked | new Employee(...) |
| Managed | Tracked, identity known to context | persist, find, result of merge |
| Detached | Was managed; context no longer tracks it | detach, clear, close |
| Removed | Scheduled for removal | remove on managed entity; flush sends delete |

Removing then rolling back does not mean your original Java objects magically reset. Discard the failed unit of work and load fresh state.

## Persist versus merge and repository save

```java
Employee newEmployee = new Employee("Asha", "asha@example.com");
em.persist(newEmployee);              // same object becomes managed
Employee detached = newEmployee;
em.flush();                           // synchronize before detach
em.detach(detached);
detached.rename("Asha Patil");
Employee managed = em.merge(detached); // copy state to managed object
// detached stays detached; use managed
```

Assume an active write transaction and valid entity. A merge on a new object can create a managed copy; a merge is not simply an UPDATE. It may need a SELECT. Spring Data save calls persist if its entity information thinks the instance is new, otherwise merge. Default detection checks non-primitive version first, then ID if there is no suitable version; null indicates new. Assigned IDs may need Persistable.isNew with lifecycle callbacks. Avoid overwriting unrelated fields by merging partially filled request objects.

## Dirty checking step by step

```java
@Transactional
public void rename(long id, String name) {
    Employee employee = repository.findById(id).orElseThrow();
    employee.rename(name);
    // No extra save required for a managed entity in this write transaction.
}
```

1. Hibernate loads a row and registers the managed instance and, typically, a loaded-state snapshot.
2. You change the object; ordinary setters need not issue SQL immediately.
3. At flush, Hibernate detects changes (snapshot comparison, or enhanced tracking where configured), schedules actions and executes DML.
4. On commit, database makes changes durable under its transaction guarantees. Rollback discards uncommitted database effects.

With no enclosing service transaction, repository findById can finish its own transaction and the object may be detached; a later setter is not a reliable database update. Context lifetime may differ if OSIV is enabled. A read-only transaction is not the right place to rely on dirty checking.

## Flush vs commit

![Flush and rollback](../../assets/diagrams/jpa-flush-and-commit.svg)

| Operation | Effect |
|---|---|
| flush | Synchronizes current context with DB via SQL; may fail on constraints |
| commit | Completes physical transaction; normally flush occurs first |
| clear | Detaches all managed instances; does not flush first automatically |
| detach | Stops tracking a particular instance |
| refresh | Reloads managed state from DB, discarding local changes |

Flush does not close or clear context. IDENTITY inserts can happen early for IDs. With AUTO, provider ensures query results reflect relevant pending changes, often by flushing before overlapping JPQL. COMMIT defers synchronization where possible (query visibility of pending changes unspecified by JPA). Hibernate additionally supports ALWAYS and MANUAL; they are provider-specific. saveAndFlush can surface constraints earlier, but deferred constraints may only fail at commit. Never treat the SQL log as proof of commit.

## Cache layers

| Aspect | First level | Second level | Query cache |
|---|---|---|---|
| Scope | One persistence context | Across contexts in one configured factory/cache region | Optional cached query results |
| Default | Mandatory identity map | Opt-in/configuration dependent | Opt-in |
| Stores | Managed instances/state | Entity/collection state, not shared live objects | Results or IDs/state depending on Hibernate version/configuration |
| Caveat | Repeated find may avoid SELECT; JPQL still queries | Invalidation, staleness, concurrency policies | Invalidation and low hit rate for changing data |

Evict/clear first-level context before measuring repeated queries; a shared cache may also mask SQL. A cache is not a substitute for DB constraints or isolation; external database writes can stale caches. Use read-only cache for immutable reference data only, and evaluate consistency requirements for mutable data.

## Interview Answer

The persistence context tracks managed entity identity and state. Hibernate detects changed managed objects and sends SQL during flush; the database commits or rolls back separately. I do not call save again just to update a managed object. For bulk writes I flush and clear carefully to control memory and stale objects.

[Entity persistence](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) · [Hibernate ORM guide: persistence, flushing, caching](https://docs.hibernate.org/orm/7.4/userguide/html_single/)
