# Liskov Substitution Principle

## Definition

A subtype must be usable where its supertype is expected without violating the behavioral contract.

## Why It Matters

Polymorphism only reduces coupling if implementations preserve client expectations: preconditions, postconditions, invariants and permitted failures.

## Core Example

~~~java
interface TaskReader {
    Optional<Task> find(long id); // missing task returns Optional.empty()
}
final class DatabaseReader implements TaskReader {
    public Optional<Task> find(long id) { /* query and map */ return Optional.empty(); }
}
~~~
A cached reader must return the same absence semantics; Redis timeout is not evidence that the task is missing.

## Common Traps

- Inheritance or matching method signatures alone do not ensure substitutability.
- Do not strengthen preconditions, weaken promised postconditions or break invariants.
- Unexpected UnsupportedOperationException can violate a contract if operation was promised.

## Interview Answer

LSP means every implementation honors the interface behavior, not merely compiles. I write contract tests for alternate repositories or policies so callers do not need concrete-type checks.

## Quick Revision

- Behavioral contract, not syntax.
- Do not lie with inheritance.
- Contract tests prove useful substitutability.

## Deep Dive

### Counterexample and redesign

If a mutable rectangle contract promises independent width and height setters, a square subtype maintaining equal sides cannot satisfy that contract. Use immutable shape observations (area) or separate interfaces rather than invalid inheritance. Likewise a read-only repository should not implement a promised write operation just to throw. A valid interface can explicitly document unsupported operations (Java collections have optional operations); then the declared contract differs.

Test shared preconditions, boundary input, exceptions and invariants for each implementation. See [Interface Segregation](05-interface-segregation-principle.md).
