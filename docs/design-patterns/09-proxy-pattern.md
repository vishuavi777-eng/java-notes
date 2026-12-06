# Proxy Pattern

## Definition

A surrogate controls access to a subject while offering a compatible interface. It may enforce permissions, defer loading, cache or make a remote call.

## Why It Matters

Separate access concerns from core behavior and understand Spring interception.

## Core Example

~~~java
interface DocumentReader { String read(String id); }
final class AuthorizedReader implements DocumentReader {
    private final DocumentReader target;
    private final Predicate<String> allowed;
    AuthorizedReader(DocumentReader target, Predicate<String> allowed) {
        this.target = target; this.allowed = allowed;
    }
    public String read(String id) {
        if (!allowed.test(id)) throw new SecurityException("Denied");
        return target.read(id);
    }
}
~~~

## Common Traps

- Do not confuse protection with added business behavior (Decorator).
- Spring self-invocation bypasses proxy advice in normal proxy mode.
- Final/private methods cannot be overridden by subclass proxies; interface proxies intercept interface calls.
- Do not trust caching proxy to perform authorization unless designed for it.

## Interview Answer

Proxy controls access to another object. Spring AOP commonly uses JDK dynamic or class-based proxies to intercept calls for transactions, security and cache behavior; an internal self-call bypasses that proxy.

## Quick Revision

- Same contract, access control/lifecycle.
- Proxy boundary is significant.
- Compare with Decorator and Adapter.

## Deep Dive

### Proxy types

Protection (authorization), virtual (lazy resource), remote (network representative), caching (reuse). A remote proxy still has latency, failure and serialization; it is not a local method semantically. Hibernate can use proxies for lazy association loading subject to mapping and enhancement behavior. Spring uses JDK interface proxies or CGLIB subclass proxies depending on configuration; a final class cannot be subclass-proxied. Extract advised operations into another bean when self-invocation would bypass advice. See [Spring AOP](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html) and [Spring proxy notes](../spring/core/aop-and-proxies.md).
