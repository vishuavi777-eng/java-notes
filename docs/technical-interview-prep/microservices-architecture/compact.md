# Microservices Architecture and Communication — Compact Interview Notes

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Request flow diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Monolith and microservices

A **monolith** is deployed as one application. It can still have clear modules. A **modular monolith** keeps business areas separate inside the code while releasing them together. It is a good choice when the work fits one deployment and the team needs to change several parts together.

A **microservice** owns a business capability and can be deployed independently when its contracts stay compatible. You can scale a busy service separately and isolate some failures. You also need to handle network calls, service failures, and data that lives in more than one place.

## How to find service boundaries

Start with business responsibilities and the rules that must work together. A **bounded context** is an area where business terms have a clear meaning. In this project, Employee Service owns an employee's profile and active status. Task Service owns task creation, assignment, and completion. Put rules that change together in the same boundary unless there is a reason to operate them separately.

Each service should control its own data. Task Service can store an employee ID and ask Employee Service about it. It can use an API or a local view built from events. A shared database server can still host separate databases. What matters is which service owns the tables and changes them.

## Synchronous and asynchronous calls

In a **synchronous** flow, the caller waits for the result. Task Service calls Employee Service to check an assignee before saving. **OpenFeign** lets a Java interface describe that HTTP call. Its client in this lab waits on the calling thread. **RestClient** lets you build a blocking HTTP call in Java code. **WebClient** supports non-blocking HTTP, while the business flow can still need its result before finishing.

In an **asynchronous** flow, the sender can hand work off and continue. A task assignment can be saved while a notification is still waiting to be sent. An **event** says what already happened, such as `TaskAssigned`. A **command** asks for an action. Decide how to handle retries, repeated messages, and results that arrive later.

## Contracts and failures

An API contract says what the caller sends, what it gets back, and what each error means. Keep changes compatible while consumers move to a new version. Contract tests can check the fields and behavior that the caller needs.

Give HTTP calls timeouts and keep the whole request within the time the client can wait. A retry can help with a temporary problem when repeating the operation is safe. Use a circuit breaker to reduce calls during an outage and a bulkhead to limit concurrent work. In the lab, a missing or inactive assignee gets 422. If Employee Service is unavailable, Task Service returns 503 to the caller and saves no task.

If Task Service saved a task but its response was lost, a retry may repeat the write. A server can store an **idempotency key** with the result so another request with the same key can get the existing result instead of creating a second task.

## Changes across services

A database transaction in one service protects that service's own writes. An employee can become inactive after Task Service checks the status. Decide whether checking at assignment time is enough, or whether the business rule needs a longer reservation or a follow-up action.

An **outbox** stores a business change and its event in the same database transaction. A publisher can send the stored event later. A consumer may receive the event more than once, so it should avoid repeating the same business effect. A **saga** coordinates several local transactions. If a later step cannot complete, a compensating action can undo an earlier business effect.

## Discovery, load balancing, and API gateway

**Service discovery** finds service instances by name. An instance can register its address with Eureka and send heartbeats. The client gets available addresses from discovery. **Load balancing** chooses one of those instances for the call. Registry data can be stale, so the caller still needs timeouts and failure handling.

An **API gateway** gives clients a common entry point. It routes a request to the right service and can apply shared rules such as authentication or a rate limit. The service still checks its own business permissions. Internal service calls can use discovery directly.

## Central configuration

**Config Server** supplies settings to services. It can read versioned config from a Git repository, and clients can choose settings by application name and environment profile. Keep secrets in the deployment's secret store.

Decide what to do if the config source is unavailable at startup. If the settings are required, startup can fail clearly. If local defaults are enough, an optional import can let the application start. After a settings change, clients need to reload the value through a restart or a configured refresh mechanism.

## Logs, metrics, and traces

**Logs** tell you what happened. A correlation ID lets you find log entries from the same request in different services. **Metrics** show trends such as request count, errors, and response time. **Traces** follow a request across services and show how long each step took. Each step is a **span**.

In the extracted project, Actuator and Micrometer provide metrics, Prometheus collects them, and Grafana shows the graphs. Zipkin helps inspect traces. Loki can collect logs in one place. For a slow task request, check the latency and errors first, then use the trace or correlation ID to find the slow step.

## Practice questions

Answer each question aloud before opening it.

??? question "1. When would you start with a modular monolith?"

    I'd start with one deployment when one team can release the application together and the business boundaries are still changing. I'd keep the modules separate in code so a part can become a service if it later needs its own deployment or scale.

    **Follow-up** — What extra failure risks come with a network boundary?

??? question "2. How would you split the Employee Task application?"

    Employee Service owns profiles and active status. Task Service owns tasks and assignments. It stores the employee ID and gets the employee information it needs through a published contract.

    **Follow-up** — When would Department deserve to be its own service?

??? question "3. When should a service call synchronously?"

    I'd call synchronously when the request has to wait for the answer. Task creation needs an assignee check. Sending a notification after the assignment can run in the background.

    **Follow-up** — What if Task Service uses an employee status view that is updated through events?

??? question "4. What happens when Employee Service goes down?"

    Task Service lets the lookup fail within its deadline, returns 503, and leaves the task unsaved. A request to list existing tasks can still work because it uses Task Service's own data.

    **Follow-up** — What happens if the employee exists but is inactive?

??? question "5. How do Eureka, a load balancer, and a gateway work together?"

    Eureka gives the caller a list of service instances. A load balancer chooses an instance. The gateway handles client-facing routes and can apply shared rules before it forwards the request.

    **Follow-up** — Why can a call fail even though Eureka returns an instance?

??? question "6. What if a POST succeeds but the client times out?"

    The server may already have created the task. If the API supports an idempotency key, the client can retry with the same key and get the existing result.

    **Follow-up** — Where would you store the idempotency key and the recorded result?

??? question "7. What if a task is saved but publishing its event fails?"

    I'd store the task and an outbox record in the same local transaction. A publisher can send the event later. The consumer should handle a repeated event without doing the same work twice.

    **Follow-up** — How is an outbox different from a saga?

??? question "8. What should happen if Config Server is down during startup?"

    It depends on the settings. If they are required, the service should fail to start with a clear error. An optional import can make sense when the local settings are enough for the service to operate safely.

    **Follow-up** — Does a commit to the config repository automatically update every running bean?

??? question "9. How would you find the cause of a slow task request?"

    I'd check the latency and error metrics to see which service has a problem. Then I'd follow the request's trace to find the slow call and use its identifiers to look up related logs.

    **Follow-up** — What does a trace tell you that a correlation ID alone does not?
