# Design Patterns Roadmap

## Definition

Design patterns are named, reusable design approaches to recurring problems. They describe intent and trade-offs rather than code to copy mechanically.

## Why It Matters

Senior interviews test design judgement: explain the change pressure, boundary and failure modes before naming a pattern.

## Core Example

Use Strategy for varying assignment algorithms, Factory Method for creation hooks, and Observer for independent reactions to task events.

## Common Traps

- Patterns are not mandatory and do not automatically guarantee SOLID.
- Prefer a small switch or constructor when variation is limited.
- Thread-safe creation, reliable events and transactional effects are separate concerns.

## Interview Answer

I choose patterns based on the problem, explain the alternatives and show how the design is tested. I avoid overengineering and enforce business invariants regardless of pattern.

## Quick Revision

[Pattern comparison and speakable answers](../quick-revision/design-patterns-solid.md) · [SOLID](../solid-principles/index.md) · [LLD lab](../backend-system-design/employee-task-lld.md)

## Deep Dive

| Category | Patterns |
| --- | --- |
| Creational (5) | [Singleton](01-singleton-pattern.md), [Factory Method](02-factory-method-pattern.md), [Builder](03-builder-pattern.md), [Abstract Factory](14-abstract-factory-pattern.md), [Prototype](15-prototype-pattern.md) |
| Structural (7) | [Decorator](06-decorator-pattern.md), [Adapter](07-adapter-pattern.md), [Facade](08-facade-pattern.md), [Proxy](09-proxy-pattern.md), [Composite](16-composite-pattern.md), [Bridge](17-bridge-pattern.md), [Flyweight](additional-patterns.md#flyweight) |
| Behavioral (11) | [Strategy](04-strategy-pattern.md), [Observer](05-observer-pattern.md), [Template Method](10-template-method-pattern.md), [Chain of Responsibility](11-chain-of-responsibility-pattern.md), [Command](12-command-pattern.md), [State](13-state-pattern.md), [Iterator](18-iterator-pattern.md), [Mediator](additional-patterns.md#mediator), [Memento](additional-patterns.md#memento), [Visitor](additional-patterns.md#visitor), [Interpreter](additional-patterns.md#interpreter) |

Study the original 13 high-priority patterns first, then additional ones. Understand the differences among [Strategy](04-strategy-pattern.md), [State](13-state-pattern.md), [Factory Method](02-factory-method-pattern.md), and [Template Method](10-template-method-pattern.md).
