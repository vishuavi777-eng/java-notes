# Template Method Pattern

## Definition

Defines a fixed algorithm skeleton in a superclass and delegates selected steps to subclass hooks.

## Why It Matters

Reuse a stable workflow order without duplicating the shared algorithm.

## Core Example

~~~java
abstract class ReportJob {
    final String run() {
        String raw = load();
        String report = transform(raw);
        save(report);
        return report;
    }
    protected abstract String load();
    protected abstract String transform(String raw);
    protected void save(String report) { System.out.println(report); }
}
~~~

## Common Traps

- Inheritance couples subclasses to the workflow and hook order.
- Make invariants non-overridable; avoid calling overridable methods from constructors.
- Spring JdbcTemplate uses template/callback ideas, not necessarily GoF inheritance.

## Interview Answer

Template Method fixes the workflow and lets subclasses implement variable steps. When behavior changes independently or must be composed at runtime, I prefer Strategy.

## Quick Revision

- Fixed workflow, variable steps.
- Inheritance trade-off.
- Use Strategy for runtime composition.

## Deep Dive

### Template Method vs Strategy

Template Method uses an inheritance hook; Strategy passes behavior through composition. A report pipeline can always read, transform, validate and write, while CSV and JSON subclasses implement variable transformation. A final run method guarantees ordering; errors and cleanup still need try/finally or try-with-resources where resources are opened. Spring JdbcTemplate centralizes resource handling and passes callbacks, which is a template/callback idiom rather than exact GoF subclassing.
