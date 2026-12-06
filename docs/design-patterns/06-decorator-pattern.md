# Decorator Pattern

## Definition

Wraps an object with the same component interface to add composable behavior without subclass explosion.

## Why It Matters

Add logging, timing or formatting around a behavior, and combine wrappers deliberately.

## Core Example

~~~java
interface Notifier { void send(String message); }
final class LoggingNotifier implements Notifier {
    private final Notifier next;
    LoggingNotifier(Notifier next) { this.next = next; }
    public void send(String message) {
        System.out.println("sending notification");
        next.send(message);
    }
}
Notifier notifier = new LoggingNotifier(System.out::println);
~~~

## Common Traps

- Order matters: retry outside timing measures total time, timing inside retry measures attempts.
- Preserve component contract and exceptions; avoid swallowing errors.
- Decorator is not the same intent as Proxy; adding behavior vs control of access.

## Interview Answer

Decorator adds behavior by wrapping an existing object with the same interface. I compose wrappers in an explicit order and preserve the original contract.

## Quick Revision

- Same interface, delegates.
- Runtime composition.
- Order and resource ownership matter.

## Deep Dive

### Framework and JDK examples

BufferedInputStream wraps InputStream; GZIPInputStream can add decompression over another stream. Close ownership and order matter. In resilience policies, decorators wrap calls to count failures, retries and concurrency; see [composition](../microservices/policy-composition.md). Proxy may look structurally similar, but typically manages access, lifecycle, location or caching. Use explicit wrapper names and avoid dozens of invisible layers.
