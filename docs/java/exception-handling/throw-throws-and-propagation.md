# throw, throws and Propagation

## throw vs throws

throw actually throws a Throwable object; throws declares possible exceptions in a method signature. Declaring a checked exception transfers the handling obligation to the caller.

```java
import java.io.IOException;
class Example {
    static void repository() throws IOException {
        throw new IOException("Disk unavailable");
    }
    static void service() throws IOException {
        repository();
    }
    public static void main(String[] args) {
        try {
            service();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

Output: Disk unavailable. The JVM unwinds frames until a matching handler is found; applicable finally blocks execute during unwinding. If none handles the exception, the affected thread terminates after its uncaught-exception handler is invoked, not necessarily the whole process.

## Rethrowing and wrapping

Rethrow with throw e to propagate the same exception. Wrap at an architectural boundary when translating low-level failures to domain failures; retain the cause.

```java
import java.io.IOException;
class Example {
    static void load() {
        try {
            throw new IOException("disk");
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load configuration", e);
        }
    }
    public static void main(String[] args) {
        try {
            load();
        } catch (IllegalStateException e) {
            System.out.println(e.getCause().getMessage());
        }
    }
}
```

Output: disk. Log once at the boundary where meaningful context and handling exist. Avoid swallowing failures or exposing sensitive data.

## Overriding and exceptions

An overriding method cannot add a new or broader checked exception than permitted by the overridden method. It may narrow or omit checked exceptions, and may throw unchecked exceptions. Caller obligations follow the compile-time method declaration.

## Interview traps

- throw null causes NullPointerException.
- throws Exception is legal but weakens the useful API contract.
- A finally block may replace a pending exception if it completes abruptly.
- The stack trace records the throwable's construction/fillInStackTrace location, not necessarily every rethrow location.

See [catch and finally](catch-finally-and-interview-traps.md).

## References

[JLS exception checking](https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html) · [Throwable API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html)
