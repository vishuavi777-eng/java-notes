# Chain of Responsibility Pattern

## Definition

Passes a request through ordered handlers until someone handles or stops it; an all-pass processing pipeline is a common variation.

## Why It Matters

Compose authentication, validation and business policies without one large method.

## Core Example

~~~java
interface TaskCheck { void validate(TaskRequest request); }
final class ValidationChain {
    private final List<TaskCheck> checks;
    ValidationChain(List<TaskCheck> checks) { this.checks = List.copyOf(checks); }
    void validate(TaskRequest request) {
        for (TaskCheck check : checks) check.validate(request);
    }
}
~~~

## Common Traps

- Specify first-handler-wins vs all-handlers-run.
- Ordering, short circuit and default unhandled behavior must be explicit.
- Avoid partial persistent side effects before a later validator rejects.

## Interview Answer

Chain of Responsibility decouples sender from ordered handlers. Each handles, forwards or rejects; I make the pipeline order and termination explicit.

## Quick Revision

- Ordered handlers.
- Explicit continuation and stop.
- Keep validation pure where possible.

## Deep Dive

### Filter chain and validation

A servlet filter may execute before and after calling chain.doFilter; security filters use ordered interception and can short-circuit. For task assignment, validate request, require permission and check eligibility; then atomically commit. Pure validators should not silently change persistent state. A chain of independent checks is simpler than linked handlers if every check must run. See [security request flow](../spring/security/security-filter-chain.md).
