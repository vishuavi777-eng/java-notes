# Global Exception Handling and Controller Advice

## How exception resolution works

DispatcherServlet sends MVC failures to HandlerExceptionResolver chain. @ExceptionHandler can be local to a controller or shared via @ControllerAdvice. @RestControllerAdvice combines controller advice with response-body semantics.

A local controller exception handler takes precedence over applicable advice. Advice beans are ordered; a higher-priority advice may match a cause before lower-priority advice matches root. Within a handler selection, exception specificity matters; avoid broad overlapping handlers without deliberate ordering. Advice can be scoped by package, type or annotation.

```java
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

class EmployeeNotFoundException extends RuntimeException {
    EmployeeNotFoundException(long id) { super("Employee " + id + " not found"); }
}

@RestControllerAdvice
class EmployeeExceptionAdvice {
    @ExceptionHandler(EmployeeNotFoundException.class)
    ProblemDetail missing(EmployeeNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND, e.getMessage());
        problem.setProperty("code", "EMPLOYEE_NOT_FOUND");
        return problem;
    }
}
```

A service throws domain exception without knowing HTTP; advice maps it to a response. ProblemDetail return supports RFC 9457 response rendering. Only return messages explicitly designed for clients, not raw SQL/stack traces.

## Built-in MVC errors

ResponseEntityExceptionHandler is a convenient base class for standard MVC exceptions; extend it to customize field errors, error titles/headers etc. For Boot, spring.mvc.problemdetails.enabled=true enables built-in ProblemDetail handling. If providing own advice that handles standard MVC errors, account for advice precedence and avoid duplicating/overlapping handlers unintentionally.

Handle MethodArgumentNotValidException and HandlerMethodValidationException distinctly as needed (the latter can represent return-value server failures). Do not use catch-all Exception handler that converts malformed requests, missing mappings or security failures into 500. Keep unexpected internal errors sanitized and log with correlation ID.

## Filter and security boundary

An exception in a servlet filter before DispatcherServlet generally does not reach MVC advice. Spring Security uses AuthenticationEntryPoint / AccessDeniedHandler for security errors when configured. Boot/container error handling can apply to unhandled errors. Async request failures need their supported dispatch/error handling, not assumptions about original thread.

## Interview answer

Global advice centralizes HTTP error mapping for MVC. Local handlers are checked first; advice order and exception specificity matter. I return consistent ProblemDetail, keep domain exceptions separate from HTTP, and preserve status for built-in validation/conversion errors. Filter/security exceptions have a different boundary.

See [error response contract](custom-error-response.md) and [Employee API lab](../rest-api/employee-api-lab.md).

## References

[Exception handlers](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-exceptionhandler.html) · [Controller advice](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-advice.html) · [Problem details](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-ann-rest-exceptions.html)
