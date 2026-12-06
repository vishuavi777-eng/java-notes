-- Run once in a NEW, empty, disposable MySQL database with InnoDB as default.
-- This common SQL subset also permits the lightweight SQLite query checks.
CREATE TABLE departments (department_id INT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE);
CREATE TABLE employees (
 employee_id INT PRIMARY KEY, department_id INT, manager_id INT,
 name VARCHAR(80) NOT NULL, email VARCHAR(120) NOT NULL UNIQUE,
 salary DECIMAL(10,2) NOT NULL CHECK (salary >= 0), hired_on DATE NOT NULL,
 active BOOLEAN NOT NULL CHECK (active IN (0,1)),
 FOREIGN KEY (department_id) REFERENCES departments(department_id),
 FOREIGN KEY (manager_id) REFERENCES employees(employee_id)
);
CREATE INDEX ix_employee_dept_salary ON employees(department_id,salary,employee_id);
CREATE INDEX ix_employee_hired ON employees(hired_on,employee_id);
CREATE TABLE customers (customer_id INT PRIMARY KEY, name VARCHAR(80) NOT NULL);
CREATE TABLE products (product_id INT PRIMARY KEY, name VARCHAR(80) NOT NULL,
 category VARCHAR(40) NOT NULL, stock_quantity INT NOT NULL CHECK(stock_quantity >= 0),
 active BOOLEAN NOT NULL CHECK(active IN (0,1)));
CREATE TABLE orders (order_id INT PRIMARY KEY, customer_id INT NOT NULL,
 sales_employee_id INT NOT NULL, order_date DATE NOT NULL,
 status VARCHAR(20) NOT NULL CHECK(status IN ('PAID','CANCELLED','OPEN')),
 FOREIGN KEY(customer_id) REFERENCES customers(customer_id),
 FOREIGN KEY(sales_employee_id) REFERENCES employees(employee_id));
CREATE INDEX ix_orders_date ON orders(order_date,order_id);
CREATE TABLE order_items (order_item_id INT PRIMARY KEY, order_id INT NOT NULL,
 product_id INT NOT NULL, quantity INT NOT NULL CHECK(quantity > 0),
 unit_price DECIMAL(10,2) NOT NULL CHECK(unit_price >= 0),
 discount_percent DECIMAL(5,2) NOT NULL CHECK(discount_percent BETWEEN 0 AND 100),
 FOREIGN KEY(order_id) REFERENCES orders(order_id), FOREIGN KEY(product_id) REFERENCES products(product_id));
CREATE TABLE payments (payment_id INT PRIMARY KEY, order_id INT NOT NULL,
 amount DECIMAL(10,2) NOT NULL CHECK(amount >= 0), status VARCHAR(20) NOT NULL,
 FOREIGN KEY(order_id) REFERENCES orders(order_id));
CREATE TABLE tasks (task_id INT PRIMARY KEY, employee_id INT, title VARCHAR(120) NOT NULL,
 status VARCHAR(20) NOT NULL, created_at DATETIME NOT NULL,
 FOREIGN KEY(employee_id) REFERENCES employees(employee_id));
CREATE INDEX ix_task_status_created ON tasks(status,created_at,task_id);
INSERT INTO departments VALUES (10,'Engineering'),(20,'Operations'),(30,'Support');
INSERT INTO employees VALUES
 (1,10,NULL,'Asha','asha@example.test',120000,'2022-01-10',1),
 (5,20,NULL,'Noor','noor@example.test',110000,'2022-03-10',1);
INSERT INTO employees VALUES
 (2,10,1,'Ravi','ravi@example.test',100000,'2023-02-01',1),
 (3,10,1,'Mina','mina@example.test',100000,'2023-06-10',1),
 (6,20,5,'Isha','isha@example.test',90000,'2023-05-08',1),
 (7,20,5,'Om','om@example.test',70000,'2024-05-03',0);
INSERT INTO employees VALUES
 (4,10,2,'Dev','dev@example.test',80000,'2024-01-15',1),
 (8,20,6,'Kiran','kiran@example.test',85000,'2024-06-01',1),
 (9,NULL,NULL,'Lee','lee@example.test',60000,'2024-06-01',1),
 (10,20,5,'Tara','tara@example.test',130000,'2024-07-01',1);
INSERT INTO customers VALUES (1,'Acme'),(2,'Beta'),(3,'Cedar'),(4,'Delta');
INSERT INTO products VALUES (1,'Mouse','Hardware',0,1),(2,'Keyboard','Hardware',4,1),(3,'Desk','Furniture',12,1),(4,'Cable','Hardware',30,1),(5,'Old monitor','Hardware',2,0);
INSERT INTO orders VALUES (101,1,1,'2024-01-05','PAID'),(102,1,2,'2024-02-07','PAID'),(103,2,1,'2024-02-10','CANCELLED'),(104,2,5,'2024-02-11','PAID'),(105,3,5,'2024-03-05','OPEN');
INSERT INTO order_items VALUES (1,101,1,2,50,10),(2,101,2,1,100,0),(3,102,3,1,300,20),(4,103,3,2,300,0),(5,104,2,3,100,10),(6,105,4,2,20,0);
INSERT INTO payments VALUES (1,101,100,'SUCCESS'),(2,101,90,'SUCCESS'),(3,102,240,'SUCCESS'),(4,104,270,'SUCCESS'),(5,105,40,'PENDING');
INSERT INTO tasks VALUES (1,1,'Review','OPEN','2024-01-01 10:00:00'),(2,2,'Call','OPEN','2024-01-01 10:00:00'),(3,NULL,'Assign','OPEN','2024-01-02 10:00:00'),(4,1,'Follow up','DONE','2024-01-03 10:00:00');
