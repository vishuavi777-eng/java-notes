# Spring Framework and Spring Boot Fundamentals

## Spring Framework vs Spring Boot

Spring Framework provides the object container, web MVC, AOP and integration infrastructure. Spring Boot builds on it; it is not a replacement for Spring. Boot provides a startup convention, curated dependency management, starters, conditional auto-configuration, embedded server support and operational features.

| Concept | Responsibility |
|---|---|
| Spring IoC | Controls creation, wiring and lifecycle of managed objects |
| Spring MVC | Servlet-based HTTP request/response architecture |
| Spring AOP | Cross-cutting behavior through proxies |
| Spring Boot | Starts application and chooses defaults based on environment/classpath |
| Starter | Dependency bundle for a capability |
| BOM / parent | Compatible dependency versions; parent also provides build defaults |
| Boot Maven plugin | Repackages application into an executable archive |

## Version baseline

Our Employee/Task learning setup specifies Java 17 and Spring Boot 4.1.0. Boot 4.1 uses Spring Framework 7 and the Jakarta namespace. The original notes repository does not include the application POM; the new [hands-on lab](../rest-api/employee-api-lab.md) explicitly pins that version without claiming to modify the real project. Boot 3 uses Spring Framework 6 and Jakarta APIs; Boot 2 tutorials often use javax imports. Do not mix these generations.

For Boot 4.1 MVC prefer spring-boot-starter-webmvc (the older spring-boot-starter-web is deprecated in the 4.x line). See the reference for exact dependency versions; do not manually override every transitive dependency.

## Inversion of Control (IoC) vs Dependency Injection (DI)

Without DI, EmployeeService constructs its own database/client dependencies. With DI, the container supplies collaborators. IoC is the transfer of object assembly responsibility; DI is a common mechanism to implement it. A bean is a managed object; objects created manually with new are not automatically managed.

Benefits: explicit dependencies, interchangeable implementations, smaller unit-test surface, centralized lifecycle and configuration. DI is not magic; if a required dependency is absent or ambiguous, startup fails rather than silently creating an arbitrary object.

## Study path

1. [SpringBootApplication and startup](springbootapplication.md)
2. [Beans, context and lifecycle](beans-and-application-context.md)
3. [Dependency injection](dependency-injection.md)
4. [Auto-configuration and starters](auto-configuration-and-startup.md)
5. [External configuration and profiles](configuration-properties.md)
6. [AOP and proxies](aop-and-proxies.md)
7. [MVC and Employee REST API](../rest-api/index.md)
8. [Validation and exception handling](../validation-exception/index.md)

## Interview answer

Spring manages object lifecycle and collaboration via the IoC container. Boot builds on Spring with starters, dependency management, auto-configuration and production-friendly defaults. I use constructor injection, typed configuration and clean controller/service boundaries rather than treating annotations as magic.

## References

[Spring IoC](https://docs.spring.io/spring-framework/reference/7.0/core/beans/basics.html) · [Boot system requirements](https://docs.spring.io/spring-boot/4.1/system-requirements.html) · [Boot build systems](https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html)
