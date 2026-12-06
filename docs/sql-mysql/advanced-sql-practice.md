# Advanced SQL Interview Practice

These 30 worked exercises use the [checked-in lab](mysql-lab.md). Reason at the correct grain before writing SQL; each query has an expected result from the fixed dataset. The source conversations are distilled, not reproduced. For full schemas see the lab README. Expected results were checked with SQLite on the common SQL subset; MySQL runtime is separate.

## Fundamentals and joins

### 01. Active employees earning at least 100000

~~~sql
SELECT employee_id,name,salary
FROM employees
WHERE active=1 AND salary>=100000
ORDER BY salary DESC,employee_id;
~~~

Filter active rows before sorting. Unique ID resolves equal salaries.

**Expected rows (in column order):**

~~~text
10 | Tara | 130000
1 | Asha | 120000
5 | Noor | 110000
2 | Ravi | 100000
3 | Mina | 100000
~~~

### 02. Half-open year range

~~~sql
SELECT employee_id,name
FROM employees
WHERE hired_on >= '2024-01-01' AND hired_on < '2025-01-01'
ORDER BY hired_on,employee_id;
~~~

Use a half-open interval, including both boundary dates correctly for a datetime.

**Expected rows (in column order):**

~~~text
4 | Dev
7 | Om
8 | Kiran
9 | Lee
10 | Tara
~~~

### 03. Employee counts including empty departments

~~~sql
SELECT d.name,COUNT(e.employee_id) AS total,SUM(CASE WHEN e.active=1 THEN 1 ELSE 0 END) AS active_count
FROM departments d
LEFT JOIN employees e ON e.department_id=d.department_id
GROUP BY d.department_id,d.name
ORDER BY d.department_id;
~~~

COUNT(employee_id) ignores the null-extended row; CASE returns zero for no match.

**Expected rows (in column order):**

~~~text
Engineering | 4 | 4
Operations | 5 | 4
Support | 0 | 0
~~~

### 04. Departments with at least four employees

~~~sql
SELECT d.name,COUNT(e.employee_id) AS total
FROM departments d
JOIN employees e ON e.department_id=d.department_id
GROUP BY d.department_id,d.name
HAVING COUNT(e.employee_id)>=4
ORDER BY total DESC,d.department_id;
~~~

HAVING filters groups rather than employees.

**Expected rows (in column order):**

~~~text
Operations | 5
Engineering | 4
~~~

### 05. Unassigned employees

~~~sql
SELECT employee_id,name
FROM employees
WHERE department_id IS NULL
ORDER BY employee_id;
~~~

NULL is not equal to zero or an empty string.

**Expected rows (in column order):**

~~~text
9 | Lee
~~~

### 06. Empty departments using anti-join

~~~sql
SELECT d.name
FROM departments d
WHERE NOT EXISTS (SELECT 1
FROM employees e
WHERE e.department_id=d.department_id)
ORDER BY d.department_id;
~~~

NOT EXISTS uses the correlated department key; no null-membership trap.

**Expected rows (in column order):**

~~~text
Support
~~~

### 07. Direct manager (including roots)

~~~sql
SELECT e.name,m.name AS manager
FROM employees e
LEFT JOIN employees m ON m.employee_id=e.manager_id
ORDER BY e.employee_id;
~~~

LEFT JOIN keeps top-level employees and the unassigned employee.

**Expected rows (in column order):**

~~~text
Asha | NULL
Ravi | Asha
Mina | Asha
Dev | Ravi
Noor | NULL
Isha | Noor
Om | Noor
Kiran | Isha
Lee | NULL
Tara | Noor
~~~

### 08. Employees earning more than their manager

~~~sql
SELECT e.name,m.name AS manager
FROM employees e
JOIN employees m ON m.employee_id=e.manager_id
WHERE e.salary>m.salary
ORDER BY e.employee_id;
~~~

Compare values across aliases; Tara earns more than Noor.

**Expected rows (in column order):**

~~~text
Tara | Noor
~~~

### 09. Pairs of colleagues sharing a manager

~~~sql
SELECT a.name,b.name
FROM employees a
JOIN employees b ON a.manager_id=b.manager_id AND a.employee_id<b.employee_id
ORDER BY a.employee_id,b.employee_id;
~~~

The ID inequality removes self-pairs and mirrored pairs.

**Expected rows (in column order):**

~~~text
Ravi | Mina
Isha | Om
Isha | Tara
Om | Tara
~~~

### 10. Empty departments and unassigned employees (full outer emulation)

~~~sql
SELECT d.department_id AS department_id,e.employee_id AS employee_id
FROM departments d
LEFT JOIN employees e ON e.department_id=d.department_id
UNION ALL SELECT d.department_id,e.employee_id
FROM employees e
LEFT JOIN departments d ON d.department_id=e.department_id
WHERE d.department_id IS NULL
ORDER BY department_id,employee_id;
~~~

First arm retains all departments; second adds only employees with no match.

**Expected rows (in column order):**

~~~text
NULL | 9
10 | 1
10 | 2
10 | 3
10 | 4
20 | 5
20 | 6
20 | 7
20 | 8
20 | 10
30 | NULL
~~~

## Salary and analytical queries

### 11. Second-highest distinct salary

~~~sql
SELECT MAX(salary) AS second_salary
FROM employees
WHERE salary < (SELECT MAX(salary)
FROM employees);
~~~

MAX below the global MAX returns the second distinct value or NULL if absent.

**Expected rows (in column order):**

~~~text
120000
~~~

### 12. Top earners per assigned department, preserving ties

~~~sql
SELECT e.department_id,e.name,e.salary
FROM employees e
WHERE e.salary=(SELECT MAX(x.salary)
FROM employees x
WHERE x.department_id=e.department_id)
ORDER BY e.department_id,e.employee_id;
~~~

Correlate on department; all maximum ties pass. Unassigned rows intentionally excluded.

**Expected rows (in column order):**

~~~text
10 | Asha | 120000
20 | Tara | 130000
~~~

### 13. Above department average

~~~sql
SELECT e.name,e.salary
FROM employees e
WHERE e.salary>(SELECT AVG(x.salary)
FROM employees x
WHERE x.department_id=e.department_id)
ORDER BY e.employee_id;
~~~

The average is computed per outer department, not globally.

**Expected rows (in column order):**

~~~text
Asha | 120000
Noor | 110000
Tara | 130000
~~~

### 14. Duplicate salaries

~~~sql
SELECT salary,COUNT(*) AS occurrences
FROM employees
GROUP BY salary
HAVING COUNT(*)>1
ORDER BY salary;
~~~

Grouping returns one row per duplicated salary value, not an employee.

**Expected rows (in column order):**

~~~text
100000 | 2
~~~

### 15. Every employee with a duplicate salary

~~~sql
SELECT name,salary
FROM employees
WHERE salary IN (SELECT salary
FROM employees
GROUP BY salary
HAVING COUNT(*)>1)
ORDER BY employee_id;
~~~

Filter back to detail grain to keep both employees with repeated salaries.

**Expected rows (in column order):**

~~~text
Ravi | 100000
Mina | 100000
~~~

### 16. Second distinct salary per department with ties

~~~sql
WITH ranked AS (SELECT employee_id,department_id,name,salary,DENSE_RANK() OVER(PARTITION BY department_id
ORDER BY salary DESC) AS r
FROM employees
WHERE department_id IS NOT NULL) SELECT department_id,name,salary
FROM ranked
WHERE r=2
ORDER BY department_id,employee_id;
~~~

DENSE_RANK keeps all ties at salary level 2.

**Expected rows (in column order):**

~~~text
10 | Ravi | 100000
10 | Mina | 100000
20 | Noor | 110000
~~~

### 17. Exactly two highest-paid employees per department where possible

~~~sql
WITH ranked AS (SELECT employee_id,department_id,name,salary,ROW_NUMBER() OVER(PARTITION BY department_id
ORDER BY salary DESC,employee_id) AS r
FROM employees
WHERE department_id IS NOT NULL) SELECT department_id,name,salary
FROM ranked
WHERE r<=2
ORDER BY department_id,r;
~~~

ROW_NUMBER chooses exactly two per populated department here; tie-break by ID.

**Expected rows (in column order):**

~~~text
10 | Asha | 120000
10 | Ravi | 100000
20 | Tara | 130000
20 | Noor | 110000
~~~

### 18. Rank differences with ties

~~~sql
SELECT name,salary,ROW_NUMBER() OVER(ORDER BY salary DESC,employee_id) AS rn,RANK() OVER(ORDER BY salary DESC) AS competition_rank,DENSE_RANK() OVER(ORDER BY salary DESC) AS distinct_rank
FROM employees
WHERE department_id=10
ORDER BY rn;
~~~

Ranking by salary alone shares ties; ROW_NUMBER orders tied rows by ID.

**Expected rows (in column order):**

~~~text
Asha | 120000 | 1 | 1 | 1
Ravi | 100000 | 2 | 2 | 2
Mina | 100000 | 3 | 2 | 2
Dev | 80000 | 4 | 4 | 3
~~~

### 19. Running payroll by hire date

~~~sql
SELECT name,salary,SUM(salary) OVER(PARTITION BY department_id
ORDER BY hired_on,employee_id ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS running_payroll
FROM employees
WHERE department_id=10
ORDER BY hired_on,employee_id;
~~~

Explicit ROWS frame gives cumulative totals in deterministic hire order.

**Expected rows (in column order):**

~~~text
Asha | 120000 | 120000
Ravi | 100000 | 220000
Mina | 100000 | 320000
Dev | 80000 | 400000
~~~

### 20. Previous salary by hire order

~~~sql
SELECT name,salary,LAG(salary) OVER(ORDER BY hired_on,employee_id) AS previous_salary
FROM employees
WHERE department_id=10
ORDER BY hired_on,employee_id;
~~~

LAG returns NULL for the first row and the previous ordered salary thereafter.

**Expected rows (in column order):**

~~~text
Asha | 120000 | NULL
Ravi | 100000 | 120000
Mina | 100000 | 100000
Dev | 80000 | 100000
~~~

## Hierarchy, pagination and business reporting

### 21. Reporting hierarchy rooted at Asha (bounded; lab is acyclic)

~~~sql
WITH RECURSIVE team AS (SELECT employee_id,name,0 AS depth
FROM employees
WHERE employee_id=1
UNION ALL SELECT e.employee_id,e.name,t.depth+1
FROM employees e
JOIN team t ON e.manager_id=t.employee_id
WHERE t.depth<20) SELECT name,depth
FROM team
ORDER BY depth,employee_id;
~~~

Anchor + recursive member; explicit cap bounds expansion. Lab graph is acyclic.

**Expected rows (in column order):**

~~~text
Asha | 0
Ravi | 1
Mina | 1
Dev | 2
~~~

### 22. Keyset page after Mina (salary descending, ID descending)

~~~sql
SELECT employee_id,name,salary
FROM employees
WHERE department_id=10 AND (salary<100000 OR (salary=100000 AND employee_id<3))
ORDER BY salary DESC,employee_id DESC
LIMIT 2;
~~~

Use both salary and ID from prior page, or ties can be skipped.

**Expected rows (in column order):**

~~~text
2 | Ravi | 100000
4 | Dev | 80000
~~~

### 23. Customers with no orders

~~~sql
SELECT c.name
FROM customers c
WHERE NOT EXISTS (SELECT 1
FROM orders o
WHERE o.customer_id=c.customer_id)
ORDER BY c.customer_id;
~~~

Delta has no orders at all, distinct from a customer with only cancelled orders.

**Expected rows (in column order):**

~~~text
Delta
~~~

### 24. Monthly non-cancelled booked revenue, order count and average order value

~~~sql
WITH per_order AS (SELECT o.order_id,o.order_date,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue
FROM orders o
JOIN order_items i ON i.order_id=o.order_id
WHERE o.status<>'CANCELLED'
GROUP BY o.order_id,o.order_date) SELECT SUBSTR(order_date,1,7) AS month_key,COUNT(*) AS orders,ROUND(SUM(revenue),2) AS revenue,ROUND(AVG(revenue),2) AS avg_order_value
FROM per_order
GROUP BY SUBSTR(order_date,1,7)
ORDER BY month_key;
~~~

Aggregate lines at order grain before averaging. January order 101 = 90+100. February = 240+270; March open order = 40.

**Expected rows (in column order):**

~~~text
2024-01 | 1 | 190 | 190
2024-02 | 2 | 510 | 255
2024-03 | 1 | 40 | 40
~~~

### 25. Top products by booked revenue (non-cancelled orders)

~~~sql
SELECT p.name,SUM(i.quantity) AS units,ROUND(SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)),2) AS revenue
FROM order_items i
JOIN orders o ON o.order_id=i.order_id
JOIN products p ON p.product_id=i.product_id
WHERE o.status<>'CANCELLED'
GROUP BY p.product_id,p.name
ORDER BY revenue DESC,p.product_id
LIMIT 5;
~~~

Exclude cancelled orders before summing; use product ID as a stable tie-break.

**Expected rows (in column order):**

~~~text
Keyboard | 4 | 370
Desk | 1 | 240
Mouse | 2 | 90
Cable | 2 | 40
~~~

### 26. Customer lifetime booked value, including zero-order customers

~~~sql
WITH per_order AS (SELECT o.customer_id,o.order_id,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue
FROM orders o
JOIN order_items i ON i.order_id=o.order_id
WHERE o.status<>'CANCELLED'
GROUP BY o.customer_id,o.order_id) SELECT c.name,COUNT(p.order_id) AS total_orders,ROUND(COALESCE(SUM(p.revenue),0),2) AS revenue
FROM customers c
LEFT JOIN per_order p ON p.customer_id=c.customer_id
GROUP BY c.customer_id,c.name
ORDER BY revenue DESC,c.customer_id;
~~~

Left join the per-order totals to customers; include zero-order Delta.

**Expected rows (in column order):**

~~~text
Acme | 2 | 430
Beta | 1 | 270
Cedar | 1 | 40
Delta | 0 | 0
~~~

### 27. Sales employees ranked by booked revenue

~~~sql
WITH totals AS (SELECT o.sales_employee_id,COUNT(DISTINCT o.order_id) AS total_orders,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue
FROM orders o
JOIN order_items i ON i.order_id=o.order_id
WHERE o.status<>'CANCELLED'
GROUP BY o.sales_employee_id) SELECT e.name,t.total_orders,ROUND(t.revenue,2) AS revenue,DENSE_RANK() OVER(ORDER BY t.revenue DESC) AS sales_rank
FROM totals t
JOIN employees e ON e.employee_id=t.sales_employee_id
ORDER BY sales_rank,e.employee_id;
~~~

COUNT DISTINCT avoids counting two items as two orders. Rank unrounded totals.

**Expected rows (in column order):**

~~~text
Noor | 2 | 310 | 1
Ravi | 1 | 240 | 2
Asha | 1 | 190 | 3
~~~

### 28. Inventory labels for active products

~~~sql
SELECT name,stock_quantity,CASE WHEN stock_quantity=0 THEN 'OUT OF STOCK' WHEN stock_quantity<=5 THEN 'CRITICAL' WHEN stock_quantity<20 THEN 'LOW STOCK' ELSE 'IN STOCK' END AS inventory_status
FROM products
WHERE active=1
ORDER BY stock_quantity,product_id;
~~~

CASE tests smallest threshold first; exclude inactive Old monitor.

**Expected rows (in column order):**

~~~text
Mouse | 0 | OUT OF STOCK
Keyboard | 4 | CRITICAL
Desk | 12 | LOW STOCK
Cable | 30 | IN STOCK
~~~

### 29. Order revenue versus successful payments, avoiding fan-out

~~~sql
WITH lines AS (SELECT order_id,SUM(quantity*unit_price*(1-discount_percent/100.0)) AS revenue
FROM order_items
GROUP BY order_id), paid AS (SELECT order_id,SUM(amount) AS received
FROM payments
WHERE status='SUCCESS'
GROUP BY order_id) SELECT o.order_id,ROUND(COALESCE(l.revenue,0),2) AS booked,ROUND(COALESCE(p.received,0),2) AS received
FROM orders o
LEFT JOIN lines l ON l.order_id=o.order_id
LEFT JOIN paid p ON p.order_id=o.order_id
WHERE o.status<>'CANCELLED'
ORDER BY o.order_id;
~~~

Preaggregate lines and successful payments separately; order 101 has two of each, so direct join would multiply both.

**Expected rows (in column order):**

~~~text
101 | 190 | 190
102 | 240 | 240
104 | 270 | 270
105 | 40 | 0
~~~

### 30. Open task count for every employee

~~~sql
SELECT e.name,COUNT(t.task_id) AS open_tasks
FROM employees e
LEFT JOIN tasks t ON t.employee_id=e.employee_id AND t.status='OPEN'
GROUP BY e.employee_id,e.name
ORDER BY e.employee_id;
~~~

Filter status inside ON to keep employees with no open tasks.

**Expected rows (in column order):**

~~~text
Asha | 1
Ravi | 1
Mina | 0
Dev | 0
Noor | 0
Isha | 0
Om | 0
Kiran | 0
Lee | 0
Tara | 0
~~~

## Additional practice

Try making a top-salary tie in a temporary transaction; verify query 12 returns both. Compare NOT IN with a nullable department_id subquery. Try a repeated-key cleanup on a disposable table, previewing IDs and rolling back. Add a date range, category filter and minimum order count to the business reports without changing their grain. See [query optimization](query-optimization.md) and [locking exercises](mysql-lab.md).
