# Employee Task / Call Allocation System Design

## Definition

Employee Task / Call Allocation System design explains how to build a backend system for managing employees, tasks, calls, assignment, and status tracking.

## Why It Matters

This is your practical Spring Boot project. You can use it to explain backend design in interviews.

## Core Example

```text
Admin -> API -> Task Service -> MySQL -> Notification Queue -> Worker
```

## Common Traps

- Explaining only CRUD APIs.
- Not explaining assignment rules.
- Not tracking history.
- Not handling duplicate assignment.
- Not thinking about reports, logs, and notifications.
- Not explaining security roles.

## Interview Answer

The Employee Task / Call Allocation System can be designed as a Spring Boot backend with REST APIs, MySQL database, layered architecture, and role-based access. Admin can create employees, create tasks or calls, assign them to employees, and track status. The service layer handles assignment rules, validation, and business logic. MySQL stores employees, tasks, calls, and history. Notifications can be processed asynchronously using a queue.

## Quick Revision

- Main users: admin, manager, employee.
- Main modules: employees, tasks, calls, reports, notifications.
- Use REST APIs.
- Use MySQL for data.
- Use service layer for assignment rules.
- Use queue for notification.
- Use role-based security.

## Deep Dive

### Main Requirements

- Admin can manage employees.
- Admin can create tasks and call records.
- Admin or manager can assign work.
- Employee can view assigned work.
- Employee can update task status.
- System tracks assignment and status history.
- Dashboard shows pending, open, completed, and delayed tasks.

### High-Level Architecture

```text
Web Admin / Mobile App
        |
        v
Spring Boot REST API
        |
        v
Service Layer
        |
        +--> MySQL
        |
        +--> Notification Queue
                 |
                 v
          Notification Worker
```

### Important Tables

```text
employees
tasks
calls
task_history
roles
employee_roles
notifications
```

### Important APIs

```text
POST   /api/employees
GET    /api/employees
POST   /api/tasks
PATCH  /api/tasks/{id}/assign
PATCH  /api/tasks/{id}/status
GET    /api/tasks?status=OPEN&page=0&size=20
GET    /api/reports/task-summary
```

### Scaling Plan

Start with modular monolith:

```text
employee module
task module
call allocation module
notification module
report module
```

If traffic grows:

- Add indexes for task queries.
- Add caching for dashboard summary.
- Add queue for notifications.
- Add more Spring Boot instances behind load balancer.
- Add read replica for reporting if needed.

### Failure Handling

- If employee does not exist, return `404`.
- If task is already completed, prevent reassignment.
- If notification fails, retry in background.
- If database query is slow, check indexes and pagination.
- If API fails, log request ID and business ID.

### Common Interview Questions

- Explain your Employee Task project design.
- What tables are needed?
- How do you assign tasks?
- How do you avoid duplicate assignment?
- How do you scale this system?
- Where would you use queue or cache?

### Related Interview Topics

- [Spring Boot Project Explanation](../spring/interview-system-design/employee-task-project-explanation.md)
- [Employee Task API Design](../rest-api/employee-task-api-design.md)
- [Employee Task Database Design](../sql-mysql/employee-task-database-design.md)
- [Layered Architecture Review](../spring/interview-system-design/layered-architecture-review.md)
- [Request Flow](../spring/interview-system-design/request-flow.md)
- [Caching](caching.md)
- [Async Processing and Queues](async-processing-queues.md)
- [Database Scaling](database-scaling.md)
- [Notification System Design](notification-system-design.md)
- [Production Readiness](../spring/production/index.md)

## Senior-level architecture and consistency

![Employee Task HLD](../assets/diagrams/hld-employee-task.svg)

State assumptions: a manager assigns tasks; employees update their own assigned work; dashboard can be eventually consistent; task assignment and capacity must be correct. Use a modular monolith first with explicit Employee, Task, Call Allocation, Reporting and Notification responsibilities. A task row references employee ID, has status and version, and history records who performed each transition. Use indexes matching owner/status/created_at queries and cursor pagination for growing history; enforce authorization in each use case rather than trusting a role header.

Assignment transaction validates task OPEN/version, reserves active employee capacity with conditional update, writes task assignment/history and outbox, then commits. Duplicate HTTP mutation keys scoped by caller and fingerprint are stored in the same transaction. A stale request gets 409 and current version, not silent overwrite. Outbox relay sends notification asynchronously; consumer dedup marker and effect commit together. Provider delivery is a separate external boundary.

For reads, dashboard aggregates are cache candidates with explicit TTL and post-commit invalidation; current authorization and task mutation read authoritative state. Scale by measuring peak rates, pool saturation and slow queries; add stateless replicas before splitting data ownership. If separating Employee and Task into services, do not share writes or DB transactions: employ a reservation workflow or saga. Monitor p95 latency, assignment conflict rate, outbox pending age, worker failures and stale dashboard age.

See [requirements estimates](requirements-capacity.md), [LLD and code](employee-task-lld.md), [delivery guarantees](../messaging/delivery-guarantees.md), [production caching](../redis-caching/index.md).
