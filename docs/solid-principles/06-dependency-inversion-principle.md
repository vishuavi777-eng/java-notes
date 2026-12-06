# Dependency Inversion Principle

## Definition

High-level policy and low-level details should depend on abstractions; abstractions should not depend on details. A domain-owned port describes what the use case needs.

## Why It Matters

Keep business logic independent of database/HTTP/vendor choices, and make testing possible through substitute adapters.

## Core Example

~~~java
interface EmployeeDirectory { boolean isEligible(long employeeId); }
final class TaskAssignment {
    private final EmployeeDirectory employees;
    TaskAssignment(EmployeeDirectory employees) { this.employees = employees; }
    boolean canAssign(long id) { return employees.isEligible(id); }
}
~~~
A Feign adapter, local repository adapter or test fake implements the domain port.

## Common Traps

- DIP is a design principle; DI is a wiring technique; IoC is broader control inversion.
- Injecting a concrete dependency can be DI without DIP.
- Not every stable concrete helper needs an interface.
- Remote eligibility is a point-in-time observation, not an atomic guarantee.

## Interview Answer

I define abstractions at the business boundary, implement them in infrastructure and wire through constructor injection. DI makes the dependency explicit; DIP determines the direction of the dependency.

## Quick Revision

- Depend on business-owned contract.
- Constructor injection is explicit.
- DI != DIP.

## Deep Dive

### Dependency direction

![Dependency direction](../assets/diagrams/solid-dependency-direction.svg)

The application owns EmployeeDirectory; infrastructure depends on that contract, not vice versa. A Spring container wires beans at startup, but the domain can remain plain Java. Test fake must honor the same error semantics as the adapter (unavailable is not ineligible). See [Spring DI](../spring/core/dependency-injection.md) and [Adapter](../design-patterns/07-adapter-pattern.md).
