# Employee Task Database Design

One employee may have many tasks; an unassigned task has NULL employee_id. One task can have many immutable history entries. Roles are many-to-many. Keep ownership clear between Employee and Task services; an FK can enforce relationships only within a database/schema boundary the design intentionally shares.

![Employee/task database relationships](../assets/diagrams/mysql-employee-erd.svg)

## Relational schema (single database example)

~~~sql
CREATE TABLE employee (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(100) NOT NULL,
 email VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB;
CREATE TABLE task (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 employee_id BIGINT NULL,
 title VARCHAR(255) NOT NULL,
 status VARCHAR(20) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 version BIGINT NOT NULL DEFAULT 0,
 FOREIGN KEY(employee_id) REFERENCES employee(id),
 INDEX ix_task_employee_status_date(employee_id,status,created_at,id)
) ENGINE=InnoDB;
CREATE TABLE task_history (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 task_id BIGINT NOT NULL,
 old_status VARCHAR(20) NULL,
 new_status VARCHAR(20) NOT NULL,
 changed_by BIGINT NOT NULL,
 changed_at DATETIME(6) NOT NULL,
 FOREIGN KEY(task_id) REFERENCES task(id),
 INDEX ix_history_task_date(task_id,changed_at,id)
) ENGINE=InnoDB;
~~~

Use status constraints, UTC timestamp convention, lifecycle rules and RBAC per product. Tables for calls hold call-specific details referencing a task; roles and employee_roles bridge protect duplicate grants. Actor IDs in history need a retention strategy; avoid cascading away audit records accidentally. Consider scope/tenant in unique keys, predicates and indexes if multi-tenant.

## Assignment race

~~~sql
START TRANSACTION;
UPDATE task SET employee_id=2,status='ASSIGNED',version=version+1
WHERE id=10 AND employee_id IS NULL AND status='OPEN' AND version=0;
-- Only if affected rows = 1:
INSERT INTO task_history(task_id,old_status,new_status,changed_by,changed_at)
VALUES (10,'OPEN','ASSIGNED',5,UTC_TIMESTAMP(6));
COMMIT;
~~~

Application must branch: if UPDATE affected zero rows, rollback and return a conflict; do not insert history. Version protects against stale modifications, conditional state protects the invariant. Both writes share the transaction. For an actual database-per-service design, Task references an external Employee ID and the system validates through contracts/events; use outbox and reconciliation rather than relying on cross-service FKs or remote calls within locks.

**Interview answer:** I model normalized ownership and history, choose composite indexes for assignment/list APIs, enforce uniqueness and use a conditional update plus history transaction to avoid lost updates.

[Normalization](normalization.md) · [Pagination](pagination-queries.md) · [Employee Task API](../rest-api/employee-task-api-design.md) · [System design](../backend-system-design/employee-task-system-design.md)
