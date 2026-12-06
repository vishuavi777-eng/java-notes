# Spring MVC and REST APIs — Deep Preparation

[Updated canonical lessons](../../spring/rest-api/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Compact interview notes](compact.md) · [Request flow diagrams](diagrams.md)

## 1. How Spring MVC handles a request

Follow `POST /employees` with a JSON request body through a Spring Boot application that uses Spring MVC.

1. **Servlet container.** The embedded server, such as Tomcat, receives the request. Servlet filters can run before the request reaches Spring MVC. A filter can also finish the response early.
2. **DispatcherServlet.** Spring MVC's front controller coordinates the request. It asks a `HandlerMapping` to find a handler that matches the path and HTTP method. Headers and media types can also affect the match.
3. **Handler adapter.** The adapter knows how to call the selected controller method. Argument resolvers read path values, query parameters, and other inputs. For `@RequestBody`, an HTTP message converter reads the body. A JSON converter commonly uses Jackson to create the Java request object.
4. **Validation and controller.** For a `@Valid @RequestBody` argument, Spring checks the object before entering the controller method. The controller then calls the service, which checks business rules and uses a repository when it needs stored data.
5. **Response.** The controller can return a DTO or a `ResponseEntity` with the status and headers. A message converter writes an appropriate representation, such as JSON, into the HTTP response. If Spring MVC catches an exception during request handling, it can ask an exception resolver to select an error response instead.

[DispatcherServlet processing](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet/sequence.html) · [Request mapping](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html) · [Request body conversion](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestbody.html)

## 2. Controller, service, repository, and DTO

`@Controller` lets a method return a view name for a page. You can add `@ResponseBody` to a method to write its return value to the response body. `@RestController` combines those annotations so response-body handling is the default for the controller. `ResponseEntity<T>` lets you set the HTTP status and headers as well as the body. [Spring MVC controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann.html) · [ResponseEntity](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/responseentity.html)

Keep HTTP work in the controller, business rules in the service, and data access in the repository. The controller can select the status and `Location` header after the service has created an employee. The service owns rules such as whether an email may be used twice. In a database-backed implementation, enforce uniqueness in the database too, because two requests can pass an application check at the same time.

A **data transfer object (DTO)** defines what the client can send or receive. A create request may accept a name and email while the server generates the ID. A separate response DTO exposes the fields clients need. This gives you control over private fields, relationships, and changes to the database model. [Existing DTO and entity notes](../../spring/rest-api/request-response-dto.md)

## 3. Routes, inputs, and media types

- **`@PathVariable`** reads part of a path such as the employee ID in `/employees/{id}`.
- **`@RequestParam`** can read a query parameter for filtering, sorting, or pagination. A missing required parameter or a value that cannot be converted to the requested type normally causes HTTP 400.
- **`@RequestBody`** reads the request body into a Java object. Use it with a DTO that describes the input.
- **`Content-Type`** describes the format of a body being sent. **`Accept`** tells the server which response formats the client can read. A route can use `consumes` to restrict request formats and `produces` to declare supported response formats.

If the request uses a format the endpoint does not support, Spring can return **415 Unsupported Media Type**. If the client only accepts formats the server cannot produce, Spring can return **406 Not Acceptable**. A JSON payload with broken syntax usually produces **400 Bad Request**, because the converter cannot read it. This happens before validation checks the DTO. [Request mapping and media types](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html) · [HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110)

## 4. HTTP methods and status codes

A REST API gives resources URLs and uses HTTP methods to describe the requested action. Requests are stateless when the server can handle each request using its contents and current resource state. The database can still store employees between requests. [REST constraints](https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm)

| Method | What the client asks for | Common successful response |
| --- | --- | --- |
| GET | Read a resource or collection. | 200 with the result. Use an empty list for a collection with no results. |
| POST | Process the submitted body. For a collection endpoint, commonly create a resource. | 201 and a `Location` header when this API creates an employee. |
| PUT | Set the target resource to the state described by the request. | 200 with the result or 204 with an empty body. 201 if the API allows PUT to create the target and does so. |
| PATCH | Apply the changes described by the patch document. | 200 with the result or 204 with an empty body. |
| DELETE | Remove the target resource's association with its URI. | 204 for a completed deletion with no response body. |

**Safe** means the client asks for a read-only operation. **Idempotent** means repeating the same request has the same intended effect as sending it once. GET is safe and idempotent. PUT and DELETE are idempotent. A second DELETE can return 404 and still have the same intended effect, because the resource stays deleted. POST and PATCH carry no general idempotency guarantee. A particular patch that sets a field to a fixed value can be idempotent. A patch that increases a number by one has a different effect each time. [HTTP methods and idempotency](https://www.rfc-editor.org/rfc/rfc9110) · [PATCH semantics](https://www.rfc-editor.org/rfc/rfc5789)

For a PATCH API, document the patch format and define what a missing field and an explicit null mean. With JSON Merge Patch, omission leaves a field alone and null removes it. An ordinary DTO with nullable fields can lose that distinction. Validate the final resource after applying the patch so that a partial request cannot leave it in an invalid state. When simultaneous edits matter, an `ETag` and `If-Match` can let the server reject a write based on an old version with HTTP 412. [JSON Merge Patch](https://www.rfc-editor.org/rfc/rfc7396) · [HTTP conditional requests](https://www.rfc-editor.org/rfc/rfc9110)

Common errors in an Employee API are 400 for bad input, 404 for a missing employee, 409 when a request conflicts with current state, and 500 for an unexpected server error. A status such as 409 for an email that already exists is an API design choice. Document it and keep the response shape consistent. [HTTP status codes](https://www.rfc-editor.org/rfc/rfc9110)

## 5. Validation and exception handling

Put input rules on the request DTO, such as `@NotBlank` for a required name and `@Email` for email format. Pair `@Email` with a required-value constraint when the field is required. Put `@Valid` on the controller argument to trigger bean validation, and use it on nested DTO fields where validation should continue into a child object. `@Validated` can select validation groups. Add a validation provider, commonly through `spring-boot-starter-validation` in a Boot app. Keep rules that depend on current application or database state in the service. [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) · [Spring Boot validation](https://docs.spring.io/spring-boot/reference/io/validation.html)

An invalid `@Valid @RequestBody` can raise `MethodArgumentNotValidException`. Constraints placed directly on controller parameters can instead trigger Spring MVC method validation and raise `HandlerMethodValidationException`. Malformed JSON has a different cause, such as `HttpMessageNotReadableException`, because the message converter failed before it could supply a DTO. Separate these cases if clients need to fix different problems. [Spring MVC validation exceptions](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)

### Who handles the exception?

`@ExceptionHandler` maps an exception to an HTTP response. Spring MVC checks matching handlers on the controller first, then looks at applicable controller advice. `@RestControllerAdvice` lets you share that mapping across controllers and write the result to the response body. If several advice beans can handle the exception, order matters. Use explicit `@Order` values when there is intentional overlap. A match on a higher-priority advice can take precedence over a match on lower-priority advice. An exception that stops the request in a servlet filter before MVC needs handling at that boundary. [Controller advice](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html) · [Exception matching](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html)

`ProblemDetail` provides fields such as `status`, `title`, and `detail`. You can add field errors as an extension. `ResponseEntityExceptionHandler` is a useful base class for handling Spring MVC exceptions in a consistent format. Return a message the caller can act on. Keep stack traces and sensitive details in server-side diagnostics. [Spring MVC REST error responses](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html)

## 6. Worked example — Create and read an employee

Save this example as `EmployeeApiApplication.java` under `src/main/java/com/example/employee` in a Spring Boot 4.1 application with `spring-boot-starter-webmvc` and `spring-boot-starter-validation`. The service keeps records in memory so you can run the endpoints without a database. It uses a synchronized check and save for the example's duplicate-email rule.

~~~java
package com.example.employee;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@SpringBootApplication
public class EmployeeApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeApiApplication.class, args);
    }
}

record CreateEmployeeRequest(@NotBlank String name, @NotBlank @Email String email) {}
record EmployeeResponse(long id, String name, String email) {}
record FieldIssue(String field, String message) {}

@RestController
@RequestMapping("/employees")
class EmployeeController {
    private final EmployeeService service;

    EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping(consumes = "application/json")
    ResponseEntity<EmployeeResponse> create(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse employee = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(employee.id()).toUri();
        return ResponseEntity.created(location).body(employee);
    }

    @GetMapping("/{id}")
    EmployeeResponse get(@PathVariable("id") long id) {
        return service.get(id);
    }
}

@Service
class EmployeeService {
    private final Map<Long, EmployeeResponse> employees = new HashMap<>();
    private long nextId = 1;

    synchronized EmployeeResponse create(CreateEmployeeRequest request) {
        boolean emailExists = employees.values().stream()
                .anyMatch(employee -> employee.email().equals(request.email()));
        if (emailExists) {
            throw new DuplicateEmployeeEmail();
        }
        EmployeeResponse employee = new EmployeeResponse(nextId++, request.name(), request.email());
        employees.put(employee.id(), employee);
        return employee;
    }

    synchronized EmployeeResponse get(long id) {
        EmployeeResponse employee = employees.get(id);
        if (employee == null) {
            throw new EmployeeNotFound();
        }
        return employee;
    }
}

class DuplicateEmployeeEmail extends RuntimeException {}
class EmployeeNotFound extends RuntimeException {}

@RestControllerAdvice
class EmployeeErrors extends ResponseEntityExceptionHandler {
    @ExceptionHandler(EmployeeNotFound.class)
    ProblemDetail missingEmployee() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Employee was not found.");
    }

    @ExceptionHandler(DuplicateEmployeeEmail.class)
    ProblemDetail duplicateEmail() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email is already in use.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, "Check the request fields.");
        problem.setProperty("errors", exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldIssue(error.getField(), error.getDefaultMessage()))
                .toList());
        return handleExceptionInternal(exception, problem, headers, status, request);
    }
}
~~~

Send one create request after starting the application.

~~~bash
curl -i http://localhost:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha","email":"asha@example.com"}'
~~~

Use the same endpoint and returned URI to trace the outcomes.

| Request | What happens |
| --- | --- |
| First valid POST | The controller returns 201 with a `Location` header and the new employee's JSON. A GET to that URI returns 200. |
| POST with a blank name | DTO validation fails before the controller runs. The advice returns 400 with a field error. |
| POST with broken JSON | The converter fails before a DTO is available. The base exception handler returns 400. |
| Repeat the valid POST with the same email | The service detects the conflict. The advice returns 409. |
| GET for an ID that was never created | The service reports a missing employee. The advice returns 404. |

## Explain it aloud

> DispatcherServlet finds the controller method for the path and HTTP method. Spring converts JSON to a request DTO and checks its validation rules. The controller calls the service for the business work. It returns 201 and the new resource URI when an employee is created. When the input is invalid or the service reports a conflict, controller advice can return an error response with the right status.
