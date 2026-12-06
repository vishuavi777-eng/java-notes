# Java Generics — Type Safety, Wildcards and PECS

## Why generics?

Generics let the compiler enforce which types a class, interface or method accepts. Before generics, raw collections stored Object references and callers cast values manually, risking runtime ClassCastException.

```java
List<String> names = new ArrayList<>();
names.add("Asha");
String first = names.get(0); // no explicit cast
// names.add(123); // compile error
```

Generic arguments must be reference types; List<int> is illegal. Use List<Integer> with boxing/unboxing, or int[] when primitive storage matters.

## Generic class, method and bound

```java
class Box<T> {
    private T value;
    void set(T value) { this.value = value; }
    T get() { return value; }
}

static <T extends Comparable<? super T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

The type parameter belongs to the class or method declaring it. A static method cannot directly use an enclosing class's non-static type parameter; it can declare its own generic parameter. Bounds restrict available operations. A type parameter may have multiple bounds, for example T extends Number & Comparable<T>, with at most one class bound and that bound first.

## Invariance

Integer is a subtype of Number, but List<Integer> is not a subtype of List<Number>. If this were allowed, code could add a Double to a list of integers.

```java
List<Integer> ints = new ArrayList<>();
// List<Number> nums = ints; // compile error
List<? extends Number> nums = ints; // valid read-oriented reference
```

A wildcard represents an unknown type; it does not change the actual list. List<Object> means a list that accepts any object, while List<?> is a list of an unknown element type.

## Wildcards and PECS

| Type | Accepts | Safe read type | Safe non-null write |
|---|---|---|---|
| List<Object> | List<Object> | Object | Any Object |
| List<?> | Any List<T> | Object | None |
| List<? extends Number> | List<Number>, List<Integer>, List<Double>, etc. | Number | None |
| List<? super Integer> | List<Integer>, List<Number>, List<Object> | Object | Integer |

An extends wildcard could reference a List<Double>, so adding an Integer is not safe. A super Integer wildcard is guaranteed to accept Integer, but existing elements could be any Object when read. Adding null can type-check through wildcard references, but the collection may reject null or mutations.

PECS: **Producer Extends, Consumer Super**. If a collection produces values for your method, use extends. If it consumes values your method writes, use super. If the method both reads and writes the same element type, a generic type parameter is often clearest.

```java
static double sum(List<? extends Number> source) {
    double total = 0;
    for (Number value : source) {
        total += value.doubleValue();
    }
    return total;
}

static void addDefaults(List<? super Integer> target) {
    target.add(10);
    target.add(20);
}

static <T> void copyElements(List<? extends T> source, List<? super T> target) {
    for (T value : source) target.add(value);
}
```

sum works with List<Integer> and List<Double>. addDefaults works with List<Integer>, List<Number>, and List<Object>. copyElements ties the producer and consumer together using one type parameter, so a List<Integer> can be copied into List<Number>.

An upper-bounded wildcard is not a guarantee of immutability: clear, remove(Object), or iterator removal may still be supported. It simply restricts which elements can be added through that reference.

## Type erasure

Java implements generics primarily through compile-time type checking and erased runtime representations.

- Unbounded T normally erases to Object, bounded T to its first bound.
- The compiler inserts casts where necessary and can generate bridge methods to preserve polymorphism after erasure.
- List<String> and List<Integer> share the runtime List implementation class; individual parameterized object instances do not carry their concrete type argument as a reified type.
- Some generic declaration metadata remains available to reflection; it is inaccurate to say all generic information is erased.

Consequences:

- Cannot overload methods that erase to the same signature (e.g., process(List<String>) and process(List<Integer>)).
- Cannot use instanceof List<String>; instanceof List<?> is allowed.
- Cannot directly instantiate new T() or create new T[10].
- Cannot create new List<String>[10]; List<?>[] is reifiable and allowed.

## Creating generic instances

Pass a factory rather than assume T has a no-argument constructor.

```java
static <T> T create(java.util.function.Supplier<T> factory) {
    return factory.get();
}
```

Call create(ArrayList<String>::new). Alternatively, with an explicit Class<T> token and an accessible no-arg constructor, reflection can use type.getDeclaredConstructor().newInstance(), handling checked exceptions. For generic arrays, prefer List<T>; if a runtime component Class is supplied, Array.newInstance can construct an array with that component type.

## Arrays vs generics and heap pollution

Arrays are covariant and reified. Assigning a String[] to Object[] is legal, but storing an Integer will throw ArrayStoreException at runtime. Generics are invariant and erased, so unsafe raw operations can defeat compile-time guarantees.

```java
// Intentional unsafe example: unchecked warnings.
List<String>[] lists = new ArrayList[1];
Object[] objects = lists;
objects[0] = new ArrayList<Integer>(List.of(42));
String value = lists[0].get(0); // ClassCastException
```

This is heap pollution: a parameterized reference refers to data inconsistent with its declared type. The raw ArrayList[] accepts an ArrayList<Integer> at runtime because it checks the array's component class, not the erased Integer argument. Prefer List<List<String>> rather than generic arrays; avoid raw types and unchecked casts.

## Common Traps

- List<?> and List<Object> are not interchangeable.
- extends restricts safe writes, super restricts safe reads.
- List<Integer> cannot be assigned directly to List<Number>.
- No primitive type arguments; use wrappers when necessary.
- Do not silence unchecked warnings without proving type safety.

## Interview Answer

Generics provide compile-time type safety and reusable APIs. They are invariant: List<Integer> is not a List<Number>. Wildcards provide controlled variance, with PECS meaning producer extends and consumer super. Java erases type parameters to bounds, inserting casts and bridge methods where needed. Consequently, generic array creation and new T() are restricted; raw types and unsafe casts can cause heap pollution.

## Quick Revision

- T declares a named type; ? is an unknown type.
- extends: read as upper bound, no arbitrary non-null additions.
- super: write lower-bound values, read as Object.
- Erasure does not remove all declaration metadata.
- Arrays are covariant and reified; generics invariant and erased.
- Prefer nested lists over arrays of parameterized types.

[Java generics tutorial](https://docs.oracle.com/javase/tutorial/java/generics/) · [Type erasure](https://docs.oracle.com/javase/tutorial/java/generics/erasure.html) · [Wildcard guidelines](https://docs.oracle.com/javase/tutorial/java/generics/wildcardGuidelines.html)
