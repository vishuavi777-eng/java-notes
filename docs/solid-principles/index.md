# SOLID Principles Roadmap

## Definition

Five object-oriented design principles guide cohesive, extensible, substitutable and decoupled code.

## Why It Matters

Senior engineers must choose boundaries that make changes safe and ensure implementations honor contracts, not just create many interfaces.

## Core Example

In Employee/Task assignment, domain rules own eligibility/transition invariants, a strategy selects an eligible candidate, the repository enforces atomic updates, and a delivery adapter publishes notifications.

## Common Traps

- SRP does not require one method per class.
- OCP does not prohibit bug fixes or configuration changes.
- LSP is about behavioral contracts, not inheritance syntax.
- ISP does not require an interface for every method.
- Constructor injection is DI, not automatically DIP.

## Interview Answer

I use SOLID to isolate reasons to change, expose real extension points, keep behavioral contracts consistent and invert dependencies toward business-owned abstractions. The code remains as simple as the problem allows.

## Quick Revision

| Principle | Focus |
| --- | --- |
| [SRP](02-single-responsibility-principle.md) | Cohesion/reason to change |
| [OCP](03-open-closed-principle.md) | Extension at variation |
| [LSP](04-liskov-substitution-principle.md) | Substitutable behavior |
| [ISP](05-interface-segregation-principle.md) | Client-focused capabilities |
| [DIP](06-dependency-inversion-principle.md) | Policy-owned abstractions |

## Deep Dive

Use [Design Patterns](../design-patterns/index.md) when they remove real complexity. [Employee Task LLD](../backend-system-design/employee-task-lld.md) applies all five principles alongside actual atomic mutation and transition rules. [Quick revision](../quick-revision/design-patterns-solid.md).
