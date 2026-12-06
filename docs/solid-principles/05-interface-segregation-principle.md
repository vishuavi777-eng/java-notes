# Interface Segregation Principle

## Definition

Clients should depend only on operations they need, not on unrelated methods of a broad interface.

## Why It Matters

Small client-oriented interfaces make capabilities explicit and avoid dummy implementations.

## Core Example

~~~java
interface TaskReader { Optional<Task> find(long id); }
interface TaskWriter { Task save(Task task); }
final class ReportService {
    private final TaskReader reader;
    ReportService(TaskReader reader) { this.reader = reader; }
}
~~~
The report service has no dependency on write operations.

## Common Traps

- Do not create one-method interfaces automatically; split by client/capability.
- A fat interface can force throwing or empty methods.
- ISP is not itself authorization; enforce permissions at runtime.

## Interview Answer

I split interfaces around the clients that need them. A reporting module needs read operations, not assignment mutations, so its dependency remains narrow and easier to test.

## Quick Revision

- Client-specific capability boundary.
- No dummy implementations.
- Avoid fragmentation.

## Deep Dive

### When to split

Separate notification sender, status query and administration capabilities when their clients differ. A single implementation may implement more than one interface. Keep closely related invariants together. ISP helps avoid LSP issues such as pretending a read-only provider supports mutations. See [DIP](06-dependency-inversion-principle.md).
