# Spring MVC and REST API Development

## MVC vs REST

Spring MVC is a servlet-based web framework using a front controller and request mappings. It can render server-side views or write HTTP response bodies. REST is an architectural style for resource-oriented APIs, not a synonym for JSON or Spring. A REST API uses resource identifiers, HTTP semantics, stateless requests and cacheability where applicable.

Employee and Task examples use resource URLs such as /employees/{id} and /tasks/{id}. Each request supplies sufficient context; the database may retain resource state. Stateless does not mean the server is forbidden from storing employees.

## Request flow

![MVC request flow](../../assets/diagrams/spring-mvc-request-flow.svg)

Client → servlet container and filters → DispatcherServlet → handler mapping/adapter → controller → service → repository → response conversion. Handler exception resolvers map failures inside MVC to responses. Filters and Spring Security execute outside or around MVC; a controller advice does not automatically handle filter failures.

## Learning order

1. [DispatcherServlet internals, filters and interceptors](dispatcher-servlet-and-request-flow.md)
2. [Controller vs RestController](controller-restcontroller.md)
3. [Request mapping and HTTP semantics](request-mapping.md)
4. [Request body, response, DTO](request-response-dto.md)
5. [Layered architecture](layered-architecture.md)
6. [Validation and error handling](../validation-exception/index.md)
7. [Hands-on Employee API lab](employee-api-lab.md)

See [REST API design notes](../../rest-api/index.md) for the broader HTTP architecture and [Spring Data JPA](../data-jpa/index.md) for persistence. Build and test the simple Employee API before adding a database or authentication.

## Interview answer

Spring MVC uses DispatcherServlet as front controller. It finds a handler, resolves arguments with converters and validation, invokes the controller and writes a response or view. I keep HTTP responsibilities in controllers, business logic in services and persistence in repositories; errors use consistent HTTP semantics.

## References

[Spring MVC](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc.html) · [MVC processing](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-servlet/sequence.html)
