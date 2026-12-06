# HTTP Status Codes and Error Semantics

## Common codes

| Code | Meaning in Employee API |
|---|---|
| 200 OK | Successful read/update with response |
| 201 Created | Resource created, Location header when appropriate |
| 204 No Content | Successful operation with no body |
| 400 Bad Request | Malformed JSON, invalid binding or validation |
| 401 Unauthorized | Authentication required/invalid; challenge when applicable |
| 403 Forbidden | Request understood but access denied |
| 404 Not Found | Missing route/resource (can also conceal forbidden resource) |
| 405 Method Not Allowed | Method unsupported for path; Allow header |
| 406 Not Acceptable | No acceptable response representation |
| 409 Conflict | Duplicate email/current-state conflict |
| 412 Precondition Failed | If-Match/version condition failed |
| 415 Unsupported Media Type | Request format unsupported |
| 422 Unprocessable Content | Semantically invalid content when defined by API contract |
| 429 Too Many Requests | Rate limit; Retry-After when appropriate |
| 500 Internal Server Error | Unexpected server failure |
| 502 / 503 / 504 | Gateway bad response, unavailable service, gateway timeout respectively |

Validation 400 is a common Spring MVC default; 422 is a legitimate explicit API design choice, not an automatic default. A repeated DELETE can return 404 while remaining idempotent. Never attach a body to 204. Do not use 401 for every business error or 500 for expected validation. Avoid retrying permanent client errors; consider idempotency and Retry-After for transient failures.

## Interview answer

I map failures according to HTTP semantics, not exception class names alone: invalid input 400, missing resource 404, state conflict 409, unexpected failure 500. Security and infrastructure errors have separate boundaries. Status is meaningful even when a client does not parse the error body.

See [global advice](global-exception-handler.md), [request mapping](../rest-api/request-mapping.md).

## References

[HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110) · [429](https://www.rfc-editor.org/rfc/rfc6585)
