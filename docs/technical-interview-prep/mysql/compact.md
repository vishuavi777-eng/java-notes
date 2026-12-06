# MySQL Interview Preparation — Compact Notes

**Canonical module:** [SQL / MySQL roadmap](../../sql-mysql/index.md) · [30 worked exercises and expected results](../../sql-mysql/advanced-sql-practice.md) · [Checked-in MySQL lab](../../sql-mysql/mysql-lab.md). The earlier tutorial remains a smaller independent Employee dataset; do not mix datasets.

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Query diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Tables, keys, and normalization

A **primary key** identifies a row. A **foreign key** checks that a referenced row exists. A **unique constraint** prevents duplicate values for the fields it covers. In the lab, an employee stores a department ID, and the Department table stores the department name. This keeps the name in one place. Keeping each fact in the right table is part of **normalization**.

Before writing a query, decide what one result row should represent. A report can return one row per employee, per department, or per salary. This helps you choose a join, a grouping, or a window function.

## WHERE, GROUP BY, HAVING, and CASE

`WHERE` filters rows before grouping. `GROUP BY` puts rows with the same values into a group. `HAVING` filters those groups after aggregation. Use `ORDER BY` when the result needs a specific order. A grouped result usually selects grouping columns and aggregate values. MySQL can also allow a column that the grouped values determine, such as the name of a department identified by its primary key.

`COUNT(*)` counts result rows. `COUNT(column)` counts non-null values in that column. `COUNT(DISTINCT column)` counts distinct non-null values. Use `CASE` inside `SUM` or `COUNT` to count or total rows that meet a condition. With COUNT, have CASE return null for rows you want to skip.

## Joins and nulls

**INNER JOIN** returns matching rows. **LEFT JOIN** keeps every left-side row and uses nulls on the right when there is no match. **RIGHT JOIN** keeps the right side. A **full outer join** keeps matches and unmatched rows from both sides. In MySQL, combine a left join with the unmatched rows from the other side using `UNION ALL`. A **CROSS JOIN** without a condition pairs all rows from both tables. A **self-join** uses the same table with different aliases, such as Employee joined to Employee to find each person's manager.

When you want every department, put the active-employee condition in the LEFT JOIN's `ON` clause. If you put that right-side condition in `WHERE`, an empty department can disappear. Use `COUNT(employee_id)` to get zero for the empty department. The left join still produces a row, so `COUNT(*)` would count it.

## Subqueries and duplicate rows

A **subquery** is a query inside another query. A **correlated subquery** uses a value from the outer query, such as its department ID. `EXISTS` checks whether a related row exists. `NOT EXISTS` is useful for finding missing matches, such as departments with no employees. With `NOT IN`, a null in the subquery can make the condition unknown and remove rows you expected.

A join can return one row for each matching pair. That is normal with one-to-many relationships. Choose a group or use `EXISTS` when you want one row per parent. To find duplicate values, group by the fields that matter and use `HAVING COUNT(*) > 1`. `UNION` removes duplicate result rows while `UNION ALL` keeps them.

## Salary questions, window functions, and CTEs

`MAX(salary)` gives the highest value. To find the employees with that salary, return the rows that match the value. Ask whether the interviewer wants one row, everyone tied at a value, or the second-highest **distinct** value.

Window functions keep the original rows and add a value to each one. `PARTITION BY department_id` makes a window calculation start again in each department.

- `ROW_NUMBER()` gives every row its own number. Use a tie-breaker to pick exactly N rows in a stable order.
- `RANK()` gives equal values the same rank and leaves a gap afterward.
- `DENSE_RANK()` gives equal values the same rank without a gap. Use it for the Nth distinct salary.

A **CTE** names a query result you can use in the same statement. Put a window calculation in a CTE when you need to filter by its result. A **recursive CTE** repeats a step, such as finding the next level of employees in a reporting chain.

## Pagination

**Offset pagination** uses `LIMIT` and `OFFSET`. It is easy to ask for a page number, but a high offset can make MySQL skip many rows. **Keyset pagination** uses the last row's sort values to find the next page. Use a stable order, such as salary followed by employee ID, and keep both in the cursor when equal salaries can appear.

## Transactions, isolation, and locking

A **transaction** lets several changes succeed or roll back together. `COMMIT` keeps the work. `ROLLBACK` discards pending changes. With autocommit, each standalone InnoDB statement normally runs in its own transaction. Some schema changes cause implicit commits, so keep them separate from a data change you plan to roll back.

**ACID** stands for atomicity, consistency, isolation, and durability. Related writes take effect together, the data should follow its rules, concurrent transactions have rules about what they can see, and committed changes should survive a failure under the database's durability settings.

**Isolation** controls what a transaction can see from other transactions. A **dirty read** sees a change that has not committed yet. In InnoDB, a normal SELECT at **READ COMMITTED** gets a fresh snapshot each time. At **REPEATABLE READ**, the default InnoDB level, normal SELECTs in the same transaction reuse its snapshot. **READ UNCOMMITTED** can allow dirty reads. **SERIALIZABLE** provides stricter isolation.

A locking read such as `SELECT ... FOR UPDATE` can hold locks until the transaction ends. Two transactions can deadlock if each waits for a lock held by the other. InnoDB can roll one back. Keep transactions short and retry the whole transaction if the operation is safe to retry.

## Indexes and EXPLAIN

InnoDB's **clustered index** stores the full row, usually by primary key. A **secondary index** stores its indexed fields and the primary key. A query can use that key to read the rest of the row. A **covering index** has all the fields the query needs, so MySQL can avoid reading the full row.

A **composite index** has several columns in a specific order. An index on `(department_id, salary)` can help a query that filters by department and then salary. A filter on salary alone should not assume it gets the same lookup. Indexes can speed up reads and also add work to writes.

When filtering on an indexed date, use a range on the original column when it fits the query. An expression such as `YEAR(hired_on)` can make a direct lookup harder with an ordinary index. Check the plan to see which access MySQL chose.

`EXPLAIN` shows the plan. Read `type` to see how MySQL accesses the table, `possible_keys` to see candidates, and `key` to see the index chosen. `rows` and `filtered` are estimates. `EXPLAIN ANALYZE` runs the query and shows actual rows, time, and loops. A table scan can be the right plan when the table is small or the query needs most rows.

## Practice questions

Answer each question aloud before opening it.

??? question "1. How would you count employees and still show empty departments?"

    I'd start from Department and left join Employee. Then I'd count the employee ID, so a department with no matching employee gets zero.

    **Follow-up** — Why would COUNT(*) give a different result for that department?

??? question "2. When do you use WHERE, and when do you use HAVING?"

    I'd use WHERE to filter the rows before grouping. I'd use HAVING to keep groups based on a result such as an employee count.

    **Follow-up** — Where does an active-employee filter go if every department must appear?

??? question "3. How do you find departments with no employees?"

    I'd use NOT EXISTS with a subquery that matches employees to the current department. An empty department has no matching row.

    **Follow-up** — Why can a null in a NOT IN subquery cause a surprise?

??? question "4. How do you get the second-highest distinct salary per department?"

    I'd use DENSE_RANK, partition by department, and order salaries from highest to lowest. I'd filter to rank two in an outside query. That returns all employees tied at the second salary.

    **Follow-up** — What would you use to return exactly two rows per department?

??? question "5. How do you find employees several levels below a manager?"

    I'd use a recursive CTE. It starts with the manager and joins each set of results to Employee to find the next level of reports.

    **Follow-up** — When is a single self-join enough?

??? question "6. What makes pagination stable when salaries are equal?"

    I'd sort by salary and a unique ID. With keyset pagination, I'd keep both values from the last row of the page and use them to continue from that point.

    **Follow-up** — What work does a large OFFSET make the database do?

??? question "7. Can two SELECTs in one transaction read different values?"

    Yes. In InnoDB READ COMMITTED, each plain SELECT gets a new snapshot. If another transaction commits between the two reads, the second read can see the new value. REPEATABLE READ keeps the first snapshot for normal consistent reads.

    **Follow-up** — How is a locking read different from a normal SELECT?

??? question "8. What is a covering index?"

    It holds all the fields a particular query needs. MySQL can answer that query using the index without fetching full rows for extra columns.

    **Follow-up** — Why can the same index cover one query and leave another needing full rows?

??? question "9. What do you check first in EXPLAIN?"

    I'd check the access type, chosen index, and estimated rows. Then I'd compare the estimates to actual rows and time with EXPLAIN ANALYZE on a SELECT I can safely run.

    **Follow-up** — Why might MySQL choose a table scan even when an index exists?
