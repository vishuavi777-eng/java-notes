# SQL / MySQL Quick Revision

- [Query basics](../sql-mysql/sql-basics.md): FROM/JOIN → WHERE → GROUP BY → HAVING → SELECT/window → ORDER BY → LIMIT (logical, not physical). NULL is unknown; use IS NULL, COALESCE. CASE uses first matching branch. Half-open date ranges.
- [Keys and normalization](../sql-mysql/primary-key-foreign-key.md): PK non-null unique; FK enforces reference; UNIQUE can allow multiple NULLs; bridge composite key prevents duplicate relationships. 1NF atomic, 2NF no partial dependency, 3NF no inappropriate transitive dependency.
- [Joins](../sql-mysql/joins.md): LEFT keeps left rows; optional-side filter in ON preserves them. COUNT(right PK) counts matches; COUNT(*) counts NULL-extended rows. Fan-out multiplies totals; preaggregate to intended grain.
- [Aggregates](../sql-mysql/group-by-having.md): WHERE filters rows, HAVING groups. MAX(salary) is a value, not the employee. ONLY_FULL_GROUP_BY rejects ambiguous nonaggregates.
- [Subqueries](../sql-mysql/subqueries-set-operations.md): correlated uses outer value; anti-join NOT EXISTS avoids NULL trap. UNION removes duplicates, UNION ALL preserves.
- [Windows](../sql-mysql/window-functions.md): ROW_NUMBER 1,2,3,4; RANK 1,2,2,4; DENSE_RANK 1,2,2,3. Choose based on ties. Filter outer block. Specify ROWS frame for cumulative totals.
- [CTEs](../sql-mysql/common-table-expressions.md): statement-scoped named query, optimizer may merge/materialize; recursion anchor + recursive member + termination.
- [Pagination](../sql-mysql/pagination-queries.md): stable unique tie-breaker. Keyset uses last composite sort values; neither guarantees multi-request snapshots.
- [InnoDB](../sql-mysql/innodb-architecture.md): buffer pool caches pages; undo supports MVCC/rollback, redo crash recovery, binlog replication/PITR.
- [Indexes](../sql-mysql/indexes.md): clustered PK stores row, secondary includes PK, covering depends on projection. Composite equality prefix then range; later columns may still filter/cover. Extra indexes cost writes.
- [EXPLAIN](../sql-mysql/query-optimization.md): type/key/rows/filtered/Extra. ANALYZE executes and reports actual rows, time, loops. Filesort isn't always disk. Measure before/after on realistic data.
- [Transactions](../sql-mysql/transactions-acid.md): ACID, autocommit, savepoints; DDL implicit commits. Not every error rolls back entire transaction.
- [Isolation](../sql-mysql/isolation-levels.md): RC new snapshot per consistent read, RR first snapshot reused (MySQL default), locking reads differ. Next-key locks often protect scanned ranges at RR.
- [Deadlocks](../sql-mysql/locking-deadlocks.md): cyclic wait → victim; retry whole transaction safely. Timeout distinct. Consistent lock order, short transaction, indexed predicates.
- [Employee Task design](../sql-mysql/employee-task-database-design.md): conditional assignment and history in one transaction; service-owned databases need coordination, not cross-service FK assumptions.

Practice: [30 worked problems](../sql-mysql/advanced-sql-practice.md) · [MySQL lab](../sql-mysql/mysql-lab.md) · [Compact interview questions](../technical-interview-prep/mysql/compact.md).
