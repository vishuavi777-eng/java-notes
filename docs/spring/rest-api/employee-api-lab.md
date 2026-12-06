# Hands-on Employee REST API Lab (Java 17 / Boot 4.1.0)

## Goal and setup

Build a small API that creates, lists, finds, replaces, changes active status and deletes employees. The lab uses in-memory storage to focus on Spring MVC, dependency injection, validation and errors before introducing JPA. It is not the actual Employee/Task microservices or production-ready persistence.

[Complete runnable source project on the review branch](https://github.com/vishuavi777-eng/java-notes/tree/docs/technical-refactoring/examples/spring-employee-api)

| File | Responsibility |
|---|---|
| pom.xml | Boot 4.1.0 parent, Java 17, webmvc and validation starters |
| EmployeeApplication.java | App startup, @Bean factory, DTOs, service, controller and advice |
| EmployeeStore.java | Immutable employee records, synchronized in-memory store and domain exceptions |
| application.properties | Loopback-only server and MVC ProblemDetail |
| checks/EmployeeStoreCheck.java | Standalone pure Java assertions including concurrent duplicate writes |

Prerequisites: JDK 17+, Maven 3.6.3+, dependency access. From the cloned review branch:

```bash
cd examples/spring-employee-api
mvn spring-boot:run
```

Or use mvn package and java -jar target/spring-employee-api-lab-0.0.1-SNAPSHOT.jar. The project does not include Maven Wrapper; if adding a wrapper for your own project use the checked-in ./mvnw there.

The application binds to 127.0.0.1:8080. If the port is occupied change it with --server.port or SERVER_PORT. This is a local no-auth lab; never expose it publicly. No secrets or database credentials required.

## Trace the beans

Source app registers EmployeeStore through @Bean. Component scan discovers EmployeeService, EmployeeController and EmployeeExceptionAdvice. Constructor injection supplies the store to service and service to controller. Store's synchronized methods protect all in-memory shared state within this single process. Employee records are immutable; snapshots cannot be modified by callers. A real DB still requires a unique constraint and appropriate transactions.

The important controller pattern (excerpt from complete project):

```java
@PostMapping
ResponseEntity<EmployeeApplication.EmployeeResponse> create(
        @Valid @RequestBody EmployeeApplication.CreateEmployeeRequest request) {
    var employee = service.create(request);
    return ResponseEntity.created(URI.create("/employees/" + employee.id())).body(employee);
}
```

Before the method runs, MVC converts JSON to DTO and validates it. The service handles the use case, store allocates id and normalizes email, then response DTO maps fields. Advice converts NotFound to 404 and DuplicateEmail to 409. Boot's standard ProblemDetail handling deals with other MVC errors; field validation uses a higher-priority explicit handler.

## Exercise the API

Run against a fresh local instance, using sample data only. These are commands to run after starting the lab, with expected responses (not observed HTTP test results in this documentation environment).

### Create

```bash
curl -i -X POST http://127.0.0.1:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha","email":"asha@example.com"}'
```

Expected HTTP 201, Location: /employees/1, body:

```json
{"id":1,"name":"Asha","email":"asha@example.com","active":true}
```

### List and get

```bash
curl -i http://127.0.0.1:8080/employees
curl -i http://127.0.0.1:8080/employees/1
```

Expected: 200, JSON array then single employee. Empty list returns [] rather than 404.

### Replace (PUT)

```bash
curl -i -X PUT http://127.0.0.1:8080/employees/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha Patil","email":"asha@example.com","active":true}'
```

Expected: 200, updated employee. This API does not create missing IDs on PUT. All editable fields required.

### Modify only active state (PATCH)

```bash
curl -i -X PATCH http://127.0.0.1:8080/employees/1/active \
  -H 'Content-Type: application/json' \
  -d '{"active":false}'
```

Expected: 200, unchanged name/email and active false. Explicit Boolean required. This is a narrow status command, not general JSON Merge Patch. Repeating the same request sets the same state.

### Errors

| Request | Expected status / contract |
|---|---|
| POST with blank name or malformed email | 400, INVALID_REQUEST and violations |
| POST same email again (case-normalized) | 409, DUPLICATE_EMAIL |
| GET missing employee | 404, EMPLOYEE_NOT_FOUND |
| PATCH without active | 400 |
| POST malformed JSON | 400, standard MVC problem |
| Unsupported Content-Type for JSON body | 415 |
| DELETE /employees/1 | 204 with no body |
| GET /employees/1 after deletion | 404 |

```bash
curl -i -X POST http://127.0.0.1:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"","email":"not-an-email"}'
curl -i -X DELETE http://127.0.0.1:8080/employees/1
```

## What to test next

- Start with no employees; create, list, read, replace, patch, duplicate and delete.
- Test blank/null/invalid fields, malformed JSON, media type and missing ID.
- Verify response statuses, Location and error codes. A separate [Spring testing module](../testing/index.md) will cover MVC/integration assertions.
- Replace EmployeeStore with a repository and real transaction boundary in the JPA milestone.
- Add authentication and authorization only in the security milestone.

The included EmployeeStoreCheck runs without Spring and verifies core business behavior, including two simultaneous creates with same email. This check passed in the documentation environment using Java 21 targeting Java 17. The full Spring app and curl sequence still require Maven dependencies and a local runtime; no live HTTP build/run was performed here.

## Interview explanation

I built a layered API on Spring Boot. Startup registers and wires controller, service and store. DispatcherServlet resolves requests, the converter binds DTOs, Jakarta Validation rejects bad inputs; the service performs business work and returns a response DTO. Controller advice translates domain failures to HTTP problem details. I keep request state out of singleton beans and enforce durable constraints when adding persistence.

## References

[Boot first application](https://docs.spring.io/spring-boot/4.1/tutorial/first-application/index.html) · [MVC validation](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-validation.html) · [HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110)
