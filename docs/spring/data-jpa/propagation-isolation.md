# Transaction Propagation and Isolation

Propagation answers whether a call uses an existing transaction. Isolation answers what concurrent transactions can observe. These are separate dimensions.

## All seven propagation choices

| Propagation | Existing transaction | No existing transaction |
|---|---|---|
| REQUIRED (default) | Join | Start |
| REQUIRES_NEW | Suspend, start independent | Start |
| NESTED | Savepoint if supported | Start |
| SUPPORTS | Join | No physical transaction |
| NOT_SUPPORTED | Suspend | No physical transaction |
| MANDATORY | Join | Throw exception |
| NEVER | Throw exception | No physical transaction |

A suspended transaction retains its resources. NESTED typically means JDBC savepoints; JpaTransactionManager does not provide general nested JPA transactions. Its optional JDBC savepoint support does not roll back the EntityManager's cached state. Do not design a JPA nested rollback assuming managed objects rewind.

## REQUIRED versus REQUIRES_NEW in practice

```java
@Service
class AssignmentService {
    private final AuditService audit;
    AssignmentService(AuditService audit) { this.audit = audit; }

    @Transactional
    public void assign() {
        // update task in current database transaction
        audit.recordAttempt(); // separate bean, crosses proxy
        throw new IllegalStateException("assignment failed");
    }
}

@Service
class AuditService {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAttempt() {
        // insert an independent attempt record; no FK to uncommitted task
    }
}
```

REQUIRES_NEW record may commit even when assignment rolls back. Use for a consciously independent operation, not a business event that must be atomic with assignment. It needs separate resources and may block on locks held by the suspended transaction; size the pool and avoid such dependencies.

REQUIRED uses one physical transaction for multiple logical scopes. If an inner intercepted REQUIRED method fails with a rollback-causing exception, catches at the outer method cannot undo rollback-only. Attempting normal completion can cause UnexpectedRollbackException. Catch outside the failed transaction or redesign independent scopes. Isolation, timeout and read-only generally inherit outer settings when joining; strict existing-transaction validation is optional.

## Isolation phenomena

Examples assume two concurrent transactions T1 and T2, and illustrate SQL-level phenomena, not identical implementation across engines.

- Dirty read: T1 reads T2's uncommitted value; T2 rolls back.
- Non-repeatable read: T1 reads row A twice, T2 commits a change between reads; values differ.
- Phantom: T1 repeats a query over a set, T2 commits an insert/delete that matches; membership differs.
- Lost update: both read 100, compute different changes, then overwrite each other using stale values.
- Write skew: both read a common invariant, each updates a different row, together violating the invariant (e.g. two doctors each go off duty).

| Isolation | Dirty read | Non-repeatable read | Phantom (standard minimum) |
|---|---|---|---|
| READ_UNCOMMITTED | Possible | Possible | Possible |
| READ_COMMITTED | Prevented | Possible | Possible |
| REPEATABLE_READ | Prevented | Prevented | Possible |
| SERIALIZABLE | Prevented | Prevented | Prevented in successfully committed serializable transactions |
| DEFAULT | Database default | Database default | Database default |

DB engines can provide stronger guarantees, e.g. snapshot reads under InnoDB REPEATABLE READ versus locking reads. Isolation is not a universal lost-update solution; choose atomic updates, version checks, locking or serializable transactions depending on the invariant. Serializable transactions may abort and need bounded retry. Check your database's exact semantics.

## Persistence context is not database isolation

If T1 loads Employee 42, repeated find may return the same Java instance even at READ_COMMITTED. A JPQL query may run SQL but reuse managed state. Use a fresh transaction/context (or deliberate refresh) to observe DB visibility. Do not use two find calls in the same context as proof of repeatable read.

## Interview Answer

Propagation controls transaction participation; isolation controls read and write interactions between concurrent transactions. REQUIRED is my default for one use case, REQUIRES_NEW only for independent work, and isolation/locking depend on the actual database invariant.

[Spring propagation](https://docs.spring.io/spring-framework/reference/7.0/data-access/transaction/declarative/tx-propagation.html) · [MySQL InnoDB isolation](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)
