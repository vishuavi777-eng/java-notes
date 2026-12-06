# Backend System Design Roadmap

## Interview notes and labs

| Topic | Deep preparation | Compact review | Visual revision |
| --- | --- | --- | --- |
| Microservices | [Theory](../technical-interview-prep/microservices-architecture/deep.md) · [Lab](../technical-interview-prep/microservices-architecture/tutorial.md) | [Notes](../technical-interview-prep/microservices-architecture/compact.md) | [Diagram](../technical-interview-prep/microservices-architecture/diagrams.md) |
| Redis and caching | [Theory](../technical-interview-prep/redis-caching/deep.md) · [Lab](../technical-interview-prep/redis-caching/tutorial.md) | [Notes](../technical-interview-prep/redis-caching/compact.md) | [Diagram](../technical-interview-prep/redis-caching/diagrams.md) |
| RabbitMQ and Kafka | [Theory](../technical-interview-prep/rabbitmq-kafka/deep.md) · [Lab](../technical-interview-prep/rabbitmq-kafka/tutorial.md) | [Notes](../technical-interview-prep/rabbitmq-kafka/compact.md) | [Diagram](../technical-interview-prep/rabbitmq-kafka/diagrams.md) |
| Resilience4j | [Deep notes](../technical-interview-prep/resilience4j/deep.md) | [Notes](../technical-interview-prep/resilience4j/compact.md) | [Diagrams](../technical-interview-prep/resilience4j/diagrams.md) |

## Definition

Backend system design means planning how APIs, databases, services, caching, queues, security, and deployment work together to solve a business problem.

## Why It Matters

For experienced developers, interviews often go beyond coding. Interviewers want to know how you design systems that are reliable, scalable, maintainable, and easy to debug.

## Core Example

```text
Client -> REST API -> Service Layer -> Database
```

For larger systems, we may add cache, queue, load balancer, monitoring, and background workers.

## Common Traps

- Jumping directly to microservices.
- Not explaining requirements first.
- Ignoring database design.
- Ignoring failure handling.
- Adding cache or queue without explaining why.
- Not connecting design choices to real business needs.

## Interview Answer

Backend system design starts with understanding requirements, users, data, APIs, and traffic. Then we design the main components like API layer, business logic, database, cache, queues, authentication, logging, and monitoring. The goal is not to add every technology, but to choose the right design for the problem.

## Quick Revision

- Start with requirements.
- Identify main users and workflows.
- Design APIs and database.
- Add cache only when needed.
- Use queues for background or async work.
- Plan for failures, logs, and monitoring.

## Deep Dive

### Study Order

1. Client-server architecture
2. Monolith vs microservices
3. Scalability basics
4. Load balancing
5. Caching
6. Database scaling
7. Async processing and queues
8. Rate limiting
9. File upload design
10. Notification system design
11. Employee Task system design

### How to Answer System Design Questions

Use this simple order:

```text
Requirements -> APIs -> Database -> Main flow -> Scaling -> Failure handling -> Monitoring
```

### Common Interview Questions

- How do you design a backend system?
- Monolith vs microservices?
- How do you scale an API?
- Where would you use cache?
- Why use queues?


## HLD and LLD learning path

Start with [HLD vs LLD](hld-vs-lld.md), [requirements and capacity](requirements-capacity.md), [distributed design trade-offs](distributed-design-tradeoffs.md), and [LLD method](lld-method.md). Then study the [Employee Task HLD](employee-task-system-design.md) and [LLD](employee-task-lld.md), [URL shortener HLD](url-shortener-design.md), [Parking lot LLD](parking-lot-lld.md) and [rate limiter LLD](rate-limiter-lld.md). Connect design to [SOLID](../solid-principles/index.md) and [patterns](../design-patterns/index.md).
