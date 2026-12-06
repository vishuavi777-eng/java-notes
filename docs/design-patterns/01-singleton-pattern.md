# Singleton Pattern

## Definition

Restricts construction so there is one controlled instance per class-loader scope, with a known access point. Spring singleton scope is a different per-container/per-bean definition rule.

## Why It Matters

Shared stateless services and configuration can be reused; global mutable state introduces testing and concurrency risks.

## Core Example

~~~java
enum ConfigRegistry {
    INSTANCE;
    String environment() { return "prod"; }
}
String env = ConfigRegistry.INSTANCE.environment();
~~~

## Common Traps

- Lazy initialization without synchronization can create multiple instances.
- Thread-safe construction does not make mutable methods thread-safe.
- Spring singleton is not JVM-wide and multiple bean definitions may use the same class.
- Avoid using singleton as a hidden dependency or a cross-node lock.

## Interview Answer

A singleton controls the number of instances. I prefer constructor-injected Spring-managed stateless beans; when a real Java singleton is needed, an enum or initialization-on-demand holder safely initializes it.

## Quick Revision

- One controlled instance per scope.
- Prefer DI for shared services; avoid mutable global state.
- Creation safety != operation safety.

## Deep Dive

### Initialization choices

| Approach | Thread-safety and trade-off |
| --- | --- |
| Eager static final | Class initialization safe; creates at initialization |
| Synchronized accessor | Safe but acquires monitor on each call |
| Double-checked locking | Requires volatile field for safe publication |
| Static holder | Lazy initialization through class initialization |
| Enum | Serialization preserves constant identity; normal reflective construction prohibited |

~~~java
final class Settings {
    private Settings() {}
    private static class Holder {
        static final Settings INSTANCE = new Settings();
    }
    static Settings getInstance() { return Holder.INSTANCE; }
}
~~~

In double-checked locking, a volatile write safely publishes the constructed object to readers of the volatile field; check again inside the synchronized block. Without volatile, publication is unsafe. Java serialization can create another instance for ordinary serializable singleton classes unless resolved (e.g. readResolve); reflection can bypass many ordinary private constructors subject to module access. Enum is not a security boundary against all low-level manipulation. Multiple class loaders/processes have separate instances. Runtime.getRuntime is a JDK singleton-like API. See [class initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html), [Spring scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html).
