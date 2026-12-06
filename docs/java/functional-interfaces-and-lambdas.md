# Functional Interfaces, Lambdas and Method References

## Functional interfaces

A functional interface has one abstract method contract (methods matching public Object methods do not count). Default and static methods are allowed. @FunctionalInterface asks the compiler to verify the contract.

| Interface | Method | Role |
|---|---|---|
| `Predicate<T>` | test(T) | Boolean condition |
| `Function<T,R>` | apply(T) | Transformation |
| `Consumer<T>` | accept(T) | Side effect, no result |
| `Supplier<T>` | get() | Produce a value |
| `UnaryOperator<T>` | apply(T) | T to T |
| `BiFunction<T,U,R>` | apply(T,U) | Two inputs |

```java
import java.util.function.*;
class Example {
    public static void main(String[] args) {
        Predicate<String> valid = s -> !s.isBlank();
        Function<String, String> normalize = String::trim;
        Supplier<Integer> supplier = () -> 42;
        System.out.println(valid.test("Java"));
        System.out.println(normalize.apply(" Java "));
        System.out.println(supplier.get());
    }
}
```

Output: true, Java, 42.

## Capturing and target typing

Lambdas capture final or effectively final local variables. Captured object references cannot be reassigned locally but the referenced state may be mutable. This restriction does not make a lambda inherently thread-safe. Lambda this refers to the enclosing instance; anonymous class this refers to the anonymous instance.

```java
import java.util.function.IntUnaryOperator;
class Example {
    public static void main(String[] args) {
        int tax = 5;
        IntUnaryOperator total = price -> price + tax;
        System.out.println(total.applyAsInt(100));
    }
}
```

Output: 105. Primitive specializations help avoid boxing. Lambda expressions need a target functional interface type; overloaded methods can be ambiguous.

## Method reference forms

| Form | Example |
|---|---|
| Static | Integer::parseInt |
| Bound receiver | System.out::println |
| Unbound instance | String::length |
| Constructor | ArrayList::new |

A method reference does not invoke the target immediately; invocation occurs through the functional interface. A bound null receiver can throw when the reference is created.

## Internals and interviews

HotSpot/JDK typically uses invokedynamic and LambdaMetafactory for lambda creation; the language does not guarantee a unique object or generated class on every evaluation. Do not depend on lambda identity or serialization.

- Checked exceptions must fit the interface method's throws contract; handle or translate them appropriately.
- Predicate.and / or short-circuit; Function.compose applies the argument function first, andThen applies it second.
- Streams consume functions but are distinct: lambdas are behavior, streams are data-processing pipelines.

See [Stream API](stream-api/index.md).

## References

[JLS functional interfaces](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html#jls-9.8) · [JLS lambdas](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html#jls-15.27) · [Functional interfaces API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/function/package-summary.html)
