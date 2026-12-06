# Consistent Error Responses and ProblemDetail

## Why an error contract?

Clients need predictable status, stable error codes and safe field errors. Avoid returning a success status with an error message. RFC 9457 Problem Details defines standard members type, title, status, detail, instance and extensible fields. A custom JSON contract can also work when consistently documented.

Example domain failure (illustrative):

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Employee 42 not found",
  "instance": "/employees/42",
  "code": "EMPLOYEE_NOT_FOUND"
}
```

type can be a stable problem-type URI; instance identifies an occurrence/resource as appropriate; actual HTTP status remains authoritative. Do not leak rejected values that may contain credentials or sensitive data, stack traces, SQL or internal class names.

## Field-level validation errors

Use a list rather than a map if multiple constraints may fail on one field. Cross-field violations may have no field path; preserve object-level errors where needed. This example chooses field/name and safe constraint message only.

```java
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
class ValidationAdvice {
    record FieldViolation(String field, String message) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        List<FieldViolation> violations = e.getBindingResult().getFieldErrors()
            .stream().map(f -> new FieldViolation(f.getField(), "Invalid value"))
            .toList();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setProperty("code", "INVALID_REQUEST");
        problem.setProperty("violations", violations);
        return problem;
    }
}
```

For more helpful user messages, expose approved constraint messages that do not include secret values or internal implementation. This small example covers field violations only; production also handles global errors and method validation. Framework may supply instance from request path. Use application/problem+json when supported by content negotiation.

## Interview answer

I return correct HTTP status plus a standardized error shape, preferably ProblemDetail with a stable code and safe details. Validation errors include field/object violations; logs carry correlation ID and internal diagnostics without exposing sensitive data.

See [global advice](global-exception-handler.md), [status codes](http-status-codes.md).

## References

[Spring error responses](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-ann-rest-exceptions.html) · [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)
