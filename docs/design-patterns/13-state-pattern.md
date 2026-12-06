# State Pattern

## Definition

Delegates behavior to a state object so a context changes behavior as its lifecycle changes. State transitions are domain rules.

## Why It Matters

Encapsulate growing lifecycle-specific rules and prevent invalid task transitions.

## Core Example

~~~java
interface TaskState {
    TaskState start();
    TaskState complete();
}
final class Assigned implements TaskState {
    public TaskState start() { return new InProgress(); }
    public TaskState complete() { throw new IllegalStateException("Start first"); }
}
final class InProgress implements TaskState {
    public TaskState start() { throw new IllegalStateException("Already started"); }
    public TaskState complete() { return new Completed(); }
}
final class Completed implements TaskState {
    public TaskState start() { throw new IllegalStateException("Closed"); }
    public TaskState complete() { throw new IllegalStateException("Closed"); }
}
~~~

## Common Traps

- Do not use many state classes for a tiny enum switch.
- Transitions must be authorized and atomically persisted.
- State differs from Strategy: behavior follows lifecycle, not independent algorithm selection.

## Interview Answer

State models lifecycle-specific rules and transitions; the context delegates to current state. For simple workflows I use enum plus explicit transitions; for richer behavior I use state classes.

## Quick Revision

- State-specific behavior.
- Explicit legal transitions.
- Version check at mutation.

## Deep Dive

### Valid transitions

![Task state transitions](../assets/diagrams/lld-task-state.svg)

Persist enum/state identity, not arbitrary Java class instances. Concurrent requests must validate the expected version at the database or atomic repository boundary. Completed tasks cannot be reassigned. Retried transitions require idempotency by operation ID if response loss matters. State identity and policy behavior should be distinct. The LLD lab uses an enum transition matrix to avoid unnecessary subclasses while honoring the same lifecycle contract.
