# Object Methods: toString, getClass, clone

## Object methods

Every class ultimately inherits Object.

| Method | Purpose |
|---|---|
| equals / hashCode | Logical equality and hashing |
| toString | Human-readable representation |
| getClass | Actual runtime Class object |
| clone | Protected field-wise copying mechanism |
| wait / notify / notifyAll | Monitor coordination (own the monitor) |
| finalize | Deprecated Java 17 cleanup mechanism; avoid |

Default toString is typically the class name, @ and hexadecimal hashCode; it is not a memory address. Never include passwords or tokens in diagnostic strings.

```java
class Example {
    public static void main(String[] args) {
        Object x = "hello";
        System.out.println(x.getClass().getSimpleName());
        System.out.println(x.toString());
    }
}
```

Output: String, then hello.

## Shallow vs deep copy

Shallow copying creates a new outer object and copies fields; references still point to shared nested objects. Deep copying recursively copies the mutable state that must be independent. Immutable objects may be shared safely.

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<List<Integer>> original = new ArrayList<>();
        original.add(new ArrayList<>(List.of(1)));
        List<List<Integer>> shallow = new ArrayList<>(original);
        List<List<Integer>> deep = new ArrayList<>();
        for (List<Integer> row : original) deep.add(new ArrayList<>(row));
        original.get(0).add(2);
        System.out.println(shallow);
        System.out.println(deep);
    }
}
```

Output: [[1, 2]] then [[1]].

## clone mechanics

Object.clone is protected and generally requires the runtime class to implement Cloneable, a marker interface; otherwise it throws CloneNotSupportedException. The default mechanism copies fields as if by assignment and does not run normal constructors. Arrays support clone, which is shallow for reference elements.

Prefer copy constructors or static copy factories to express ownership and invariants explicitly. List.copyOf is a shallow unmodifiable snapshot, not a recursive deep copy.

## Interview questions

- Can getClass be overridden? No, it is final.
- Does clone call the constructor? Object.clone's default mechanism does not.
- Is toString a serialization format? No; use a defined format such as JSON when appropriate.
- Why avoid finalize? Its invocation is not guaranteed and timing is unpredictable. Use try-with-resources for deterministic cleanup.

See [equality](equals-hashcode-and-identity.md) and [try-with-resources](../exception-handling/try-with-resources.md).

## References

[Object API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html) · [Cloneable API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Cloneable.html)
