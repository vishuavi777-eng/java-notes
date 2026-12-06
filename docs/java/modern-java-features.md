# Modern Java Features (Java 8 to 21)

## Version guide

Use Java 17 as the baseline throughout these notes unless a newer version is explicitly marked.

| Feature | Permanent release |
|---|---|
| Lambdas, streams, default interface methods, java.time | 8 |
| Modules, collection factories, improved try-with-resources | 9 |
| Local variable type inference (var) | 10 |
| HttpClient, String.isBlank and lines | 11 |
| Switch expressions | 14 |
| Text blocks | 15 |
| Records, instanceof patterns | 16 |
| Sealed classes/interfaces | 17 |
| Record patterns, pattern matching for switch, virtual threads, sequenced collections | 21 |

Java 17 pattern matching for switch is preview only. Do not use Java 21 syntax or APIs in ordinary Java 17 examples.

## var and text blocks

var infers a local variable's static type from its initializer. It is not dynamic typing, cannot declare ordinary fields or parameters, and cannot infer from bare null. var can also be used for implicitly typed lambda parameters (Java 11).

A text block uses triple double quotes and a newline after the opening delimiter. It supports multiline strings while normalizing indentation. It is not raw text; escapes still apply.

## Records

```java
import java.util.Objects;
record Customer(String id, String name) {
    Customer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
    }
}
class Example {
    public static void main(String[] args) {
        Customer c = new Customer("1", "Asha");
        System.out.println(c.name());
        System.out.println(c.equals(new Customer("1", "Asha")));
    }
}
```

Output: Asha then true. Records provide component accessors, canonical construction, equals, hashCode and toString. They are final and can implement interfaces. Records are only shallowly immutable: defensive copies may be necessary for mutable components.

## Sealed types and instanceof

```java
sealed interface Result permits Success, Failure {}
record Success(int code) implements Result {}
record Failure(String message) implements Result {}
class Example {
    static String describe(Result r) {
        if (r instanceof Success s) return "OK " + s.code();
        if (r instanceof Failure f) return f.message();
        return "unknown";
    }
    public static void main(String[] args) {
        System.out.println(describe(new Success(200)));
    }
}
```

Output: OK 200. A permitted direct subclass must be final, sealed or non-sealed (records are implicitly final). Permitted direct subclasses belong to the same named module, or same package in an unnamed module. Pattern variables are scoped where the match is known to succeed.

## Enums

Enums define a finite set of named instances. They can have fields, methods, private constructors, and implement interfaces. Use == for enum identity, EnumSet and EnumMap for enum-based collections. Do not persist ordinal when stable identifiers are needed; declaration order may change.

## More essentials

Prefer java.time (Instant for a point on the timeline, LocalDate for a date without a zone, ZonedDateTime when a zone matters) over legacy mutable Date/Calendar for new code. Avoid interpreting a LocalDateTime as an instant without a zone. Optional models an absent return value; it is not a general replacement for every nullable field.

See [modern switch](05-modern-switch.md), [functional interfaces](functional-interfaces-and-lambdas.md) and [collections](collections-framework/index.md).

## References

[Java language changes](https://docs.oracle.com/en/java/javase/17/language/java-language-changes-release.html) · [JLS records](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.10) · [JDK 21 features](https://openjdk.org/projects/jdk/21/)
