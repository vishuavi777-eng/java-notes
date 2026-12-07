# Design Patterns and SOLID Quick Revision

## SOLID

| Principle | Spoken answer |
| --- | --- |
| SRP | One coherent reason to change; split business rules, storage and delivery by responsibility. |
| OCP | Isolate actual variation behind extension points; not a ban on modifications. |
| LSP | Implementations honor behavioral contracts, including errors and invariants. |
| ISP | Clients depend only on capabilities they use. |
| DIP | High-level policy and detail depend on business-owned interfaces; DI wires them. |

For the complete practical walkthrough, see [SOLID in a Real Spring Boot Application](../solid-principles/07-solid-in-spring-boot.md).

## Common Patterns

| Pattern | Intent |
| --- | --- |
| Singleton | One controlled instance per scope; thread-safe creation != mutable behavior safety. |
| Factory Method / simple factory | Subclass creation hook / centralized selection; distinguish them. |
| Abstract Factory | Create compatible families of products. |
| Builder / Prototype | Validated staged construction / copy configured object. |
| Strategy / State | Chosen algorithm / lifecycle-dependent state behavior. |
| Observer | Notify registered listeners; not automatically async or durable. |
| Decorator / Proxy | Add behavior by wrapping / control access. |
| Adapter / Facade | Translate incompatible API / simplify subsystem interface. |
| Bridge / Composite | Separate independently varying abstraction/implementation / uniform tree. |
| Template Method | Fixed workflow with subclass hooks. |
| Chain of Responsibility | Ordered handling/forwarding; explicit termination. |
| Command | Action represented as an object; retries need idempotency. |
| Iterator | Traverse without exposing representation. |

Flyweight, Mediator, Memento, Visitor and Interpreter: see [additional patterns](../design-patterns/additional-patterns.md).

## Spring Connection

Spring singleton is per bean/container; constructor injection supports DIP; AOP proxies intercept external calls and normal self-invocation bypasses advice. JdbcTemplate uses template/callback idioms. Strategy can select an allocation policy without changing the workflow. See [design patterns](../design-patterns/index.md), [SOLID](../solid-principles/index.md).

## Interview Tip

Explain the change pressure, design choice, alternatives and failure semantics. In Employee/Task assignment, Strategy chooses an employee, state rules govern transitions, and an atomic repository enforces capacity and version; an outbox and operation key prevent ambiguous retries from duplicating effects. [LLD lab](../backend-system-design/employee-task-lld.md).
