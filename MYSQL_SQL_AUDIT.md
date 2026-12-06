# Milestone 9 — MySQL and Advanced SQL

## Baseline and scope

Compared twelve canonical SQL/MySQL pages, four technical-interview-prep pages, quick revision and tracker with the two original learning conversations **SQL Interview Preparation** and **SQL Query Practice Plan**. The first includes CASE, aggregation, joins, self joins, salary and repeated filtering mistakes; the second progresses through patterns, windows, CTEs, transactions, indexes, EXPLAIN and realistic sales/inventory reports. Existing deeper notes and the smaller inline Employee tutorial already cover several concepts. Canonical pages were introductory and needed coherent query examples and deeper engine behavior. Target MySQL 8.4 LTS/InnoDB; distinguish generic SQL, MySQL-specific behavior and ORM concerns. No raw transcripts are published.

| Concept | Baseline finding | Canonical destination |
|---|---|---|
| SQL command groups, logical order, aliases, NULL, CASE, date/string predicates | Partial; scattered | [Basics](docs/sql-mysql/sql-basics.md) |
| Keys, nullable UNIQUE, foreign keys, composite bridge | Partial | [Keys](docs/sql-mysql/primary-key-foreign-key.md) |
| Inner/outer/cross/self joins, full outer emulation, filter placement | Partial | [Joins](docs/sql-mysql/joins.md) |
| Aggregate NULL semantics and WHERE/HAVING, ONLY_FULL_GROUP_BY | Partial | [Aggregation](docs/sql-mysql/group-by-having.md) |
| Scalar/correlated subquery, EXISTS, NOT IN null trap, sets, cleanup | Missing standalone | [Subqueries](docs/sql-mysql/subqueries-set-operations.md) |
| Salary/ranking ties, partition/frame, LAG/LEAD | Missing standalone | [Windows](docs/sql-mysql/window-functions.md) |
| Derived result grain, CTE, recursion termination | Missing standalone | [CTEs](docs/sql-mysql/common-table-expressions.md) |
| Normal forms, dependencies and denormalization | Partial | [Normalization](docs/sql-mysql/normalization.md) |
| Offset/keyset, deterministic order and snapshot limits | Partial | [Pagination](docs/sql-mysql/pagination-queries.md) |
| InnoDB read/write, buffer pool, undo/redo/binlog/purge | Missing standalone | [Architecture](docs/sql-mysql/innodb-architecture.md) |
| Clustered/secondary/covering, B-tree, composite range caveats | Partial | [Indexes](docs/sql-mysql/indexes.md) |
| EXPLAIN access types/estimates/actual loops, tuning workflow | Partial | [Query optimization](docs/sql-mysql/query-optimization.md) |
| ACID, autocommit, savepoints, DDL implicit commit, write race | Partial | [Transactions](docs/sql-mysql/transactions-acid.md) |
| Isolation anomalies, InnoDB RC/RR snapshots and locking differences | Partial | [Isolation](docs/sql-mysql/isolation-levels.md) |
| Record/gap/next-key locks, deadlock versus timeout, retry | Missing standalone | [Locks](docs/sql-mysql/locking-deadlocks.md) |
| Employee Task design, assignment history, optimistic concurrency | Partial | [Database design](docs/sql-mysql/employee-task-database-design.md) |
| Worked interview and business queries with results | Scattered; smaller inline tutorial | [Practice](docs/sql-mysql/advanced-sql-practice.md) |
| Shared fixtures, reproducible SQL, server experiments | Missing checked-in lab | [Lab](docs/sql-mysql/mysql-lab.md) |
| ORM N+1 | Already covered in Milestone 6 | [JPA N+1](docs/spring/data-jpa/n-plus-one-problem.md) |

## Delivered

Twelve existing lessons rewritten, seven new lessons, four SVG diagrams. Existing deep, compact, tutorial and visual revision URLs kept and cross-linked; older inline tutorial intentionally uses its independent dataset. Updated MkDocs navigation, quick revision and tracker. Added a disposable Employee/Sales/Task lab with eight tables, 30 complete ordered query solutions and fixed expected outputs, including duplicate salaries, empty department and unassigned employee, sales revenue, split payments and inventory thresholds. Booked revenue includes open orders and excludes cancelled orders; it is explicitly not collected cash. MySQL-only plan script and manual two-session visibility/lock/deadlock exercises included.

## Validation

- All 30 common SQL query result assertions passed using the standard-library SQLite engine, plus uniqueness, foreign key and transaction rollback checks. SQLite is not a substitute for actual MySQL semantics, decimal precision, collation, plan or lock behavior.
- MySQL server/client, Docker, and MkDocs unavailable in this execution environment; no MySQL runtime/EXPLAIN output, concurrency run or strict MkDocs build claimed. Static navigation, source relative links, SVG XML and JSON checked.
- Existing URL paths retained; some old heading fragments may differ. No merge or deployment.
- Future deeper work: real MySQL run with realistic data distributions, concurrency/lock observations, production migration and operational backup/replication practice; practical ORM N+1 and multi-service consistency remain separate layers.

## Official reference sources

- [GROUP BY handling](https://dev.mysql.com/doc/refman/8.4/en/group-by-handling.html), [set operations](https://dev.mysql.com/doc/refman/8.4/en/set-operations.html), [window functions](https://dev.mysql.com/doc/refman/8.4/en/window-functions-usage.html), [WITH](https://dev.mysql.com/doc/refman/8.4/en/with.html).
- [Foreign keys](https://dev.mysql.com/doc/refman/8.4/en/create-table-foreign-keys.html), [clustered and secondary indexes](https://dev.mysql.com/doc/refman/8.4/en/innodb-index-types.html), [EXPLAIN](https://dev.mysql.com/doc/refman/8.4/en/explain.html).
- [InnoDB MVCC](https://dev.mysql.com/doc/refman/8.4/en/innodb-multi-versioning.html), [isolation](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html), [locks](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking.html), [deadlock handling](https://dev.mysql.com/doc/refman/8.4/en/innodb-deadlocks-handling.html), [implicit commits](https://dev.mysql.com/doc/refman/8.4/en/implicit-commit.html).
