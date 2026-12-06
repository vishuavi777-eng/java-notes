# Factory Method Pattern

## Definition

GoF Factory Method defines a creation hook in a creator and lets subclasses choose the concrete product. A simple factory is a separate idiom: one method selects a product, often through a switch or registry.

## Why It Matters

Decouple a workflow from construction details; make extension points explicit without spreading concrete construction throughout clients.

## Core Example

~~~java
interface Sender { void send(String message); }
abstract class NotificationJob {
    protected abstract Sender createSender();
    final void run(String message) { createSender().send(message); }
}
final class EmailJob extends NotificationJob {
    protected Sender createSender() { return System.out::println; }
}
~~~

## Common Traps

- Do not call every static factory or switch-based factory GoF Factory Method.
- A centralized switch still changes when new creation choices are added; that alone is not bad.
- Factory creates; Strategy selects behavior; Abstract Factory creates related products.

## Interview Answer

Factory Method lets a creator defer the choice of concrete product to subclasses. For straightforward channel selection I may just use an injected registry or simple factory.

## Quick Revision

- Creation hook vs product family vs behavior.
- Client depends on product interface.
- Use simple constructors when variation is unnecessary.

## Deep Dive

### Simple factory vs Factory Method

~~~java
final class SenderFactory {
    Sender create(String type) {
        return switch (type) {
            case "EMAIL" -> message -> System.out.println("Email: " + message);
            case "SMS" -> message -> System.out.println("SMS: " + message);
            default -> throw new IllegalArgumentException("Unknown channel");
        };
    }
}
~~~

The simple factory centralizes creation; the earlier abstract creator implements the GoF pattern. A registry of injected implementations avoids adding branches to creation logic when plugins vary. Calendar.getInstance and DriverManager.getConnection are factory-like APIs, not necessarily GoF subclass hooks. See [Abstract Factory](14-abstract-factory-pattern.md) and [Strategy](04-strategy-pattern.md).
