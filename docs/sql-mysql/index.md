# SQL and MySQL Roadmap

SQL expresses what result is required; the database optimizer chooses how to obtain it. This module targets MySQL 8.4 LTS with InnoDB, while separating relational SQL from engine-specific behavior. For Spring integration, see [JPA](../spring/data-jpa/index.md).

## Study order

| Stage | Lessons |
|---|---|
| Query fundamentals | [SQL basics](sql-basics.md), [keys](primary-key-foreign-key.md), [joins](joins.md), [aggregation](group-by-having.md) |
| Advanced queries | [Subqueries and sets](subqueries-set-operations.md), [window functions](window-functions.md), [CTEs](common-table-expressions.md), [pagination](pagination-queries.md) |
| Database design | [Normalization](normalization.md), [Employee Task design](employee-task-database-design.md) |
| Engine and concurrency | [InnoDB architecture](innodb-architecture.md), [transactions](transactions-acid.md), [isolation](isolation-levels.md), [locks and deadlocks](locking-deadlocks.md) |
| Performance | [Indexes](indexes.md), [query optimization](query-optimization.md) |
| Practice | [30 solved SQL exercises](advanced-sql-practice.md), [MySQL lab](mysql-lab.md) |

## Interview workflow

1. Identify the grain: one employee, department, order, or line item.
2. Choose how to handle missing matches, NULL, ties, duplicates, and dates.
3. Write the simplest correct query; trace two or three rows including edge cases.
4. For production, inspect plans and measure with realistic cardinality.

[Compact notes](../technical-interview-prep/mysql/compact.md) · [Deep interview notes](../technical-interview-prep/mysql/deep.md) · [Visual revision](../technical-interview-prep/mysql/diagrams.md) · [Previous tutorial](../technical-interview-prep/mysql/tutorial.md) · [Quick revision](../quick-revision/sql-mysql.md)
