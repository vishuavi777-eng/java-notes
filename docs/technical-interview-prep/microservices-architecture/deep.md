# Microservices Architecture and Communication — Deep Preparation

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Request flow diagram](diagrams.md)

The extracted Microservices Masterclass starts by dividing an Employee Task application into business areas. The implementation adds a direct call from Task Service to Employee Service, then service discovery, an API gateway, shared configuration, and observability. Use the [two-service lab](tutorial.md) to see what changes when a business operation depends on a network call.

## 1. Monolith, modular monolith, and microservices

A **monolith** is deployed as one application. It can still have clear modules for employees, tasks, and notifications. A **modular monolith** makes those boundaries explicit in code. Teams can call other modules inside the same process and use local transactions where appropriate. It is a good starting point when the domain is changing quickly or a single team can release the application together.

A **microservice** owns a business capability and can be changed and deployed independently of other services within the agreed contracts. Teams can scale the busy parts separately and isolate some failures. In exchange, they operate more deployments and handle network latency, partial failures, and data spread across service boundaries.

| Design question | Modular monolith | Microservices |
| --- | --- | --- |
| How do we deploy? | One deployment with internal modules. | Separate deployments for services. |
| How do parts communicate? | Usually local method calls through module interfaces. | HTTP, RPC, or messages through explicit contracts. |
| What happens when one part needs more capacity? | Commonly scale the whole application or extract that workload. | Scale its deployment, while checking downstream capacity. |
| Where does consistency come from? | Local transactions can cover several changes inside one database. | Local transactions protect each service's writes. Work across services needs explicit coordination. |

Choose the architecture based on release needs, team ownership, workloads, and failure boundaries. Two services that share tables and must release every change together can still have monolith-style coupling across a network. An effective split lets each service evolve its internals while other services rely on its contracts. [Business capabilities and independent deployment](https://martinfowler.com/articles/microservices.html)

## 2. Identify business boundaries and data owners

Start with business actions and the data each action changes. Look for rules that need to stay together. A **bounded context** is an area where a business model and its terms have a clear meaning. Employee Service can define who an employee is and whether their profile is active. Task Service can define task state, assignment, and completion. A bounded context helps find a boundary. A team can begin with it as a module and split it into a service when independent operation becomes useful.

| Capability | What it owns | What it uses from outside |
| --- | --- | --- |
| Employee Service | Employee profile, department membership, and active status. | A task is outside its profile model. |
| Task Service | Task title, status, and assignment. | Stores an employee ID and checks eligibility through an API or a local view fed by events. |
| Notification work | Delivery attempts, status, and retry rules if operated as its own service. | Receives task information through an event or command. |
| Reporting | Report queries and data prepared for those queries. | Reads service APIs or uses a reporting view built from data supplied by the owners. |

Start by keeping closely related employee and department rules together. Consider a separate department service if it becomes a distinct capability with its own team, rules, and release needs. Avoid splitting every table or technical layer into a service. Look at how often two parts change together and whether a complete business action would need many calls between them. [Domain models and bounded contexts](https://martinfowler.com/bliki/BoundedContext.html) · [Microservice data ownership](https://martinfowler.com/articles/microservices.html)

**Database per service** means each service controls its own data and schema changes. Two services can use the same database server with separate logical databases and permissions. Task Service owns its task rows. It stores `employeeId` as a reference to another service without depending on that service's internal tables or a cross-service foreign key.

To show employee names next to tasks, a caller can combine responses from both services. If the UI shows many tasks, use a batch API or a local read view for names so one page does not trigger a remote call per row. A local read view can be behind the source, so decide what staleness the feature can accept.

## 3. Choose synchronous or asynchronous communication

In a **synchronous** call, the caller waits for the result before continuing. In the lab, Task Service calls Employee Service and waits to learn if an assignee is active. HTTP with Spring Cloud OpenFeign, RestClient, or WebClient can serve synchronous business flows. OpenFeign exposes the HTTP contract as an annotated Java interface. When you invoke its blocking client, Task Service keeps the calling thread occupied while it waits. A non-blocking client can change how a thread waits while the business flow still depends on the answer. [OpenFeign declarations](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html) · [Spring REST clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html)

In an **asynchronous** flow, the sender can hand work to a broker and continue. A **command** asks someone to do work, such as `SendTaskNotification`. An **event** describes a fact that has already happened, such as `TaskAssigned`. Notification work can happen after the task is saved. The user can receive a created task while that delivery is still pending. The application needs a way to observe and retry the background work.

Ask whether the caller needs current information to finish a request. For assignment, a recent local projection of employee status may be enough if the product accepts the delay. When the rule requires a current answer, use a direct check or design an explicit validation workflow. When the result can arrive later, use an asynchronous job or an event. If two systems change independently, define how late, duplicate, or out-of-order events are handled.

## 4. Contracts, timeouts, and failure

### Agree on the contract

Task Service only needs the employee ID and active status. A small response DTO makes that dependency clear. Define the endpoint, fields, status codes, and what each error means. The lab maps Employee Service's 404 to Task Service's 422 so the caller can understand that the proposed assignee is invalid. A connection failure gives 503 and saves no task. The same task listing remains available because it reads Task Service's own data.

Make compatible changes wherever possible. Adding an optional field can work with consumers that ignore fields they do not use. Removing a field or changing its meaning can require a version or a migration period. Contract tests check what consumers actually rely on. A few real integration tests still help verify JSON, configuration, and the HTTP connection. [Spring Cloud Contract](https://docs.spring.io/spring-cloud-contract/reference/) · [MVC and REST notes](../spring-mvc-rest/deep.md)

### Treat a remote call as a failure boundary

Set connect and read timeouts for the client, and plan the total time the caller can wait. A slow dependency can keep Task Service threads and connections busy. A circuit breaker can reduce repeat calls during an outage, a bulkhead can cap concurrent dependency work, and a retry can help on a short-lived failure if another attempt fits the budget. Watch for retries in more than one layer because each layer can multiply downstream attempts. Keep important validation failures visible to the caller. A cached value can be a fallback when the feature can accept stale data. [Resilience4j deep notes](../resilience4j/deep.md) · [Feign timeout handling](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)

There are two different places a task request can fail. If the employee check fails before the write, Task Service can stop without saving. If Task Service saves the task and the response gets lost, the client may retry an operation that already succeeded. For a POST clients need to retry safely, store an **idempotency key** with the created task or the recorded outcome in the same local transaction. Scope the key to the caller and operation, and handle two requests with the same key arriving together. A retry can then return the existing outcome. [HTTP method semantics](https://www.rfc-editor.org/rfc/rfc9110)

### Keep cross-service changes consistent

An HTTP status check is true at the time it was made. An employee can become inactive after the check and before the task write. Decide what the business expects. If assignment at the time of the check is sufficient, handle later deactivation through a review or reassignment flow. A stricter rule may need a reservation or a different service boundary. A database transaction in Task Service cannot automatically lock Employee Service's database row.

When saving an assignment must lead to a `TaskAssigned` event, an **outbox** stores the task and its event record in one local transaction. A separate publisher sends the stored event. It may repeat a send, so the consumer should handle duplicate event IDs without performing the same business action twice. For a business operation that spans several service writes, a **saga** coordinates local transactions and any compensating actions. A coordinator can drive the steps, or services can react to events. A compensating action can be a business operation such as releasing a reservation, with its own retries and failure handling. [Transactional outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html) · [Saga pattern](https://microservices.io/patterns/data/saga.html)

## 5. Discovery, load balancing, and the API gateway

**Service discovery** answers where available service instances are. With Eureka, service instances register their service name and address, and send heartbeats. A discovery client can fetch instance information and refresh it over time. The view can be stale for a short period, so a caller still needs to handle unreachable instances.

**Load balancing** chooses an instance for a call. With Spring Cloud OpenFeign, configure the client with a service name and Spring Cloud LoadBalancer to select an instance when discovery is available. A configured URL, like the one in the lab, goes directly to that address. An environment that already provides service discovery through DNS can use that mechanism. Eureka and a client-side load balancer illustrate the roles in the extracted project. [Eureka service discovery](https://docs.spring.io/spring-cloud-netflix/reference/spring-cloud-netflix.html) · [Spring Cloud LoadBalancer](https://docs.spring.io/spring-cloud-commons/reference/spring-cloud-commons/loadbalancer.html) · [OpenFeign URL options](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)

An **API gateway** is a client-facing entry point. A route matches a request, for example `/tasks/**`, and sends it to Task Service. Filters can check credentials, add context, or apply a client quota. The service still owns business rules and record-level access. An internal call from Task Service to Employee Service can use discovery directly. Think about whether routing internal traffic through the public gateway adds useful policy or just another network dependency. [Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/reference/) · [Spring Security chapter](../spring-security-jwt/deep.md)

## 6. Central configuration

Services in different environments can use the same app code with different settings. **Config Server** serves externalized properties to clients. With a Git-backed configuration repository, teams can version those settings. A Config Client can use its application name and active profile to choose which settings to load. Keep credentials in a secret store or a supported deployment secret mechanism.

A typical client uses `spring.config.import=configserver:http://config-host:8888` when configuration is required. An `optional:` import lets the application start when the server cannot be reached, using other available settings. Choose that behavior based on whether the defaults are safe. Changing a value in Git and applying it at runtime are separate steps. Restart clients to load it again, or configure and test how live refresh applies to the beans that need it. [Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/) · [Config Client import behavior](https://docs.spring.io/spring-cloud-config/reference/client.html)

## 7. Logs, metrics, and traces

| Signal | What it answers | Example from this project |
| --- | --- | --- |
| Logs | What happened in a service for a particular operation? | Search Task Service and Employee Service logs by the same correlation ID. |
| Metrics | How often does a condition happen and how does it change? | Compare task request rate, 503 responses, and Employee Service latency. |
| Traces | Where did a request go and which operation took time? | Follow a trace across the gateway, Task Service, and the employee lookup. |

A **correlation ID** helps find related logs. A **trace** also records linked operations called **spans**. Many spans share a trace ID and each span has its own ID. Propagate the trace context across HTTP or messaging boundaries, such as with the `traceparent` header for HTTP. The lab passes a correlation ID from one service to another. In the full project, Micrometer Tracing can create spans and send them to a trace backend such as Zipkin. [Spring Boot observability](https://docs.spring.io/spring-boot/reference/actuator/observability.html) · [Spring Boot tracing](https://docs.spring.io/spring-boot/reference/actuator/tracing.html) · [W3C Trace Context](https://www.w3.org/TR/trace-context/)

Actuator and Micrometer can expose application metrics. Prometheus scrapes metrics from the configured endpoint. Grafana can show their trends. Loki centralizes logs so operators can search them across instances. For a slow request, look at latency and error trends first, then find a slow trace and follow its logs. Use labels such as service, route template, and response status for metrics. Keep high-cardinality values such as employee IDs in logs or traces where appropriate. [Prometheus overview](https://prometheus.io/docs/introduction/overview/) · [Grafana Loki](https://grafana.com/docs/loki/latest/)

## 8. Explain the project aloud

> Employee Service owns employee status, and Task Service owns tasks. Task Service uses Feign to check that the assignee is active before saving. In the full project, it can find an employee instance by service name through Eureka and the load balancer. Clients reach the APIs through a gateway. If Employee Service is unavailable, Task Service returns an explicit error before saving and can still list existing tasks. I use a correlation ID or trace to follow the call across services.
