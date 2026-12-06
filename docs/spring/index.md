# Spring Boot Roadmap

## Interview notes and labs

| Topic | Deep preparation | Compact review | Visual revision |
| --- | --- | --- | --- |
| Spring Boot foundations | [Theory and example](../technical-interview-prep/spring-boot-foundations/deep.md) | [Notes](../technical-interview-prep/spring-boot-foundations/compact.md) | [Diagram](../technical-interview-prep/spring-boot-foundations/diagrams.md) |
| Spring MVC and REST APIs | [Theory and Employee API](../technical-interview-prep/spring-mvc-rest/deep.md) | [Notes](../technical-interview-prep/spring-mvc-rest/compact.md) | [Diagram](../technical-interview-prep/spring-mvc-rest/diagrams.md) |
| Spring Data JPA and transactions | [Theory](../technical-interview-prep/spring-data-jpa/deep.md) · [Lab](../technical-interview-prep/spring-data-jpa/tutorial.md) | [Notes](../technical-interview-prep/spring-data-jpa/compact.md) | [Diagram](../technical-interview-prep/spring-data-jpa/diagrams.md) |
| Spring Security and JWT | [Theory](../technical-interview-prep/spring-security-jwt/deep.md) · [Lab](../technical-interview-prep/spring-security-jwt/tutorial.md) | [Notes](../technical-interview-prep/spring-security-jwt/compact.md) | [Diagram](../technical-interview-prep/spring-security-jwt/diagrams.md) |
| JUnit, Mockito, and Spring testing | [Theory](../technical-interview-prep/spring-testing/deep.md) · [Lab](../technical-interview-prep/spring-testing/tutorial.md) | [Notes](../technical-interview-prep/spring-testing/compact.md) | [Diagram](../technical-interview-prep/spring-testing/diagrams.md) |
| Docker and CI/CD | [Theory](../technical-interview-prep/docker-ci-cd/deep.md) · [Lab](../technical-interview-prep/docker-ci-cd/tutorial.md) | [Notes](../technical-interview-prep/docker-ci-cd/compact.md) | [Diagram](../technical-interview-prep/docker-ci-cd/diagrams.md) |

## Recommended foundational learning path

The canonical detailed notes are [Core Spring Boot](core/index.md), [Spring MVC and REST](rest-api/index.md), [validation and errors](validation-exception/index.md), and the [Java 17 / Boot 4.1.0 Employee API lab](rest-api/employee-api-lab.md). Next, follow the [JPA and transaction roadmap](data-jpa/index.md) and [Employee persistence lab](data-jpa/employee-jpa-lab.md) then [Spring Security and JWT](security/index.md) with the [Employee security lab](security/employee-security-lab.md) then [JUnit, Mockito and Spring testing](testing/index.md) with the [Employee testing lab](testing/employee-testing-lab.md).

## Definition

Spring Boot is a Java framework that helps build production-ready applications quickly using auto-configuration, embedded servers, and Spring ecosystem integration.

## Why It Matters

Spring Boot is one of the most used frameworks for Java backend development. It connects core Java, OOP, collections, exceptions, streams, design patterns, databases, REST APIs, security, testing, and deployment.

## Core Example

```java
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
```

## Common Traps

- Thinking Spring Boot replaces Spring.
- Not understanding dependency injection.
- Putting all logic inside controllers.
- Ignoring validation and exception handling.
- Using annotations without knowing what problem they solve.

## Interview Answer

Spring Boot simplifies Spring application development by providing auto-configuration, starter dependencies, embedded servers, externalized configuration, and production-ready features. It helps developers focus on business logic instead of repetitive infrastructure setup.

## Quick Revision

- Spring Boot builds on Spring.
- Auto-configuration reduces setup.
- Starters group dependencies.
- Embedded server runs app directly.
- Dependency injection manages objects.
- Actuator helps production monitoring.

## Deep Dive

### Phase-Based Study Plan

1. [Core Spring Boot Fundamentals](core/index.md)
2. [REST API Development](rest-api/index.md)
3. [Validation and Exception Handling](validation-exception/index.md)
4. [Data Access with Spring Data JPA](data-jpa/index.md)
5. [Spring Security Fundamentals](security/index.md)
6. [Testing Spring Boot Applications](testing/index.md)
7. [Production Readiness](production/index.md)
8. [Interview and System Design Connections](interview-system-design/index.md)

### Refactored Interview Sections

- [Core Spring Boot Fundamentals](core/index.md): startup, beans, dependency injection, and configuration.
- [REST API Development](rest-api/index.md): controllers, mappings, DTOs, responses, and layered architecture.
- [Validation and Exception Handling](validation-exception/index.md): request validation, global handlers, custom error responses, and HTTP status codes.
- [Data Access with Spring Data JPA](data-jpa/index.md): entities, repositories, transactions, lazy loading, and N+1 queries.
- [Spring Security Fundamentals](security/index.md): authentication, authorization, filter chain, JWT, password hashing, and role-based access.
- [Testing Spring Boot Applications](testing/index.md): unit tests, MockMvc, repository tests, integration tests, and testing traps.
- [Production Readiness](production/index.md): profiles, Actuator, logging, external configuration, timeouts, and production traps.
- [Interview and System Design Connections](interview-system-design/index.md): request flow, layered architecture, design principles, common questions, and project explanation.

### Recommended Learning Order

Start with dependency injection, beans, configuration, and application startup. Then build REST APIs, add validation and exception handling, connect a database, secure endpoints, write tests, and finally learn production features like profiles, logging, health checks, and metrics.

### How to Think in Spring Boot

Do not memorize annotations only. For every annotation, ask:

```text
What problem does this solve?
Who creates this object?
Where is this object used?
What happens at application startup?
How would I test this?
```

For shared Redis caching, see [Redis and Caching](../redis-caching/index.md).

For detailed messaging reliability and the Spring Task/Notification lab, see [RabbitMQ and Kafka](../messaging/index.md).
