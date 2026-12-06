# Exception Handling

## Why exceptions?

Exceptions separate normal execution from failure handling. An exception contains a type, message, stack trace and optionally a cause and suppressed exceptions. Throw meaningful failures, handle them at the right layer and preserve their causes.

## Hierarchy

| Type | Meaning | Examples |
|---|---|---|
| Throwable | Root of throwable objects | Error, Exception |
| Error | Serious runtime/system problems; generally not recoverable | OutOfMemoryError, StackOverflowError |
| Exception | Failures applications may handle | IOException, SQLException |
| RuntimeException | Unchecked Exception subclass | NullPointerException, IllegalArgumentException |

Checked exceptions are Throwable subclasses other than RuntimeException, Error and their subclasses. The compiler requires checked exceptions to be caught or declared; unchecked exceptions can also be caught or declared but need not be.

```java
import java.io.IOException;
class Example {
    static void read(boolean available) throws IOException {
        if (!available) throw new IOException("File missing");
    }
    public static void main(String[] args) {
        try {
            read(false);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

Output: File missing.

## Choosing the right exception

Use IllegalArgumentException for an invalid argument, IllegalStateException for an invalid object state, and specific domain exceptions where callers need meaningful handling. Do not catch Throwable or Error broadly in normal application code. Avoid exceptions for ordinary predictable control flow.

## Interview questions

- Are checked exceptions runtime events? Yes. The compiler only checks the handling contract.
- Is every Exception checked? No, RuntimeException and its subclasses are unchecked.
- Does catch(Exception e) catch Error? No.
- Can normal Java code create a checked exception? Yes, by extending Exception.

## Learning path

- [throw, throws and propagation](throw-throws-and-propagation.md)
- [catch and finally traps](catch-finally-and-interview-traps.md)
- [try-with-resources](try-with-resources.md)
- [Custom exceptions](custom-exceptions.md)

## References

[JLS exceptions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html) · [Throwable API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html)
