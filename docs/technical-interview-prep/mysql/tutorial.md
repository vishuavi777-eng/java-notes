# MySQL Interview Preparation — Hands-on Tutorial

**Canonical module:** [SQL / MySQL roadmap](../../sql-mysql/index.md) · [30 worked exercises and expected results](../../sql-mysql/advanced-sql-practice.md) · [Checked-in MySQL lab](../../sql-mysql/mysql-lab.md). The earlier tutorial remains a smaller independent Employee dataset; do not mix datasets.

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Query diagram](diagrams.md)

Use this Employee dataset to practice the same SQL patterns in both extracted chats. It has a department with no employees, employees with equal salaries, and a reporting chain that is more than one level deep.

## 1. Create the lab dataset

Run the SQL on a local MySQL 8.4 instance. MySQL 8.0.18 or later can also run the queries, including `EXPLAIN ANALYZE`. Use a new database for the lab. If `employee_interview_lab` already exists, choose a different name in the first two statements. The transaction exercise later uses the same sample data.

~~~sql
CREATE DATABASE employee_interview_lab;
USE employee_interview_lab;

CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
) ENGINE = InnoDB;

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    department_id INT NOT NULL,
    manager_id INT NULL,
    name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL,
    hired_on DATE NOT NULL,
    active BOOLEAN NOT NULL,
    UNIQUE KEY uq_employees_email (email),
    KEY ix_employees_dept_salary (department_id, salary, employee_id),
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id),
    CONSTRAINT fk_employees_manager
        FOREIGN KEY (manager_id) REFERENCES employees (employee_id)
) ENGINE = InnoDB;

INSERT INTO departments (department_id, name) VALUES
    (10, 'Engineering'),
    (20, 'Operations'),
    (30, 'Support');

INSERT INTO employees
    (employee_id, department_id, manager_id, name, email, salary, hired_on, active)
VALUES
    (1, 10, NULL, 'Asha', 'asha@example.com', 120000.00, '2022-01-10', TRUE),
    (5, 20, NULL, 'Noor', 'noor@example.com', 110000.00, '2022-03-10', TRUE);

INSERT INTO employees
    (employee_id, department_id, manager_id, name, email, salary, hired_on, active)
VALUES
    (2, 10, 1, 'Ravi', 'ravi@example.com', 100000.00, '2023-02-01', TRUE),
    (3, 10, 1, 'Mina', 'mina@example.com', 100000.00, '2023-06-10', TRUE),
    (6, 20, 5, 'Isha', 'isha@example.com', 90000.00, '2023-05-08', TRUE),
    (7, 20, 5, 'Om', 'om@example.com', 70000.00, '2024-05-03', FALSE);

INSERT INTO employees
    (employee_id, department_id, manager_id, name, email, salary, hired_on, active)
VALUES
    (4, 10, 2, 'Dev', 'dev@example.com', 80000.00, '2024-01-15', TRUE),
    (8, 20, 6, 'Kiran', 'kiran@example.com', 85000.00, '2024-06-01', TRUE);
~~~

The keys enforce unique IDs and emails and keep the department and manager references valid. We insert managers before the employees who refer to them. An employee at the top of a reporting chain has a null manager. The foreign key checks that a manager row exists. The application still owns the rule that the hierarchy should have no cycles.

## 2. Count employees and keep empty departments

~~~sql
SELECT d.name AS department,
       COUNT(e.employee_id) AS total_employees,
       SUM(CASE WHEN e.active = TRUE THEN 1 ELSE 0 END) AS active_employees
FROM departments AS d
LEFT JOIN employees AS e ON e.department_id = d.department_id
GROUP BY d.department_id, d.name
ORDER BY d.department_id;
~~~

| Department | Total | Active |
| --- | ---: | ---: |
| Engineering | 4 | 4 |
| Operations | 4 | 3 |
| Support | 0 | 0 |

Trace Support. The left join keeps one row with nulls in its employee columns. `COUNT(e.employee_id)` ignores the null and returns 0. `COUNT(*)` would count the joined row and return 1. The `CASE` expression returns 0 on that row.

To count active employees while keeping every department, move the active condition to the join and count matching IDs. To keep only departments with at least four active employees, add `HAVING COUNT(e.employee_id) >= 4` after the grouping.

~~~sql
SELECT d.name AS department, COUNT(e.employee_id) AS active_employees
FROM departments AS d
LEFT JOIN employees AS e
    ON e.department_id = d.department_id AND e.active = TRUE
GROUP BY d.department_id, d.name
ORDER BY d.department_id;
~~~

Try moving the active condition after the join as `WHERE e.active = TRUE`. Support disappears because its joined value is null and the condition does not evaluate to true.

## 3. Find managers and their reports

Join Employee to itself once for direct managers. Two aliases let the same table play two roles.

~~~sql
SELECT e.name AS employee, m.name AS manager
FROM employees AS e
LEFT JOIN employees AS m ON m.employee_id = e.manager_id
ORDER BY e.employee_id;
~~~

Asha and Noor have null managers. Ravi and Mina report to Asha. Dev reports to Ravi. To walk beyond one level, use a recursive CTE. The first SELECT starts with Asha. The recursive SELECT finds the children of the rows found on the previous step.

~~~sql
WITH RECURSIVE team AS (
    SELECT employee_id, name, manager_id, 0 AS depth
    FROM employees
    WHERE employee_id = 1

    UNION ALL

    SELECT e.employee_id, e.name, e.manager_id, t.depth + 1
    FROM employees AS e
    JOIN team AS t ON e.manager_id = t.employee_id
)
SELECT name, depth
FROM team
ORDER BY depth, employee_id;
~~~

You should get Asha at depth 0, then Ravi and Mina at depth 1, then Dev at depth 2. The lab's hierarchy is a tree. For general data, decide how to handle cycles and limit how far the query may walk. [MySQL recursive CTEs](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/with.html)

## 4. Find top salaries and handle ties

Use a correlated subquery to find every employee with the top salary in their own department. The inner query uses the current employee's department ID.

~~~sql
SELECT e.department_id, e.name, e.salary
FROM employees AS e
WHERE e.salary = (
    SELECT MAX(other.salary)
    FROM employees AS other
    WHERE other.department_id = e.department_id
)
ORDER BY e.department_id, e.employee_id;
~~~

Asha and Noor are the top earners in their departments. If two employees tie for the maximum, the query returns both. An aggregate such as `MAX(salary)` alone gives a value and leaves the question of who earned it open.

Now find everyone with the **second-highest distinct salary** in their department.

~~~sql
WITH ranked AS (
    SELECT employee_id, department_id, name, salary,
           DENSE_RANK() OVER (
               PARTITION BY department_id ORDER BY salary DESC
           ) AS salary_rank
    FROM employees
)
SELECT department_id, name, salary
FROM ranked
WHERE salary_rank = 2
ORDER BY department_id, employee_id;
~~~

Expect Ravi and Mina at 100000.00 and Isha at 90000.00. In Engineering the salaries are 120000, 100000, 100000, and 80000. `RANK` gives ranks 1, 2, 2, 4. `DENSE_RANK` gives 1, 2, 2, 3. If the interviewer asks for exactly two rows per department, use `ROW_NUMBER` with a tie-breaker such as employee ID and filter to the first two rows. Keep the tie-breaker out of the `DENSE_RANK` window when equal salaries should share a rank. [MySQL ranking functions](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/window-function-descriptions.html)

## 5. Page through employees with a stable order

Offset pagination uses `LIMIT` and `OFFSET`. The lab uses a cursor for the second page so you can see how it handles tied salaries. Start with two employees from Engineering.

~~~sql
SELECT employee_id, name, salary
FROM employees
WHERE department_id = 10
ORDER BY salary DESC, employee_id DESC
LIMIT 2;
~~~

The page returns Asha and Mina. Mina has the last pair of values, `(100000.00, 3)`. Use both values to request rows after her.

~~~sql
SELECT employee_id, name, salary
FROM employees
WHERE department_id = 10
  AND (salary < 100000.00 OR (salary = 100000.00 AND employee_id < 3))
ORDER BY salary DESC, employee_id DESC
LIMIT 2;
~~~

The next page returns Ravi and Dev. The employee ID is what keeps both employees at salary 100000 from getting skipped or repeated by the cursor predicate. In application code, bind the cursor values as query parameters.

## 6. See rollback and isolation in action

Update Asha's salary inside a transaction and read it before and after rollback.

~~~sql
START TRANSACTION;
UPDATE employees SET salary = 125000.00 WHERE employee_id = 1;
SELECT salary FROM employees WHERE employee_id = 1;
ROLLBACK;
SELECT salary FROM employees WHERE employee_id = 1;
~~~

The first SELECT returns 125000.00 inside your own transaction. The second returns 120000.00 after rollback. The primary key in the WHERE clause keeps the change on one row.

For a two-session exercise, open two connections to this lab database. In **Session A**, set the level, start a transaction, and read the row.

~~~sql
SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ;
START TRANSACTION;
SELECT salary FROM employees WHERE employee_id = 1;
~~~

In **Session B**, update and commit the row while A stays open.

~~~sql
START TRANSACTION;
UPDATE employees SET salary = 125000.00 WHERE employee_id = 1;
COMMIT;
~~~

Back in **Session A**, repeat the plain SELECT, commit, and read again.

~~~sql
SELECT salary FROM employees WHERE employee_id = 1;
COMMIT;
SELECT salary FROM employees WHERE employee_id = 1;
~~~

The repeatable read still sees 120000.00 in A's open transaction. After A commits, its next read sees 125000.00. After each run, restore the sample with `UPDATE employees SET salary = 120000.00 WHERE employee_id = 1;` and commit it in the lab. Run the two-session steps again with READ COMMITTED in A to see the newer value on the second SELECT inside the transaction. These are ordinary consistent reads. Locking reads such as `SELECT ... FOR UPDATE` follow different rules. [MySQL InnoDB isolation](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-transaction-isolation-levels.html)

## 7. Read plans with EXPLAIN

The first query looks up one row by unique email. The second starts with the first column of the composite index and filters a salary range.

~~~sql
EXPLAIN FORMAT=TRADITIONAL
SELECT name FROM employees WHERE email = 'asha@example.com';

EXPLAIN FORMAT=TRADITIONAL
SELECT employee_id, salary
FROM employees
WHERE department_id = 10 AND salary >= 100000.00
ORDER BY salary DESC, employee_id DESC;

EXPLAIN ANALYZE
SELECT employee_id, salary
FROM employees
WHERE department_id = 10 AND salary >= 100000.00
ORDER BY salary DESC, employee_id DESC;
~~~

Start with **key** for the chosen index and **type** for how MySQL accesses the rows. Then read **rows** and **filtered** as estimates. On MySQL 8.4.9, the unique lookup used `uq_employees_email` with type `const`. The range query used `ix_employees_dept_salary` and reported `Using index` because both selected columns are available in that index. A tiny table can produce a different plan from a production table. `EXPLAIN ANALYZE` actually runs the query and reports actual rows, timing, and loops. In this run, the range returned three rows. [EXPLAIN output](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/explain-output.html) · [EXPLAIN ANALYZE](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/explain.html)

## 8. Practice without looking at the queries

1. **Find empty departments with `NOT EXISTS`.** Expect one row, Support. Check that your subquery is linked to the department in the outside query.
2. **Find every employee with a repeated salary.** Group by salary and use `HAVING COUNT(*) > 1`, then use those salary values to find the employee rows. Expect Ravi and Mina.
3. **Find exactly two employees per department by salary.** Use `ROW_NUMBER` and break salary ties by employee ID ascending. Expect Asha and Ravi in Engineering, and Noor and Isha in Operations.
