# Request Mapping, HTTP Methods and Idempotency

## Mapping and input binding

@RequestMapping can combine a class-level resource path with method-level mappings. @GetMapping, @PostMapping, @PutMapping, @PatchMapping and @DeleteMapping constrain HTTP method. Mapping can also constrain params, headers, consumes and produces.

```java
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
class EmployeeLookupController {
    @GetMapping("/{id}")
    String byId(@PathVariable("id") long id,
                @RequestParam(name = "includeTasks", defaultValue = "false") boolean includeTasks) {
        return "employee " + id + ", tasks=" + includeTasks;
    }
}
```

GET /employees/7?includeTasks=true returns illustrative text. A path variable identifies a resource; query parameters represent options/filtering. @RequestHeader binds a header, @RequestBody converts request body, @ModelAttribute binds form/query fields, @RequestPart handles multipart parts. Explicit parameter names avoid dependence on compiler parameter metadata. Type conversion failures generally result in 400.

## HTTP methods

| Method | Intent | Safe? | Idempotent? | Typical success |
|---|---|---|---|---|
| GET | Read | Yes | Yes | 200 |
| POST | Process/create | No | Not guaranteed | 201 for creation |
| PUT | Replace target representation | No | Yes | 200/204, or 201 if created |
| PATCH | Apply partial change | No | Not guaranteed | 200/204 |
| DELETE | Remove target association | No | Yes | 204 |

Idempotent means same intended effect on server state after repeated identical request, not necessarily same status. DELETE may return 204 then 404; resource remains deleted. POST can implement idempotency key semantics, PATCH setting a fixed value can be idempotent while increment patch is not. Safe methods should not perform state-changing business actions merely because GET is easy to call.

## PUT vs PATCH

PUT expects a full replacement representation for this API. PATCH applies a documented patch format. For JSON Merge Patch, omission leaves field unchanged while null requests removal; ordinary nullable DTO cannot distinguish both without extra representation. Validate final resource after patch, not just fields present. Avoid overwriting hidden/server-owned fields. If concurrent edits matter use versioning or ETag/If-Match (412 on failed precondition).

The [Employee API lab](employee-api-lab.md) uses a narrow active-status PATCH command with explicit required field; it does not claim general JSON Merge Patch support.

## Content negotiation and errors

Content-Type describes sent body; Accept lists response media preferences. consumes restricts accepted content types, produces restricts response media. Unsupported body type -> 415; unacceptable response format -> 406; malformed JSON/type mismatch -> 400. Wrong method for known path can return 405 with Allow; absent route -> 404.

## Interview answer

Mappings select controller method by path, HTTP method and other constraints. GET is safe/idempotent, PUT replaces state, PATCH applies changes and DELETE is idempotent. I define request/response formats, correct statuses, validation and concurrency behavior rather than using GET/POST for everything.

## References

[Request mapping](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-requestmapping.html) · [HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110) · [PATCH](https://www.rfc-editor.org/rfc/rfc5789) · [Merge patch](https://www.rfc-editor.org/rfc/rfc7396)
