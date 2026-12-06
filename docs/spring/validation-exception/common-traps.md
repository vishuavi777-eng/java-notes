# Validation and Exception Handling — Interview Traps

| Trap | Correct approach |
|---|---|
| Add constraints without validation trigger | Use @Valid/@Validated at supported boundary and validation provider |
| @Email implies required | Pair with @NotBlank if required |
| @Valid means not null | Add @NotNull separately where needed |
| All failures are MethodArgumentNotValidException | Distinguish conversion, binding, direct method constraints and business errors |
| Controller advice catches filter exceptions | MVC advice resolves MVC failures; use filter/security boundary |
| @ExceptionHandler(Exception.class) makes all errors consistent | Broad catch may override framework handling and turn valid 4xx into misleading 500 |
| Business uniqueness checked only in service | Enforce durable unique constraint and handle concurrent conflict |
| Return entity/input DTO exposing internal fields | Separate request and response contracts |
| Nullable PATCH DTO perfectly distinguishes absence/null | Document patch format; preserve distinction where required |
| Log full request/exception to client | Safe errors, correlation ID, internal logs only |

## Request diagnostic sequence

1. Check path + method + request media type and Accept.
2. Check conversion (JSON syntax/types).
3. Check validation provider, constraints, @Valid cascade and method validation type.
4. Check service/domain and persistence errors.
5. Check local handler/advice precedence and HTTP status/response media type.
6. Check whether failure occurred outside MVC (filter/security or container).

Test positive request, malformed JSON, missing/blank field, invalid email, unknown employee, duplicate email, unsupported media type and error shape. Do not assume validation annotation itself prevents invalid method calls in plain Java tests.

See [Employee lab](../rest-api/employee-api-lab.md), [DTO validation](validation-dto.md), [global exception handler](global-exception-handler.md).

## References

[MVC validation](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-validation.html) · [Exception resolution](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-servlet/exceptionhandlers.html)
