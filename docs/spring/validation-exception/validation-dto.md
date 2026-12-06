# DTO Validation, Binding and Method Validation

## Jakarta Bean Validation

Add spring-boot-starter-validation. Boot 4 uses jakarta.validation, not javax.validation. Constraints are declarative; @Valid triggers cascade validation at a supported boundary. @Validated is Spring's annotation that can select groups or enable method validation in proxied service beans.

| Constraint | Meaning / caveat |
|---|---|
| @NotNull | Value cannot be null |
| @NotEmpty | String/collection/map/array not null and not empty |
| @NotBlank | String not null and at least one non-whitespace character |
| @Size | Length/size range; null usually valid |
| @Email | Email format; null valid, pair with required constraint |
| @Min / @Max, @Positive | Numeric range; null usually valid |
| @Past / @Future | Temporal constraint; use correct date/time semantics |
| @Pattern | Regex shape; null valid |
| @Valid | Cascade into nested object / elements where supported; not a constraint itself |

```java
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

record AddressRequest(@NotBlank String city) {}
record CreateEmployeeRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Email @Size(max = 254) String email,
    @NotNull @Valid AddressRequest address,
    @NotEmpty List<@NotBlank String> skills
) {}

@RestController
@RequestMapping("/validation-demo")
class EmployeeValidationController {
    @PostMapping
    String create(@Valid @RequestBody CreateEmployeeRequest request) {
        return "accepted";
    }

    @GetMapping("/{id}")
    String find(@PathVariable("id") @Positive long id) {
        return "employee " + id;
    }
}
```

The controller is illustrative (no persistence). Invalid nested address is rejected through cascade; @NotNull ensures there is an address to validate. Container element annotations validate list items; use @Valid on nested elements when needed.

## Which exception occurs?

| Input | Typical MVC exception |
|---|---|
| Malformed JSON, incompatible JSON type | HttpMessageNotReadableException |
| Invalid @Valid @RequestBody DTO, no immediate BindingResult | MethodArgumentNotValidException |
| Direct parameter/return constraints under built-in method validation (Framework 6.1+) | HandlerMethodValidationException |
| Path/query conversion failure | MethodArgumentTypeMismatchException or TypeMismatchException |
| Missing required query parameter | MissingServletRequestParameterException |

Class-level @Validated on a controller may route method validation through AOP instead of MVC built-in validation; remove it to use built-in MVC method validation where appropriate. Service-level method validation has its own proxy-based semantics and exceptions (often ConstraintViolationException). Handle both MVC validation exception types; return-value constraint failure is server-side (not client 400). BindingResult immediately after eligible bound arguments allows local handling; do not accidentally ignore errors.

## Business validation and groups

Use DTO constraints for independent shape checks. Use a service for duplicate emails, resource existence, authorization/state transitions. A database unique constraint is necessary for durable concurrent uniqueness. Groups select constraints for different workflows when justified; separate create/replace DTOs are often simpler.

For PATCH, distinguish omitted and explicit null if the format requires it, then validate the resulting full resource. A narrow status command may use @NotNull Boolean to require explicit true/false instead of defaulting primitive boolean to false.

## Interview answer

@NotBlank rejects null/empty/whitespace; @Email does not make a field required. @Valid cascades validation and triggers MVC request validation; @Validated supports groups and service method validation. I separate conversion errors, DTO validation and business failures and handle them consistently.

## References

[MVC validation](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-validation.html) · [Bean validation](https://docs.spring.io/spring-framework/reference/7.0/core/validation/beanvalidation.html) · [Boot validation](https://docs.spring.io/spring-boot/4.1/reference/io/validation.html)
