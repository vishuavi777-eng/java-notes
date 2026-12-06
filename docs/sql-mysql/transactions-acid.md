# Transactions and ACID

A transaction defines a unit of database work. With InnoDB and autocommit enabled (default), standalone statements normally commit independently; START TRANSACTION groups statements until COMMIT or ROLLBACK.

| Property | Meaning |
|---|---|
| Atomicity | Commit the unit or undo pending changes |
| Consistency | Valid state maintained by constraints and correct application logic |
| Isolation | Rules for visibility and interaction between concurrent transactions |
| Durability | Committed data survives failures according to flush, storage and replication settings |

~~~sql
START TRANSACTION;
UPDATE tasks SET employee_id=2,status='ASSIGNED'
WHERE task_id=3 AND employee_id IS NULL AND status='OPEN';
-- Application checks affected row count = 1; otherwise rollback/conflict.
-- In a real schema, insert the related task history in the same transaction.
COMMIT;
~~~

The conditional UPDATE prevents two assigners silently overwriting each other. A multi-step check may need a locking read or version predicate. Constraints alone do not enforce every business invariant.

SAVEPOINT s reserves a rollback position; ROLLBACK TO SAVEPOINT s undoes later changes but leaves the transaction open. COMMIT ends the unit. A failed SQL statement does not universally roll back the entire transaction: many errors roll back only the statement; deadlocks normally roll back the victim transaction. Always handle errors explicitly.

Common DDL (CREATE/ALTER/DROP/TRUNCATE) causes implicit commit; atomic DDL is not user-transaction rollbackable. Keep DDL distinct from DML transactions. Durability depends on redo/binlog flush configuration and storage; no SQL transaction spans an ordinary remote HTTP call. For distributed events consider the outbox/idempotency pattern, not a long-held DB lock.

**Interview answer:** I group related database writes into a transaction, check invariants and handle rollback explicitly. Atomicity is not the same as isolation, and durability depends on the configured persistence guarantees.

[MySQL transaction control](https://dev.mysql.com/doc/refman/8.4/en/commit.html) · [Implicit commit](https://dev.mysql.com/doc/refman/8.4/en/implicit-commit.html) · [Spring transactions](../spring/data-jpa/transactional.md)
