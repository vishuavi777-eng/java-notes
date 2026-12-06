# InnoDB Locks and Deadlocks

InnoDB locks index records and ranges, not arbitrary Java objects. Lock scope depends on access path, isolation level and statement. Ordinary consistent SELECT usually uses MVCC; locking reads and DML acquire locks.

| Lock | Protects |
|---|---|
| Shared (S) | Read lock; compatible with S, conflicts with X |
| Exclusive (X) | Modify record; conflicts with other record locks |
| Record | Index record |
| Gap | Interval between records; prevents insertion (gap locks can coexist) |
| Next-key | Record plus preceding gap |
| IS/IX | Table-level intention for row-level shared/exclusive locks |
| Metadata | Server-level schema/object protection; DDL may wait |

A full scan on a locking statement can lock many records; appropriate indexes reduce scanned range. At RR a unique lookup using all unique key columns for an existing row usually locks only that record; a range scan generally uses next-key locks. At RC gap locking is largely absent except constraint checks. Locks are released with transaction end, with some earlier release behavior depending on level/operation.

~~~sql
START TRANSACTION;
SELECT employee_id,salary FROM employees WHERE employee_id=1 FOR UPDATE;
UPDATE employees SET salary=salary+1000 WHERE employee_id=1;
COMMIT;
~~~

Use FOR SHARE for shared locking where needed. NOWAIT fails immediately if a requested row lock cannot be acquired; SKIP LOCKED skips locked rows and is useful for queue consumers, not a general consistent query. Keep transactions short; do not hold locks over network calls.

## Deadlock versus timeout

Two sessions lock employees 1 and 2 in opposite order and each waits for the other's lock. This is a cycle, not merely slow work. InnoDB normally detects the cycle and aborts one transaction (error 1213); the application retries the entire transaction with bounded jitter and idempotent side effects. Lock wait timeout (1205) is not the same; by default only the statement is rolled back, so explicitly roll back before retrying. Detection may be disabled; do not assume victim identity.

Use consistent lock order where applicable, small transactions, appropriate indexes and retry policies. Inspect SHOW ENGINE INNODB STATUS and performance_schema.data_locks / data_lock_waits. See [lab](mysql-lab.md) for reproducible session ordering.

**Interview answer:** A deadlock is a cycle of waits. InnoDB chooses a victim; I rollback/retry the transaction safely and reduce contention through indexes, consistent lock ordering and short transactions.

[InnoDB locks](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking.html) · [Deadlock handling](https://dev.mysql.com/doc/refman/8.4/en/innodb-deadlocks-handling.html)
