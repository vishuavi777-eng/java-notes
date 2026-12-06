# Single Responsibility Principle

## Definition

An architectural module/class should have one main reason to change, aligned with a cohesive responsibility or actor.

## Why It Matters

Business rules, storage and delivery evolve for different reasons; grouping them indiscriminately increases coupling, difficult tests and unintended changes.

## Core Example

~~~java
final class AssignmentService {
    private final TaskRepository tasks;
    private final AllocationPolicy policy;
    AssignmentService(TaskRepository tasks, AllocationPolicy policy) {
        this.tasks = tasks; this.policy = policy;
    }
    void assign(long taskId) { /* orchestrate assignment using these ports */ }
}
~~~
TaskRepository handles persistence, AllocationPolicy chooses an eligible candidate, and a notification worker handles delivery. The service still coordinates one use case.

## Common Traps

- One responsibility is not one method.
- Do not split tightly related invariants across many tiny classes.
- Separate reasons to change, not arbitrary line counts.

## Interview Answer

I keep each class cohesive around a business responsibility. For task assignment, selection rules, persistence and notification are separate because they change for different reasons.

## Quick Revision

- One coherent reason to change.
- High cohesion, low accidental coupling.
- Avoid fragmentation.

## Deep Dive

### Before and after

A TaskManager that schedules, ranks employees, writes SQL, emails customers and calculates reports mixes unrelated policies. A cohesive application service coordinates the assignment transaction; domain model validates lifecycle; persistence adapter implements atomic writes; notification uses outbox. Business invariants that must change together belong together.

SRP improves testability, but coordination and ownership still matter. If extracting a tiny helper adds indirection without a meaningful reason to change, keep it local. See [Employee Task LLD](../backend-system-design/employee-task-lld.md).
