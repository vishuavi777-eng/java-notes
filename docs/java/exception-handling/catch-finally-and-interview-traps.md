# catch, finally and Interview Traps

## Catch matching

The first compatible catch handles the exception. Put more-specific types before their parent type; otherwise the later handler is unreachable. Multi-catch alternatives cannot be related by subtyping, and the exception variable in a multi-catch cannot be reassigned.

## finally and return

finally executes when control leaves the try/catch through return, throw, break or normal completion. If finally itself completes abruptly, it replaces the previous return or exception.

```java
class Example {
    static int first() {
        int x = 1;
        try { return x; }
        finally { x = 2; }
    }
    static int second() {
        try { return 1; }
        finally { return 2; }
    }
    public static void main(String[] args) {
        System.out.println(first());
        System.out.println(second());
    }
}
```

Output: 1 then 2. The return expression is evaluated before finally runs. Returning from finally is legal but confusing and can hide failures; avoid it. If the return value is a reference, finally can mutate the referenced object before the caller sees it.

```java
class Example {
    static void fail() {
        try { throw new IllegalArgumentException("first"); }
        finally { throw new IllegalStateException("second"); }
    }
    public static void main(String[] args) {
        try { fail(); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }
}
```

Output: second. The first exception is lost, not automatically suppressed in ordinary finally.

## Will finally always execute?

No. A JVM process can terminate (System.exit, Runtime.halt, OS kill) before executing it; a block may also never finish. Do not depend on finally to survive process failure. Use durable transaction or recovery mechanisms where appropriate.

## Practical handling

- Try without catch is legal with finally or try-with-resources.
- Catch without try is invalid.
- A try statement may contain catch and finally together.
- Do not swallow InterruptedException; propagate or restore the thread's interrupt status when appropriate.
- Prefer try-with-resources for closeable resources and suppression semantics.

See [try-with-resources](try-with-resources.md).

## References

[JLS try statements](https://docs.oracle.com/javase/specs/jls/se17/html/jls-14.html#jls-14.20)
