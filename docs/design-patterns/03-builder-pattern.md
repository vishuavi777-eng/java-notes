# Builder Pattern

## Definition

Separates complex construction steps from the final object. A fluent builder with validation is a common Java variation.

## Why It Matters

Avoid telescoping constructors, ambiguous positional parameters and partially initialized domain objects.

## Core Example

~~~java
record TaskRequest(String title, int priority, List<String> tags) {
    TaskRequest {
        if (title == null || title.isBlank() || priority < 0)
            throw new IllegalArgumentException();
        tags = List.copyOf(tags);
    }
    static final class Builder {
        private final String title;
        private int priority = 0;
        private final List<String> tags = new ArrayList<>();
        Builder(String title) { this.title = title; }
        Builder priority(int value) { priority = value; return this; }
        Builder tag(String value) { tags.add(value); return this; }
        TaskRequest build() { return new TaskRequest(title, priority, tags); }
    }
}
~~~

## Common Traps

- Fluent setters alone are not immutability.
- Validate invariants and copy mutable collections at construction.
- Keep required inputs explicit; builders add code for tiny objects.

## Interview Answer

Use a builder for many optional settings or staged construction. I make the resulting object valid and immutable at build time, not by merely making methods fluent.

## Quick Revision

- Required parameters + optional named steps.
- Validate at build.
- Defensive copies for immutable product.

## Deep Dive

### Fluent construction and reuse

~~~java
TaskRequest request = new TaskRequest.Builder("Review ticket")
    .priority(2).tag("customer").build();
~~~

The record copies tags defensively. Mutating the builder afterward does not mutate the product. A builder is usually mutable and not thread-safe; do not share it across requests. GoF Builder can separate a director from builder variants to construct different representations. StringBuilder is fluent accumulation, not the same immutable product idiom; Lombok @Builder generates construction boilerplate but does not enforce every invariant automatically. See [Prototype](15-prototype-pattern.md).
