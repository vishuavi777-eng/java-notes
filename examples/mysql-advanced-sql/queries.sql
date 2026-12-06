-- 01 | Active employees earning at least 100000
SELECT employee_id,name,salary FROM employees WHERE active=1 AND salary>=100000 ORDER BY salary DESC,employee_id;
-- 02 | Half-open year range
SELECT employee_id,name FROM employees WHERE hired_on >= '2024-01-01' AND hired_on < '2025-01-01' ORDER BY hired_on,employee_id;
-- 03 | Employee counts including empty departments
SELECT d.name,COUNT(e.employee_id) AS total,SUM(CASE WHEN e.active=1 THEN 1 ELSE 0 END) AS active_count FROM departments d LEFT JOIN employees e ON e.department_id=d.department_id GROUP BY d.department_id,d.name ORDER BY d.department_id;
-- 04 | Departments with at least four employees
SELECT d.name,COUNT(e.employee_id) AS total FROM departments d JOIN employees e ON e.department_id=d.department_id GROUP BY d.department_id,d.name HAVING COUNT(e.employee_id)>=4 ORDER BY total DESC,d.department_id;
-- 05 | Unassigned employees
SELECT employee_id,name FROM employees WHERE department_id IS NULL ORDER BY employee_id;
-- 06 | Empty departments using anti-join
SELECT d.name FROM departments d WHERE NOT EXISTS (SELECT 1 FROM employees e WHERE e.department_id=d.department_id) ORDER BY d.department_id;
-- 07 | Direct manager (including roots)
SELECT e.name,m.name AS manager FROM employees e LEFT JOIN employees m ON m.employee_id=e.manager_id ORDER BY e.employee_id;
-- 08 | Employees earning more than their manager
SELECT e.name,m.name AS manager FROM employees e JOIN employees m ON m.employee_id=e.manager_id WHERE e.salary>m.salary ORDER BY e.employee_id;
-- 09 | Pairs of colleagues sharing a manager
SELECT a.name,b.name FROM employees a JOIN employees b ON a.manager_id=b.manager_id AND a.employee_id<b.employee_id ORDER BY a.employee_id,b.employee_id;
-- 10 | Empty departments and unassigned employees (full outer emulation)
SELECT d.department_id AS department_id,e.employee_id AS employee_id FROM departments d LEFT JOIN employees e ON e.department_id=d.department_id UNION ALL SELECT d.department_id,e.employee_id FROM employees e LEFT JOIN departments d ON d.department_id=e.department_id WHERE d.department_id IS NULL ORDER BY department_id,employee_id;
-- 11 | Second-highest distinct salary
SELECT MAX(salary) AS second_salary FROM employees WHERE salary < (SELECT MAX(salary) FROM employees);
-- 12 | Top earners per assigned department, preserving ties
SELECT e.department_id,e.name,e.salary FROM employees e WHERE e.salary=(SELECT MAX(x.salary) FROM employees x WHERE x.department_id=e.department_id) ORDER BY e.department_id,e.employee_id;
-- 13 | Above department average
SELECT e.name,e.salary FROM employees e WHERE e.salary>(SELECT AVG(x.salary) FROM employees x WHERE x.department_id=e.department_id) ORDER BY e.employee_id;
-- 14 | Duplicate salaries
SELECT salary,COUNT(*) AS occurrences FROM employees GROUP BY salary HAVING COUNT(*)>1 ORDER BY salary;
-- 15 | Every employee with a duplicate salary
SELECT name,salary FROM employees WHERE salary IN (SELECT salary FROM employees GROUP BY salary HAVING COUNT(*)>1) ORDER BY employee_id;
-- 16 | Second distinct salary per department with ties
WITH ranked AS (SELECT employee_id,department_id,name,salary,DENSE_RANK() OVER(PARTITION BY department_id ORDER BY salary DESC) AS r FROM employees WHERE department_id IS NOT NULL) SELECT department_id,name,salary FROM ranked WHERE r=2 ORDER BY department_id,employee_id;
-- 17 | Exactly two highest-paid employees per department where possible
WITH ranked AS (SELECT employee_id,department_id,name,salary,ROW_NUMBER() OVER(PARTITION BY department_id ORDER BY salary DESC,employee_id) AS r FROM employees WHERE department_id IS NOT NULL) SELECT department_id,name,salary FROM ranked WHERE r<=2 ORDER BY department_id,r;
-- 18 | Rank differences with ties
SELECT name,salary,ROW_NUMBER() OVER(ORDER BY salary DESC,employee_id) AS rn,RANK() OVER(ORDER BY salary DESC) AS competition_rank,DENSE_RANK() OVER(ORDER BY salary DESC) AS distinct_rank FROM employees WHERE department_id=10 ORDER BY rn;
-- 19 | Running payroll by hire date
SELECT name,salary,SUM(salary) OVER(PARTITION BY department_id ORDER BY hired_on,employee_id ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS running_payroll FROM employees WHERE department_id=10 ORDER BY hired_on,employee_id;
-- 20 | Previous salary by hire order
SELECT name,salary,LAG(salary) OVER(ORDER BY hired_on,employee_id) AS previous_salary FROM employees WHERE department_id=10 ORDER BY hired_on,employee_id;
-- 21 | Reporting hierarchy rooted at Asha (bounded; lab is acyclic)
WITH RECURSIVE team AS (SELECT employee_id,name,0 AS depth FROM employees WHERE employee_id=1 UNION ALL SELECT e.employee_id,e.name,t.depth+1 FROM employees e JOIN team t ON e.manager_id=t.employee_id WHERE t.depth<20) SELECT name,depth FROM team ORDER BY depth,employee_id;
-- 22 | Keyset page after Mina (salary descending, ID descending)
SELECT employee_id,name,salary FROM employees WHERE department_id=10 AND (salary<100000 OR (salary=100000 AND employee_id<3)) ORDER BY salary DESC,employee_id DESC LIMIT 2;
-- 23 | Customers with no orders
SELECT c.name FROM customers c WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id=c.customer_id) ORDER BY c.customer_id;
-- 24 | Monthly non-cancelled booked revenue, order count and average order value
WITH per_order AS (SELECT o.order_id,o.order_date,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue FROM orders o JOIN order_items i ON i.order_id=o.order_id WHERE o.status<>'CANCELLED' GROUP BY o.order_id,o.order_date) SELECT SUBSTR(order_date,1,7) AS month_key,COUNT(*) AS orders,ROUND(SUM(revenue),2) AS revenue,ROUND(AVG(revenue),2) AS avg_order_value FROM per_order GROUP BY SUBSTR(order_date,1,7) ORDER BY month_key;
-- 25 | Top products by booked revenue (non-cancelled orders)
SELECT p.name,SUM(i.quantity) AS units,ROUND(SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)),2) AS revenue FROM order_items i JOIN orders o ON o.order_id=i.order_id JOIN products p ON p.product_id=i.product_id WHERE o.status<>'CANCELLED' GROUP BY p.product_id,p.name ORDER BY revenue DESC,p.product_id LIMIT 5;
-- 26 | Customer lifetime booked value, including zero-order customers
WITH per_order AS (SELECT o.customer_id,o.order_id,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue FROM orders o JOIN order_items i ON i.order_id=o.order_id WHERE o.status<>'CANCELLED' GROUP BY o.customer_id,o.order_id) SELECT c.name,COUNT(p.order_id) AS total_orders,ROUND(COALESCE(SUM(p.revenue),0),2) AS revenue FROM customers c LEFT JOIN per_order p ON p.customer_id=c.customer_id GROUP BY c.customer_id,c.name ORDER BY revenue DESC,c.customer_id;
-- 27 | Sales employees ranked by booked revenue
WITH totals AS (SELECT o.sales_employee_id,COUNT(DISTINCT o.order_id) AS total_orders,SUM(i.quantity*i.unit_price*(1-i.discount_percent/100.0)) AS revenue FROM orders o JOIN order_items i ON i.order_id=o.order_id WHERE o.status<>'CANCELLED' GROUP BY o.sales_employee_id) SELECT e.name,t.total_orders,ROUND(t.revenue,2) AS revenue,DENSE_RANK() OVER(ORDER BY t.revenue DESC) AS sales_rank FROM totals t JOIN employees e ON e.employee_id=t.sales_employee_id ORDER BY sales_rank,e.employee_id;
-- 28 | Inventory labels for active products
SELECT name,stock_quantity,CASE WHEN stock_quantity=0 THEN 'OUT OF STOCK' WHEN stock_quantity<=5 THEN 'CRITICAL' WHEN stock_quantity<20 THEN 'LOW STOCK' ELSE 'IN STOCK' END AS inventory_status FROM products WHERE active=1 ORDER BY stock_quantity,product_id;
-- 29 | Order revenue versus successful payments, avoiding fan-out
WITH lines AS (SELECT order_id,SUM(quantity*unit_price*(1-discount_percent/100.0)) AS revenue FROM order_items GROUP BY order_id), paid AS (SELECT order_id,SUM(amount) AS received FROM payments WHERE status='SUCCESS' GROUP BY order_id) SELECT o.order_id,ROUND(COALESCE(l.revenue,0),2) AS booked,ROUND(COALESCE(p.received,0),2) AS received FROM orders o LEFT JOIN lines l ON l.order_id=o.order_id LEFT JOIN paid p ON p.order_id=o.order_id WHERE o.status<>'CANCELLED' ORDER BY o.order_id;
-- 30 | Open task count for every employee
SELECT e.name,COUNT(t.task_id) AS open_tasks FROM employees e LEFT JOIN tasks t ON t.employee_id=e.employee_id AND t.status='OPEN' GROUP BY e.employee_id,e.name ORDER BY e.employee_id;
