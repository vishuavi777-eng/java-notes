# Optional and Null Handling

## Why Optional?

`Optional<T>` represents zero or one non-null value. Prefer it for method returns where absence is expected, including findFirst, max/min and reduce without identity. An Optional reference itself should not be null. It is a value-based class; do not use ==, identity hash or synchronization on Optional instances.

## Creation and safe use

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        String input = null;
        Optional<String> absent = Optional.ofNullable(input);
        Optional<String> present = Optional.of("Java");
        System.out.println(absent.orElse("Unknown"));
        System.out.println(present.map(String::length).orElse(0));
        System.out.println(present.filter(s -> s.length() > 6).isEmpty());
        present.ifPresent(System.out::println);
        absent.ifPresentOrElse(System.out::println, () -> System.out.println("missing"));
    }
}
```

Output: Unknown, 4, true, Java, missing. of rejects null; ofNullable converts null to empty. get throws NoSuchElementException when empty. isEmpty Java 11, ifPresentOrElse Java 9. Use orElseThrow for required values, ifPresent for side effects or map for transformations.

## orElse vs orElseGet vs orElseThrow

```java
import java.util.*;
class Example {
    static String loadDefault() {
        System.out.println("loading fallback");
        return "fallback";
    }
    public static void main(String[] args) {
        Optional<String> value = Optional.of("real");
        System.out.println(value.orElse(loadDefault()));
        System.out.println(value.orElseGet(Example::loadDefault));
        System.out.println(Optional.<String>empty().orElseGet(Example::loadDefault));
    }
}
```

Output: loading fallback, real, real, loading fallback, fallback. Java evaluates method arguments before calling orElse, even when present; orElseGet invokes its supplier only for empty. orElseThrow can throw a domain-specific exception via supplier, or NoSuchElementException with no-arg form (Java 10).

## map vs flatMap vs or

map transforms present value; a null result becomes empty. flatMap expects an Optional result and avoids nesting; a null returned Optional is invalid. or (Java 9) lazily supplies another Optional when empty.

```java
import java.util.*;
class Example {
    static Optional<String> findDepartment(String employee) {
        return employee.equals("Asha") ? Optional.of("IT") : Optional.empty();
    }
    public static void main(String[] args) {
        Optional<String> name = Optional.of("Asha");
        Optional<Optional<String>> nested = name.map(Example::findDepartment);
        Optional<String> flat = name.flatMap(Example::findDepartment);
        System.out.println(nested.orElseThrow().orElseThrow());
        System.out.println(flat.orElse("Unknown"));
        System.out.println(Optional.<String>empty().or(() -> Optional.of("HR")).orElseThrow());
    }
}
```

Output: IT, IT, HR.

## Optional with streams

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<Optional<String>> results = List.of(Optional.of("Asha"),
            Optional.empty(), Optional.of("Ravi"));
        System.out.println(results.stream().flatMap(Optional::stream).toList());
        List<String> nullable = Arrays.asList("Java", null, "SQL");
        System.out.println(nullable.stream().filter(Objects::nonNull).toList());
    }
}
```

Output: [Asha, Ravi], [Java, SQL]. Optional.stream Java 9 converts each Optional into zero or one stream elements. For Java 8 use filter(Optional::isPresent).map(Optional::get). Null elements in streams can break find/min, sorting, unboxing or collectors; define a null policy rather than silently dropping invalid business data.

## Backend best practices

- Prefer Optional return from lookups (e.g. findById). Handle absence at business boundary rather than unguarded get.
- Use orElseThrow with a meaningful not-found exception; lazy fallback may perform unnecessary network I/O if written as orElse.
- Avoid Optional for all fields or parameters; it is not Serializable, and some persistence/serialization frameworks need special handling. Use clear API contracts.
- Optional is not validation, exception recovery or a substitute for empty collections. A query returning many results often should return an empty list, not `Optional<List<T>>`.

## Interview answer

Optional explicitly models absence and helps chain safe transformations. orElse evaluates its argument eagerly, orElseGet is lazy, and flatMap avoids nested Optionals. I use it for lookup return values and choose a clear fallback or domain error.

## References

[Optional API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Optional.html) · [Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html)
