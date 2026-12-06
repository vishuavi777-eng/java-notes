# MySQL Advanced SQL Lab

The checked-in lab lives at repository path `examples/mysql-advanced-sql/`. It extends the earlier Employee tutorial with customer/order/product/payment/task data. Use **a new disposable MySQL 8.4 database only**; never run against production. Read [30 solved exercises](advanced-sql-practice.md) alongside the files.

## Setup and checks

From the lab directory, create a new database (choose an unused name) as a local lab user with the needed privileges. Supply credentials through your normal secure local MySQL login configuration. Connect to the empty schema with the CLI:

~~~sql
CREATE DATABASE employee_sql_lab;
USE employee_sql_lab;
SET SESSION default_storage_engine=InnoDB;
SELECT VERSION(),@@sql_mode,@@transaction_isolation;
SOURCE schema.sql;
SOURCE queries.sql;
~~~

SOURCE is a mysql client command; use the full file path if starting elsewhere. See README for the lightweight SQLite result checker and expected results. SQLite runs a common query subset only; it is not a substitute for MySQL 8.4 type, collation, optimizer, locking or transaction tests.

## Plans and MySQL-specific syntax

~~~sql
SHOW INDEX FROM employees;
EXPLAIN SELECT employee_id,salary FROM employees
WHERE department_id=10 AND salary>=90000;
EXPLAIN ANALYZE SELECT employee_id,salary FROM employees
WHERE department_id=10 AND salary>=90000;
SELECT employee_id FROM employees WHERE department_id <=> NULL;
SELECT DATE_FORMAT(order_date,'%Y-%m') AS month_key, COUNT(*)
FROM orders GROUP BY DATE_FORMAT(order_date,'%Y-%m') ORDER BY month_key;
~~~

Compare date-range queries against YEAR(hired_on); no performance improvement is promised on ten rows. Verify indexes and plans with realistic distributions.

## Two sessions — visibility

Open two connections to the same lab schema. Restore employee 1 salary to 120000 and ensure no earlier transaction remains. A:

~~~sql
SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ;
START TRANSACTION;
SELECT salary FROM employees WHERE employee_id=1;
~~~

B:

~~~sql
START TRANSACTION;
UPDATE employees SET salary=125000 WHERE employee_id=1;
COMMIT;
~~~

A:

~~~sql
SELECT salary FROM employees WHERE employee_id=1; -- expect 120000
COMMIT;
SELECT salary FROM employees WHERE employee_id=1; -- expect 125000
~~~

Restore salary in B and commit. Repeat using READ COMMITTED in A (second read expects 125000). For dirty read, set A to READ UNCOMMITTED, update but do not commit in B, read in A, rollback B and end A. For phantom example, query department 30 in A, insert a temporary unique employee for it in B and commit; RC can see it, RR ordinary consistent read keeps prior empty set. End A before deleting the temporary employee and committing in B.

## Two sessions — deadlock

Use separate sessions A and B, both START TRANSACTION. A locks employee 1 with FOR UPDATE; B locks employee 2. A requests employee 2 (blocks), then B requests employee 1 (cycle). One transaction is normally chosen as victim (1213); do not predict which. Roll back both connections after observing results. Inspect SHOW ENGINE INNODB STATUS if permitted. A timeout instead of deadlock can occur if detection is disabled or the order differs.

For a range-lock test under RR, A selects a salary range within department 10 FOR UPDATE; B attempts to insert a matching new employee. The chosen index and gap coverage determine which insert blocks; rollback A and B and inspect plan/locks. Do not leave transactions open.

## Evidence

The common query result check, schema and predicted output are included. Actual server plans, locking, and isolation behavior require a running MySQL server; no MySQL execution is implied by the SQLite checks.

[Isolation](isolation-levels.md) · [Deadlocks](locking-deadlocks.md) · [Query optimization](query-optimization.md)
