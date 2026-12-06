CREATE TABLE employees (
    id BIGINT PRIMARY KEY,
    department VARCHAR(100) NOT NULL
);
INSERT INTO employees (id, department) VALUES (1, 'Engineering'), (2, 'Operations');
