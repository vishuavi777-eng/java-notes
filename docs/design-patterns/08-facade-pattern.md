# Facade Pattern

## Definition

Provides a simplified higher-level interface over several cooperating subsystems.

## Why It Matters

Reduce complexity at a boundary while keeping subsystem responsibilities distinct.

## Core Example

~~~java
interface TaskWriter { long create(String title); }
interface TaskQuery { String detail(long id); }
final class TaskFacade {
    private final TaskWriter writer;
    private final TaskQuery query;
    TaskFacade(TaskWriter writer, TaskQuery query) {
        this.writer = writer; this.query = query;
    }
    long create(String title) { return writer.create(title); }
    String detail(long id) { return query.detail(id); }
}
~~~

## Common Traps

- A facade need not prevent direct subsystem access where appropriate.
- It must not become a God object containing all domain rules.
- A facade does not make remote calls atomic.

## Interview Answer

Facade offers a simpler API over a subsystem. I keep orchestration at the application boundary and leave business rules in the owning domain components.

## Quick Revision

- Higher-level boundary.
- Delegate to cohesive subsystems.
- Avoid God service.

## Deep Dive

### Facade vs Adapter vs API Gateway

Facade simplifies a collection of services. Adapter translates incompatible interfaces. API Gateway is a deployment/network boundary and can have facade-like routing, but it is not the object-level GoF pattern itself. A task application service can coordinate validation, repository and outbox, while transactional boundaries are explicit. See [LLD](../backend-system-design/lld-method.md).
