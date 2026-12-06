# Spring AOP, Advice and Proxy Internals

## Why AOP?

Logging timings, transactions, metrics, caching and authorization can wrap many methods. AOP (aspect-oriented programming) separates cross-cutting behavior from domain logic. Spring AOP normally intercepts method execution on managed proxies, not arbitrary field accesses or constructor execution.

| Term | Meaning |
|---|---|
| Aspect | Module containing cross-cutting concerns |
| Join point | Interceptable method execution in Spring AOP |
| Pointcut | Predicate selecting join points |
| Advice | Behavior run before/after/around selected method |
| Advisor | Pointcut plus advice |
| Target | Actual business object |
| Proxy | Wrapper/interceptor-facing object returned to callers |

![Proxy execution](../../assets/diagrams/spring-aop-proxy.svg)

## Advice types

| Advice | Time |
|---|---|
| @Before | Before target execution |
| @AfterReturning | After normal return |
| @AfterThrowing | After matching exception |
| @After | Finally-like completion regardless of result |
| @Around | Surrounds execution; may call proceed, change result or throw |

```java
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
class ServiceTimingAspect {
    @Around("execution(* com.vishwambhar.microservices.employee_service..*Service.*(..))")
    public Object measure(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        try {
            return point.proceed();
        } finally {
            long elapsed = System.nanoTime() - start;
            // Example only: send duration to metrics, not arguments/secrets.
            System.out.println(point.getSignature().getName() + ": " + elapsed);
        }
    }
}
```

This illustrates an AspectJ-style pointcut; requires Spring AOP and AspectJ support (Boot 4.x provides `spring-boot-starter-aspectj`). AOP auto-configuration can enable proxying when dependencies present. @Around must call proceed if normal target execution is intended, and preserve the result/exception unless explicitly changing the contract. Prefer less powerful advice where sufficient. For timing use metrics rather than printing in production.

## JDK dynamic proxy vs subclass proxy

| Feature | JDK proxy | Subclass (CGLIB) proxy |
|---|---|---|
| Shape | Implements interfaces | Extends target class |
| Eligible calls | Methods through proxied interfaces | Overridable methods on class |
| Caveat | Cannot cast to target implementation safely | Final class cannot subclass; final/private methods cannot override |
| Spring Boot default | Can select with spring.aop.proxy-target-class=false | Boot generally defaults to class-based proxies |

Framework default selection and Boot auto-config settings differ. Spring AOP is proxy-based; AspectJ weaving is a different mechanism, with broader join points. Multiple advisors form an interceptor chain; @Order can specify relative precedence (lower values higher priority). Do not assume logging/transaction ordering without configuring it.

## Self-invocation trap

```java
class EmployeeService {
    void outer() {
        this.inner(); // direct target call; bypasses proxy advice on inner
    }

    void inner() {
        // pretend this method has an annotation such as @Transactional
    }
}
```

If caller invokes outer through a proxy, its internal call to inner is direct. @Transactional, @Async or @Cacheable on inner will not create a new advice boundary in normal proxy mode. An already-active transaction may still apply; it is wrong to say every self-invocation means no transaction. Refactor inner into a separate injected bean or place annotation on the appropriate entry method. Avoid exposing AopContext or self-injection as default fix.

Objects created with new rather than container lookup do not receive ordinary Spring AOP proxy advice. Constructors, private methods and initialization callbacks should not be relied on as normal advised entry points.

## Interview answer

Spring AOP creates a proxy that evaluates advisors before and after a method call. JDK proxies implement interfaces; subclass proxies intercept overridable methods. Calls must cross the proxy, so self-invocation and manual new bypass advice. Transactions, caching and async often use the same mechanism; their semantics depend on each feature.

See [transaction boundary](../data-jpa/transactional.md) and [request architecture](../rest-api/dispatcher-servlet-and-request-flow.md).

## References

[Spring AOP](https://docs.spring.io/spring-framework/reference/7.0/core/aop.html) · [Proxy mechanisms](https://docs.spring.io/spring-framework/reference/7.0/core/aop/proxying.html) · [Boot AOP](https://docs.spring.io/spring-boot/4.1/reference/features/aop.html) · [Advice](https://docs.spring.io/spring-framework/reference/7.0/core/aop/ataspectj/advice.html)
