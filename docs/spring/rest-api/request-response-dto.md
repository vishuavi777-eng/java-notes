# Request Body, ResponseEntity and DTO

## Request and response contracts

@RequestBody selects HttpMessageConverter using content type and target Java type, often JSON to DTO. Conversion can fail before validation. DTO defines client input/output independently of persistence. Avoid exposing entity relationships, lazy proxies, private fields or server-generated ID as writable input.

```java
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

record CreateEmployeeRequest(
    @NotBlank String name,
    @NotBlank @Email String email
) {}

record EmployeeResponse(long id, String name, String email) {}
```

Java 17 records are concise immutable data carriers (shallow); Boot supports JSON binding with configured Jackson. A class with getters/constructor is also fine. Never use a public entity as a mass-assignment target.

## ResponseEntity

```java
import java.net.URI;
import org.springframework.http.ResponseEntity;

class EmployeeResponseExample {
    record EmployeeResponse(long id, String name, String email) {}
    ResponseEntity<EmployeeResponse> created(EmployeeResponse employee) {
        return ResponseEntity.created(URI.create("/employees/" + employee.id()))
            .body(employee);
    }
    ResponseEntity<Void> deleted() {
        return ResponseEntity.noContent().build();
    }
}
```

201 Created + Location identifies new resource, 204 No Content has no response body. ResponseEntity controls status/headers/body; returning plain DTO commonly defaults to 200. @ResponseStatus is useful for fixed status but less flexible for conditional results. Content negotiation still applies.

## Mapping and boundaries

Controller receives validated input; service checks business rules and maps domain state to response. Hand-written mapping is good for small DTOs; generated mapping can help larger APIs. Do not expose internal errors, passwords, security flags, audit fields or unbounded nested graphs. Use pagination/filter options for collection endpoints. Avoid mapping lazy relationships after transactional scope unless explicitly fetched.

## Interview answer

@RequestBody converts HTTP payload to typed Java input, DTOs define the public contract separate from entities, and ResponseEntity controls HTTP metadata. I use separate create/update/response DTOs and never rely on entity serialization to design the API.

See [validation](../validation-exception/validation-dto.md), [Employee lab](employee-api-lab.md).

## References

[Request body](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-methods/requestbody.html) · [ResponseEntity](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-methods/responseentity.html)
