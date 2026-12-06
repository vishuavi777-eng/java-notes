# SpringBootApplication and Application Startup

## What does @SpringBootApplication do?

```java
package com.vishwambhar.microservices.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }
}
```

@SpringBootApplication is a composed annotation:

| Annotation | Role |
|---|---|
| @SpringBootConfiguration | Boot's configuration annotation, itself @Configuration |
| @EnableAutoConfiguration | Imports eligible Boot auto-configurations |
| @ComponentScan | Scans the application package and subpackages for components |

Component scanning discovers candidates and registers bean definitions, not necessarily immediate instances. Put application class above controller/service/repository packages; sibling packages require explicit scan/import. @SpringBootApplication(scanBasePackages=...) changes component scanning, not JPA entity/repository scan by itself.

## Startup flow

![Spring application startup](../../assets/diagrams/spring-startup-lifecycle.svg)

1. SpringApplication determines application type (servlet/reactive/non-web), creates environment and loads configuration.
2. Creates appropriate ApplicationContext, applies initializers and registers application sources.
3. During refresh, configuration parsing, scans and conditional imports contribute bean definitions. BeanFactoryPostProcessor can modify definitions; BeanPostProcessors are registered before regular beans.
4. Context creates required non-lazy singletons, resolves dependencies and invokes initialization callbacks; auto-proxy processors can wrap beans. Web server infrastructure is created/started during context refresh (exact lifecycle hooks depend on context/server); do not claim all beans are created before any server work.
5. Refresh completes; ApplicationStartedEvent, runners and ApplicationReadyEvent follow startup lifecycle. CommandLineRunner receives raw arguments; ApplicationRunner receives parsed ApplicationArguments. Readiness indicates completion of startup tasks, not proof all downstream services are healthy.

If startup fails, inspect the first meaningful exception/cause. Typical causes: unsatisfied dependency, ambiguous beans, config binding, missing driver, address already in use.

## Common interview questions

- Is main special? It starts SpringApplication. The container, not main, manages bean creation.
- Can we run Boot without an HTTP server? Yes; non-web applications and command-line jobs are valid.
- Does @ComponentScan create every object? No; only eligible definitions are registered, with instantiation governed by scope, dependencies and lazy configuration.
- Can Boot use an external server? Yes when packaged/configured for a supported deployment model; executable jar with embedded server is common.

See [auto-configuration](auto-configuration-and-startup.md) and [bean lifecycle](beans-and-application-context.md).

## References

[SpringBootApplication](https://docs.spring.io/spring-boot/4.1/reference/using/using-the-springbootapplication-annotation.html) · [SpringApplication](https://docs.spring.io/spring-boot/4.1/reference/features/spring-application.html) · [Code layout](https://docs.spring.io/spring-boot/4.1/reference/using/structuring-your-code.html)
