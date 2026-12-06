# Spring MVC and REST APIs — Compact Interview Notes

[Updated canonical lessons](../../spring/rest-api/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Deep preparation notes](deep.md) · [Request flow diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Spring MVC request flow

In a Spring MVC app, a servlet server such as Tomcat receives the request. Filters can inspect it before it reaches Spring MVC. **DispatcherServlet** is the main servlet that runs the MVC flow. It uses a **handler mapping** to find the controller method and a **handler adapter** to call it.

Before calling the controller, Spring reads the method's inputs. An HTTP message converter can turn the JSON body into a Java object. Spring can then check the object's validation rules. The controller calls the service, and Spring uses a message converter again to write the result as JSON. If an error happens during MVC handling, Spring can use an exception handler to turn it into an HTTP response.

## Controllers and layers

`@Controller` can return a view name for a web page. `@RestController` includes `@ResponseBody`, so Spring writes method results into the response body by default. Use `ResponseEntity` when your code needs to set the status or headers as well as the body.

The **controller** handles HTTP input and output. The **service** owns business rules. The **repository** reads and writes stored data. A **DTO** defines the data the client can send or receive. A create request can accept a name and email while the server decides the ID. A response DTO lets the API choose what to expose and keeps its contract separate from the database entity.

## Request mapping and JSON

Use `@RequestMapping` for a shared path and annotations like `@GetMapping` and `@PostMapping` to map a method to a specific endpoint. `@PathVariable` reads a value from the path, usually an ID. `@RequestParam` reads a request parameter, such as a filter or page number from the query string. `@RequestBody` reads the request body.

`Content-Type` tells the server what format the client sent. `Accept` tells the server which response formats the client can read. Spring can use `consumes` and `produces` to declare these formats on a route. Invalid JSON usually gives **400**. An unsupported body format can give **415**. If the server cannot produce a format the client accepts, it can return **406**.

## REST methods and updates

REST APIs usually give resources clear URLs and use HTTP methods to describe the requested action. A stateless API request carries the information the server needs to handle it. The application can still keep resource data in a database.

- **GET** reads a resource or collection.
- **POST** submits data for processing. It is commonly used to create a resource in a collection.
- **PUT** sets the full state of the resource at the target URL. Some APIs also allow it to create a resource at that URL.
- **PATCH** applies a set of changes to a resource. Define what a missing field and an explicit null mean. Check that the resource still follows its rules after the changes.
- **DELETE** removes the resource at the target URL.

A **safe** method asks for a read-only action. An **idempotent** method has the same intended effect when the same request is repeated. GET is safe and idempotent. PUT and DELETE are idempotent. Two DELETE calls can return different status codes while leaving the resource deleted. The effect of repeating a PATCH depends on what the patch does.

## HTTP status codes

- **200 OK** returns a successful result. A collection with no matches usually returns 200 with an empty list.
- **201 Created** is used after a new resource is created. A `Location` header tells the client where to find it.
- **204 No Content** means the action succeeded and the response has no body.
- **400 Bad Request** can mean invalid input or broken JSON. **404 Not Found** can mean the requested employee is missing. **409 Conflict** can mean an email is already in use.
- **401 Unauthorized** means valid authentication is required. **403 Forbidden** means the server refuses the action, such as when the caller lacks the required permission.
- **500 Internal Server Error** is for an unexpected error in the application. Send a clear message to the client and keep technical details in server logs.

## Validation and business rules

Put request rules such as `@NotBlank` and `@Email` on the DTO. Use `@Valid` on the controller argument to tell Spring to check those rules. Use `@Validated` when you need to select a group of rules. Include a Bean Validation provider, commonly through `spring-boot-starter-validation`. For a required email, use both `@NotBlank` and `@Email`. One checks that the field has a value, and the other checks its format.

Spring checks DTO rules before it calls the controller. An invalid request body DTO can raise `MethodArgumentNotValidException`. Broken JSON fails earlier because Spring cannot read it into a DTO. Keep rules such as whether an employee email is already in use in the service, because they depend on the current data.

## Global exception handling

Use `@ExceptionHandler` to turn an exception into an HTTP response. Spring MVC checks for a matching handler on the controller before checking global advice. Use `@RestControllerAdvice` to share handlers across controllers. If two advice classes can handle the same exception, set their order clearly when the overlap is intentional.

A consistent error body helps clients understand what went wrong. Spring's `ProblemDetail` can hold the status, a short title, and a message. For validation, you can also return field names and messages that tell the user what to fix. Use the real HTTP status for the error.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What happens when POST /employees reaches Spring MVC?"

    DispatcherServlet finds the controller method. Spring reads the JSON into a DTO and checks its validation rules. The controller calls the service. If an employee is created, the controller can return 201 with the new URL and the employee's JSON.

    **Follow-up** — At what point can malformed JSON stop the request?

??? question "2. Why do you use a DTO for the request and response?"

    A request DTO says what the client is allowed to send. A response DTO says what the API returns. I can change how data is stored and keep the same API fields.

    **Follow-up** — Which fields would you keep out of an employee creation request?

??? question "3. What is the difference between PUT and PATCH?"

    PUT sends the full state the resource should have. PATCH sends changes to apply to part of the resource. In a PATCH API, I would document how to handle missing fields and null values.

    **Follow-up** — Can a PATCH be safe to repeat? What does it depend on?

??? question "4. Which statuses would you use for create, missing employee, and duplicate email?"

    I'd use 201 with a Location header after creation, 404 when an employee is missing, and 409 when a create request conflicts with an existing email.

    **Follow-up** — What would you return when an employee list is empty?

??? question "5. What is the difference between Content-Type and Accept?"

    Content-Type says what the body contains. Accept lists the response formats the client can read. A server can return 415 when it cannot read the submitted format and 406 when it cannot return any acceptable format.

    **Follow-up** — A client sends application/json with broken JSON. Which status fits?

??? question "6. Where should you validate an employee's email?"

    I'd check that the email is present and has a valid format on the request DTO. I'd check whether it is already in use in the service, and enforce uniqueness in the database so concurrent requests cannot create duplicates.

    **Follow-up** — What does `@Valid` do on the request body parameter?

??? question "7. What happens if two global exception handlers match?"

    Spring checks a matching controller handler first. For global handlers, it checks controller advice in order. I'd use explicit order for any intended overlap and keep each handler focused on the errors it owns.

    **Follow-up** — What fields would you include in a validation error response?

??? question "8. Is DELETE idempotent if the second call returns 404?"

    Yes. In both cases the resource ends up deleted. Idempotency is about the intended effect on the resource. The status code can change between calls.

    **Follow-up** — Why can an automatic retry of POST create a duplicate?
