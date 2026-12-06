# Try-with-Resources

## Why use it?

A try-with-resources statement closes AutoCloseable resources when leaving the block, including when the body fails. It provides predictable cleanup without manually nesting finally blocks. Resources initialize left to right and close in reverse order. If a later resource fails to initialize, already-initialized resources are closed.

```java
class Resource implements AutoCloseable {
    private final String name;
    Resource(String name) { this.name = name; }
    public void close() { System.out.println("close " + name); }
}
class Example {
    public static void main(String[] args) {
        try (Resource a = new Resource("A");
             Resource b = new Resource("B")) {
            System.out.println("work");
        }
    }
}
```

Output: work, close B, close A (one per line).

## Suppressed exceptions

If both the body and close fail, the body failure is primary; close failures are attached as suppressed exceptions. If only closes fail, the first encountered close failure is primary and later ones are suppressed.

```java
class Resource implements AutoCloseable {
    public void close() { throw new IllegalStateException("close"); }
}
class Example {
    public static void main(String[] args) {
        try (Resource r = new Resource()) {
            throw new IllegalArgumentException("body");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            System.out.println(e.getSuppressed()[0].getMessage());
        }
    }
}
```

Output: body, then close. getCause is distinct from getSuppressed.

## Java 9 improvement

An existing final or effectively final resource variable can be used directly: try (resource) { ... }. AutoCloseable.close can declare Exception; Closeable extends AutoCloseable and narrows checked failure to IOException and specifies idempotent closing. Implement cleanup with a clear ownership contract.

## Practical examples

Use for JDBC connections/statements/result sets, streams returned by Files.lines, sockets, and file readers. Do not close a shared resource that the caller owns unless agreed. GC does not guarantee timely cleanup of external resources.

See [finally traps](catch-finally-and-interview-traps.md).

## References

[JLS try-with-resources](https://docs.oracle.com/javase/specs/jls/se17/html/jls-14.html#jls-14.20.3) · [AutoCloseable API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/AutoCloseable.html)
