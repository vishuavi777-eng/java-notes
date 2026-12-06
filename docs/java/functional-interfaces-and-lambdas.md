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

## Functional style and composition

A function is easier to reason about when the same inputs yield the same result and it does not mutate external state. Java does not enforce purity; Consumer deliberately performs an action. Use side effects at clear boundaries, not hidden in transformation pipelines.

```java
import java.util.function.*;
class Example {
    public static void main(String[] args) {
        Predicate<Integer> positive = n -> n > 0;
        Predicate<Integer> even = n -> n % 2 == 0;
        System.out.println(positive.and(even).test(4));
        System.out.println(positive.and(even).test(-4));
        Function<Integer,Integer> add2 = n -> n + 2;
        Function<Integer,Integer> times3 = n -> n * 3;
        System.out.println(add2.andThen(times3).apply(4));
        System.out.println(add2.compose(times3).apply(4));
        Consumer<String> left = s -> System.out.print(s);
        Consumer<String> right = s -> System.out.println("!");
        left.andThen(right).accept("Java");
    }
}
```

Output: true, false, 18, 14, Java!. andThen means first this function, then the next; compose first applies the supplied function. Predicate.and/or short-circuit; negate inverts the condition. Function.identity returns its input, useful with Collectors.toMap. BiPredicate/BiConsumer accept two inputs, BinaryOperator combines two values of the same type. IntPredicate, ToIntFunction and IntBinaryOperator avoid boxing where appropriate.

## Custom functional interface

```java
@FunctionalInterface
interface PriceRule {
    int apply(int amount);
    default PriceRule andThen(PriceRule next) {
        return amount -> next.apply(apply(amount));
    }
}
class Example {
    public static void main(String[] args) {
        PriceRule discount = amount -> amount - 10;
        PriceRule tax = amount -> amount + 5;
        System.out.println(discount.andThen(tax).apply(100));
    }
}
```

Output: 95. Default methods do not count toward the single abstract method. The compiler infers lambda parameter types from the target interface; a lambda is not a method without a target type. Prefer a standard interface where the domain does not require its own contract.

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

## Functional interfaces in streams

| Stream operation | Functional contract |
|---|---|
| filter / anyMatch | Predicate |
| map | Function |
| mapToInt | ToIntFunction |
| forEach / peek | Consumer |
| reduce | BinaryOperator or accumulator + combiner |
| collect | Supplier, accumulator, combiner, finisher via Collector |

A stateful lambda can still compile, but may produce incorrect or nondeterministic stream results. For example, adding to a shared ArrayList inside parallel forEach is not safe. Prefer independent transformations and reduction. Checked exceptions in standard Function or Predicate must be handled or translated with cause; avoid hiding errors.

See [Stream API](stream-api/index.md), [primitive streams](stream-api/primitive-streams.md) and [interview problems](stream-api/hands-on-stream-interview-problems.md).

## References

[JLS functional interfaces](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html#jls-9.8) · [JLS lambdas](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html#jls-15.27) · [Functional interfaces API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/function/package-summary.html)
