# final Keyword and Immutability

## Definition

final restricts reassignment, overriding or inheritance depending on where it appears. It does not by itself make a mutable object immutable.

| Usage | Meaning |
|---|---|
| final variable | Assigned once under definite assignment rules |
| final reference | Cannot be reassigned; referenced object may change |
| final method | Cannot be overridden (or hidden if static) |
| final class | Cannot be subclassed |
| effectively final local | Not reassigned after initialization; can be captured by lambda |

```java
final java.util.List<Integer> list = new java.util.ArrayList<>();
list.add(1);
list.add(2);
System.out.println(list); // [1, 2]
// list = new java.util.ArrayList<>(); // compile error
```

## Blank final fields

A blank final instance field must be definitely assigned exactly once along every constructor path completing normally, either in instance initialization or the appropriate constructor. A blank static final field must be assigned by static initialization of the declaring class.

```java
class Example {
    static final int LIMIT;
    static { LIMIT = 10; }
    final int id;
    Example() { this(1); }
    Example(int id) { this.id = id; }
    public static void main(String[] args) {
        System.out.println(new Example().id + " " + LIMIT); // 1 10
    }
}
```

Missing assignment in one constructor or assigning twice in separate blocks is a compile error. A final local can be declared first and assigned later exactly once before use. Not every final variable is a compile-time constant: final Integer, method returns and new objects do not qualify.

## Designing immutable objects

- Make state private and final where suitable.
- Validate and initialize state in constructors.
- Prevent unsafe subclass mutation (e.g. final class).
- Defensively copy mutable inputs and outputs; unmodifiable wrappers alone may still reflect external changes.
- Do not let this escape during construction.

```java
final class Team {
    private final java.util.List<String> members;
    Team(java.util.List<String> members) {
        this.members = java.util.List.copyOf(members);
    }
    java.util.List<String> members() { return members; }
}
```

List.copyOf gives an unmodifiable shallow copy; Strings are immutable, so this class exposes no mutable element. A list of mutable Employees would need deeper protection. Records are also only shallowly immutable by default.

## final fields and memory model

Properly constructed objects receive special final-field visibility guarantees under the Java Memory Model. This does not replace safe publication for other mutable state, and final does not make future mutations to contained objects thread-safe.

## final vs finally vs finalize

final is a language modifier; finally is an exception-handling block that normally executes when leaving try/catch; finalize() is a deprecated Object method and not a reliable resource-cleanup mechanism. Use try-with-resources.

## Interview Answer

final prevents reassignment of variables, overriding of methods and subclassing of classes. A final reference can still point to a mutable object, so immutability requires controlling all exposed state and defensively copying mutable data. Blank final fields must be assigned exactly once on all normal construction paths.

## References

[JLS final fields and variables](https://docs.oracle.com/javase/specs/jls/se17/html/jls-4.html) · [JLS classes](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS memory model](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html)
