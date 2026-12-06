# Controller and RestController

## Controller vs RestController

@Controller is a scanned MVC component. Its usual String return can represent a logical view name. @ResponseBody tells MVC to write return value through an HTTP message converter. @RestController combines @Controller and @ResponseBody: response-body handling is default for methods. It does not guarantee JSON; media negotiation and converter support determine representation.

```java
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@Controller
class PageController {
    @GetMapping("/employees-page")
    String employeesPage() { return "employees"; } // view needs template/view resolver

    @GetMapping("/plain")
    @ResponseBody
    String plain() { return "hello"; }
}

@RestController
class ApiController {
    record Status(String state) {}

    @GetMapping("/api/status")
    Status status() { return new Status("ok"); }
}
```

With compatible configured converters, /api/status returns an object representation (commonly JSON). A view endpoint requires a configured view technology and corresponding template; it is not part of the REST lab.

## Thin controller

Controller binds path/query/body, triggers validation, delegates to service and chooses status/headers. Business rules belong in services. Repository handles persistence. Do not call remote clients or implement multi-entity business transactions directly in HTTP controller.

Default singleton controllers serve concurrent requests. Do not store mutable current employee/request fields in a controller. Use local variables or appropriate request-scoped context.

## Interview answer

@Controller is for MVC handlers, often views; @RestController defaults to writing return values to response body through converters. ResponseEntity also chooses status and headers. The controller delegates business decisions to a service and remains stateless.

See [DTOs and ResponseEntity](request-response-dto.md) and [request internals](dispatcher-servlet-and-request-flow.md).

## References

[Controller declaration](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann.html) · [ResponseEntity](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-methods/responseentity.html)
