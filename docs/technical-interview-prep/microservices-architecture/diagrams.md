# Microservices Architecture and Communication — Visual Revision

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Follow a task assignment across two services

![The client posts a task to Task Service. Task Service asks Employee Service for the assignee's status using Feign. Task Service saves and returns 201 for an active employee. It returns 422 for a missing or inactive employee and 503 when Employee Service is unavailable.](../../assets/diagrams/microservices-task-assignment.svg)

Task Service owns the write. Employee Service answers the status check using its own data. In the full project, a gateway can receive the client's request and discovery can supply the address of an Employee Service instance. The lab uses a direct URL so you can follow the two service logs with one correlation ID. [Run the failure cases](tutorial.md#5-check-unavailable-and-invalid-assignees)

**Recall check.** Which service saves the task? Why can Task Service still list existing tasks during the lookup outage? If it saves but the client never receives the response, how would you make a retry safe?
