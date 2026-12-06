# Validation and Exception Handling

## Validate at the right boundary

Input validation protects API contract: required fields, size, format and range. Business validation protects domain rules: employee email uniqueness, valid task assignment, allowed state transition. Database constraints protect persistence integrity under concurrent writes. Do not move every business rule into DTO annotations.

A request can fail at routing, message conversion, validation, service or persistence. Each layer should preserve meaningful cause internally and expose an appropriate status/error response to the client.

| Layer | Example failure | Typical status |
|---|---|---|
| Routing / negotiation | Unknown path, method, media type | 404/405/415/406 |
| Input conversion | Invalid JSON or parameter type | 400 |
| Bean/method validation | Blank name, negative ID | 400 |
| Business rule | Missing employee, duplicate email | 404/409 |
| Unexpected server error | Internal dependency/code failure | 500 (or specific gateway/service status by contract) |

## Learning order

- [DTO and method validation](validation-dto.md)
- [Global exception handler](global-exception-handler.md)
- [ProblemDetail and error contracts](custom-error-response.md)
- [HTTP status codes](http-status-codes.md)
- [Common traps](common-traps.md)
- [Hands-on Employee API](../rest-api/employee-api-lab.md)

## Interview answer

I validate request structure at the web boundary with Jakarta Bean Validation, enforce business rules in service/domain, and enforce persistence constraints in the database. Controller advice maps expected exceptions to consistent HTTP responses without exposing internals. Conversion/filter errors can occur before controller invocation and need their appropriate handling boundary.

## References

[MVC Validation](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-validation.html) · [MVC errors](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-ann-rest-exceptions.html)
