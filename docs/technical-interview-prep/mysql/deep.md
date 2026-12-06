# MySQL Interview Preparation — Deep Notes

**Canonical module:** [SQL / MySQL roadmap](../../sql-mysql/index.md) · [30 worked exercises and expected results](../../sql-mysql/advanced-sql-practice.md) · [Checked-in MySQL lab](../../sql-mysql/mysql-lab.md). The earlier tutorial remains a smaller independent Employee dataset; do not mix datasets.

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Query diagram](diagrams.md)

The [Employee and Department lab](tutorial.md) brings together the query patterns from both extracted SQL chats. Use it to work through empty departments, tied salaries, reporting lines, isolation, and query plans.

## 1. Start with the tables and the result you need

A **primary key** identifies one row and is unique and non-null. A **foreign key** keeps a reference to another table valid. In the lab, Department has many employees, so the foreign key is stored in Employee. A nullable manager ID allows an employee with no manager. A **unique constraint** protects values such as email, including when two requests try to insert the same value at the same time.

Normalization helps keep a fact in one place. An employee stores a department ID. The department name lives in the Department table. In interview terms, **1NF** keeps one value per field, **2NF** removes a dependency on only part of a composite candidate key, and **3NF** helps keep one non-key fact from depending indirectly on the key through another non-key fact. Denormalize a specific read path when the workload justifies the extra work needed to keep copies in sync. [Project normalization notes](../../sql-mysql/normalization.md) · [MySQL foreign key constraints](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/create-table-foreign-keys.html)

Before writing a query, say what **one row in the result** represents. It might be one employee, one department, or one salary value. That decision tells you which table to start from, whether a join can multiply rows, and whether you need to group.

## 2. Filter, group, and sort in the right place

Think about the query in this order: form rows with FROM and JOIN, filter rows with WHERE, group them with GROUP BY, filter groups with HAVING, choose the values with SELECT, then apply ORDER BY and LIMIT. This is a way to reason about the result. MySQL's optimizer can choose a different physical execution order. A column alias defined in SELECT is available in MySQL's ORDER BY and can be used in HAVING. Use the actual input expression in WHERE. [MySQL SELECT](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/select.html)

- **WHERE** filters individual employees before grouping. **HAVING** can keep a department only if its employee count meets a condition.
- `COUNT(*)` counts rows. `COUNT(column)` counts rows where that column has a value. `COUNT(DISTINCT column)` counts distinct non-null values. `SUM`, `AVG`, and `MAX` generally ignore nulls. A missing sum can be shown as zero with `COALESCE` if zero means the right thing for the report.
- **CASE** returns a value based on a condition. Wrap it in an aggregate to count or total only matching rows. In the lab, `SUM(CASE WHEN e.active = TRUE THEN 1 ELSE 0 END)` counts active employees while keeping the original join intact.
- **GROUP BY** gives a result per group. Use **ORDER BY** to guarantee the result order. With `ONLY_FULL_GROUP_BY`, MySQL normally rejects an ungrouped, nonaggregated column unless it can tell the grouped columns determine that value or the column is restricted to one value. `MAX(salary)` gives the largest salary. To get the employee who earned it, find the matching row.

[MySQL aggregate functions](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/aggregate-functions.html) · [GROUP BY and functional dependence](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/group-by-handling.html)

## 3. Joins, missing rows, and subqueries

An **INNER JOIN** gives matching rows. A **LEFT JOIN** keeps each left-side row and adds nulls on the right when there is no match. A **RIGHT JOIN** preserves the right side. A **CROSS JOIN** gives all combinations when used without a join condition. A **self-join** uses aliases for the same table, such as one for the employee and one for their manager. MySQL can express a full outer join with a left join plus unmatched rows from the other side using `UNION ALL`. Use a non-nullable join key to check which rows failed to match. [MySQL join syntax](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/join.html)

A one-to-many join can give several rows for one department. If you only need to know whether any employee exists, use `EXISTS`. If you need one row per department with a count, group by the department and count matching employee IDs. Adding `DISTINCT` can hide repeated output values without fixing the join condition.

With a LEFT JOIN, decide what the filter means. Put the active condition in **ON** when you want every department and only active matching employees. Put it in **WHERE** when rows without active employees should disappear. The lab makes the difference visible with Support, a department that has no employees.

A **subquery** is a query within another query. A **correlated subquery** uses a value from the outer row. In the lab, it finds the maximum salary for the outer employee's department. The optimizer may transform that query, so use the plan to understand the actual work. Use **NOT EXISTS** to find departments without any employees. Be careful with `NOT IN` when the inner result can contain null. SQL can evaluate the comparison to unknown, and WHERE keeps only true rows. `UNION ALL` combines query results and keeps repeats. `UNION` removes duplicate result rows. [MySQL EXISTS and NOT EXISTS](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/exists-and-not-exists-subqueries.html) · [MySQL set operations](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/set-operations.html)

## 4. Salary questions, windows, and CTEs

First ask what the interviewer means by **second highest** or **top N**. They might want a salary value, everyone who earned that value, or exactly N people. A subquery such as `MAX(salary)` below the global maximum finds the second-highest distinct salary. Joining or filtering by that value can return several employees. For top salary **per department**, compare against the maximum from the same department.

A **window function** computes a value over related rows and leaves each original row in the result. Use `PARTITION BY department_id` to restart the calculation for each department.

| Function | What happens with ties | When to use it |
| --- | --- | --- |
| `ROW_NUMBER()` | Gives each row a different number. | Pick exactly N rows. Add a stable tie-breaker. |
| `RANK()` | Gives ties the same rank and leaves a gap after the tie. | Show competition positions such as 1, 2, 2, 4. |
| `DENSE_RANK()` | Gives ties the same rank and leaves no gap. | Find the Nth distinct value and everyone who shares it. |

For a running total, use a window such as `SUM(salary) OVER (PARTITION BY department_id ORDER BY hired_on, employee_id ROWS UNBOUNDED PRECEDING)`. The window starts at the first row and ends at the current one. Use a stable order. To filter a window result, put that result in a derived table or CTE and filter outside it. The WHERE clause of the inner query runs before the window result is available. [MySQL window function rules](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/window-functions-usage.html) · [MySQL ranking functions](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/window-function-descriptions.html)

A **CTE** gives a name to a result used by one SQL statement. It can make a query easier to read. MySQL can merge or materialize it depending on the plan. A **recursive CTE** starts with an anchor query and repeatedly uses the previous result. For a reporting hierarchy, start with one manager and find the employees reporting to each row. The recursion stops when no further rows match. If the data may have cycles, guard against them and check how the database limits recursion. [MySQL common table expressions](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/with.html)

## 5. Pagination and duplicate data

**Offset pagination** uses `LIMIT` and `OFFSET`. It is easy to jump to a page, but a deep offset can make MySQL read and skip many rows. **Keyset pagination** uses the last row's sort values to continue. Add a unique tie-breaker, such as `ORDER BY salary DESC, employee_id DESC`. Use both values in the cursor so equal salaries can span different pages. Updates to sort values can still affect what a later page sees. Decide whether a live list or a consistent snapshot is required. [MySQL LIMIT optimization](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/limit-optimization.html)

To find duplicates, group by the key that should be unique and use `HAVING COUNT(*) > 1`. Decide which duplicate to keep before writing a delete. You can assign `ROW_NUMBER()` ordered by the rule you chose, preview rows with a number greater than one, and use an appropriate cleanup query. In a real system, enforce the rule with a constraint once the data is clean. Repeated salaries are valid lab data. Repeated email addresses violate the lab's unique key.

## 6. InnoDB transactions, isolation, and locks

A **transaction** groups work that should be saved or undone together. **Autocommit** normally gives each standalone InnoDB statement its own transaction. Use `START TRANSACTION` for a group of statements. `COMMIT` keeps the changes. `ROLLBACK` discards the pending work. A savepoint lets you roll back only part of the current transaction. Many schema statements, including regular CREATE TABLE and ALTER TABLE, cause implicit commits. Keep them out of a transaction that relies on rolling back data changes. [MySQL commit and rollback](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/commit.html) · [MySQL implicit commits](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/implicit-commit.html)

**ACID** describes four properties. Atomicity keeps related writes together. Consistency means the data should follow its rules before and after a successful transaction. Isolation controls what concurrent work can see or affect. Durability describes how the database keeps committed changes after failure, under its durability settings. [InnoDB and the ACID model](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/mysql-acid.html)

**MVCC** lets InnoDB use row versions to give a consistent read a snapshot. At **READ COMMITTED**, each normal consistent SELECT gets a fresh snapshot. At **REPEATABLE READ**, the default InnoDB level, normal consistent reads in the same transaction use the snapshot established by the first such read. **READ UNCOMMITTED** can allow dirty reads. **SERIALIZABLE** is stricter and can make reads take locks. An interview answer should distinguish a dirty read of uncommitted changes, a changed value on rereading a row, and a changed set of rows when repeating a range query. InnoDB implementation details depend on the level and whether the read locks rows. [InnoDB transaction isolation](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-transaction-isolation-levels.html)

A locking read such as `SELECT ... FOR UPDATE` can reserve matching records while the transaction decides what to change. When transactions take locks in opposite orders, they can deadlock. InnoDB can roll one back. Keep transactions short, use a consistent lock order where possible, and retry the full transaction if the operation allows a safe retry. Use the two-session lab exercise to see snapshots before adding locks. [InnoDB locking reads](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-locking-reads.html) · [InnoDB deadlocks](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-deadlocks.html)

## 7. How InnoDB indexes find a row

InnoDB's **clustered index** stores the table rows using the primary key when one is defined. A **secondary index** stores its indexed values and the primary key value. For a lookup by email, MySQL can find the primary key through the email index and then read additional fields from the clustered index. A **covering index** has all the fields needed by a particular query, which can save that second lookup. Coverage is a property of an index and query together. [Clustered and secondary indexes](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-index-types.html)

The lab's composite index is `(department_id, salary, employee_id)`. It groups entries by department, then sorts by salary within that department, then by employee ID within each salary. A query can efficiently use a leftmost prefix such as department alone or department plus a salary range. A query filtering only on salary should not assume it will get a direct lookup on that index. MySQL can still choose an index scan or another plan. After a range predicate, later columns can still help with filtering, ordering, or coverage even when they do not narrow the starting index range in the same way an equality prefix does. [Multiple-column indexes](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/multiple-column-indexes.html) · [MySQL range optimization](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/range-optimization.html)

Choose index order based on common filters, joins, and sorting. More indexes add storage and make writes maintain more structures. If `hired_on` has a normal index, write a date range such as `hired_on >= '2024-01-01' AND hired_on < '2025-01-01'` for a year filter. That lets the engine search the stored column directly. A function such as `YEAR(hired_on)` can make that harder with an ordinary index. Match parameter types to column types and check the real plan. [MySQL uses of indexes](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/mysql-indexes.html)

## 8. Read an EXPLAIN plan before tuning

MySQL chooses a plan using estimated costs. A full scan can be sensible for a small table or a query that reads most rows. Test with realistic data and inspect the plan before creating or forcing an index.

| Plan field | How to read it |
| --- | --- |
| `type` | How MySQL accesses the table. `const` can be a unique equality lookup. `ref` can read matching index values. `range` uses a range. `index` is an index scan. `ALL` is a table scan. |
| `possible_keys` | Candidate indexes for finding rows. |
| `key` and `key_len` | The chosen index and how much of the key MySQL uses to access rows. A covering scan can use an index for an additional reason. |
| `rows` and `filtered` | Estimated rows examined and the percentage expected to survive the table condition. They help explain how much work may pass to the next step. |
| `Extra` | Useful details such as `Using index` for a covering read, `Using index condition` for a condition checked at the index, or `Using filesort` for a separate sort. A filesort can happen in memory. |

`EXPLAIN` shows the plan. `EXPLAIN ANALYZE` runs the query and reports actual timings, row counts, and loops. In the lab, start with the email lookup and the department-salary range. Compare which index each query uses and whether it needs to read columns from the table. In a larger query, check the expensive steps, compare estimates to actual rows, and adjust the query or index based on what you find. [MySQL EXPLAIN fields](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/explain-output.html) · [MySQL EXPLAIN ANALYZE](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/explain.html)

## Explain it aloud

> I start by deciding what one row of the result should mean. Then I check how to handle missing matches and ties. If the query is slow, I use EXPLAIN to see the access method, chosen index, and estimated rows. For a SELECT I can safely run, I compare those estimates with EXPLAIN ANALYZE and test the change against data that looks like production.
