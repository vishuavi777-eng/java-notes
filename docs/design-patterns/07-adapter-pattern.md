# Adapter Pattern

## Definition

Converts one interface into a contract expected by a client, often using composition around an incompatible API.

## Why It Matters

Keep business code independent of vendor APIs and translate types, errors and semantics at the boundary.

## Core Example

~~~java
interface SmsSender { void send(String phone, String message); }
interface LegacyGateway { boolean deliver(String payload, String recipient); }
final class LegacySmsAdapter implements SmsSender {
    private final LegacyGateway gateway;
    LegacySmsAdapter(LegacyGateway gateway) { this.gateway = gateway; }
    public void send(String phone, String message) {
        if (!gateway.deliver(message, phone))
            throw new IllegalStateException("SMS rejected");
    }
}
~~~

## Common Traps

- Do not just rename methods: map units, error classes and nullability.
- An adapter does not fix a fundamentally incompatible contract.
- Adapter changes interface; Decorator retains interface; Facade simplifies multiple subsystems.

## Interview Answer

Adapter makes a vendor interface fit my application port. I translate request/response shapes and failure semantics at the boundary so domain code does not know the vendor.

## Quick Revision

- Client contract + adaptee.
- Composition and translation.
- Verify semantic compatibility.

## Deep Dive

### Integration examples

Spring MVC HandlerAdapter helps DispatcherServlet invoke different handler types; a JDBC repository adapts persistence to domain ports. For notification providers, define what send means (accepted vs delivered), map retryable status, propagate safe idempotency keys when supported, and use contract tests. Prefer object composition to subclassing a third-party implementation that may be final or change unexpectedly.
