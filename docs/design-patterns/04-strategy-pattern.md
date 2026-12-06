# Strategy Pattern

## Definition

Encapsulates interchangeable algorithms behind a common contract; the context delegates behavior to the selected strategy.

## Why It Matters

Avoid duplicating or spreading a growing set of business rules when policies vary independently.

## Core Example

~~~java
interface AllocationPolicy {
    Employee choose(List<Employee> eligible);
}
record Employee(long id, int openTasks) {}
final class LeastLoaded implements AllocationPolicy {
    public Employee choose(List<Employee> eligible) {
        return eligible.stream().min(Comparator.comparingInt(Employee::openTasks)
            .thenComparingLong(Employee::id)).orElseThrow();
    }
}
final class Allocator {
    private final AllocationPolicy policy;
    Allocator(AllocationPolicy policy) { this.policy = policy; }
    Employee allocate(List<Employee> eligible) { return policy.choose(eligible); }
}
~~~

## Common Traps

- Strategies must honor the same contract (empty list, eligibility, tie behavior).
- Selection logic still exists; a small switch may be simpler.
- Do not mistake State (lifecycle behavior) for Strategy (chosen algorithm).
- Selecting an employee is not atomic reservation.

## Interview Answer

Strategy extracts varying algorithms into implementations with a common interface. I inject or select a policy, then keep the assignment workflow independent of the concrete policy.

## Quick Revision

- Composition over inheritance for algorithm variation.
- Contract matters more than naming.
- Compare with Factory and State.

## Deep Dive

### Selection and extension

A Spring constructor can receive implementations keyed by explicit policy identifiers. Validate duplicate keys at startup and reject unknown policies. Java Comparator is a strategy for ordering; avoid subtraction comparators that overflow. A strategy can be selected by a factory, configuration, or explicit request policy. Test each policy against the same contract and test the context using a fake. The database or atomic repository must enforce capacity and eligibility when committing an assignment; policy alone cannot resolve races. See [LLD lab](../backend-system-design/employee-task-lld.md).
