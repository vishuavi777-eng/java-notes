# Constructors and Object Initialization

## Definition

A constructor initializes a newly allocated object. It has the class name and no return type. It can be overloaded but not inherited or overridden. If a normal class declares no constructor, the compiler provides a default constructor with the class's accessibility; it invokes the superclass's no-arg constructor. A manually declared no-arg constructor is not that generated default constructor.

## Execution order (Java 17)

1. Initialize the class if necessary, including required superclass initialization.
2. Allocate the object; instance fields hold default values.
3. Enter constructor chain: this(...) selects another constructor in the same class, super(...) selects a superclass constructor.
4. Execute superclass instance field initializers and blocks in textual order, then superclass constructor body.
5. Execute subclass instance initializers/blocks in textual order, then subclass constructor body.

Explicit this(...) or super(...) must be the first statement in a Java 17 constructor. Only one is allowed. An implicit super() is inserted when neither is supplied; compilation fails if inaccessible or missing. Constructor delegation cannot be cyclic.

```java
class Example {
    static class Parent {
        static { System.out.print("P-static "); }
        { System.out.print("P-instance "); }
        Parent() { System.out.print("P-ctor "); }
    }
    static class Child extends Parent {
        static { System.out.print("C-static "); }
        { System.out.print("C-instance "); }
        Child() { System.out.print("C-ctor "); }
        Child(int n) { this(); System.out.print("C-extra "); }
    }
    public static void main(String[] args) {
        new Child(10);
        System.out.println(); // P-static C-static P-instance P-ctor C-instance C-ctor C-extra
        new Child();
        System.out.println(); // P-instance P-ctor C-instance C-ctor
    }
}
```

Static initialization normally happens once per class identity. Instance initialization occurs per object and only once per class in the constructor chain, not again on every this delegation. Calls return through the delegating constructors after initialization.

## Practical design

```java
class Employee {
    private final int id;
    private final String name;
    Employee(int id) { this(id, "Unknown"); }
    Employee(int id, String name) {
        if (id <= 0) throw new IllegalArgumentException("id");
        this.id = id;
        this.name = java.util.Objects.requireNonNull(name);
    }
}
```

Use constructors to establish invariants and assign blank final fields. Fail fast for invalid input, avoid publishing this before construction completes, and avoid expensive dependency/network work or calls to overridable methods in constructors. See [initialization traps](oop/initialization-and-constructor-traps.md).

## Common Traps

- A void method named like its class is not a constructor.
- new creates the object; the constructor initializes it.
- Constructors cannot be static, abstract or final.
- If superclass only has a parameterized constructor, explicitly call it.
- A constructor can throw; the caller receives no normally returned new object when it fails.

## Interview Answer

Object allocation and initialization are separate. Java initializes required classes, creates storage with default values, runs the superclass constructor chain, then subclass instance initializers and constructor body. this delegates within a class and super invokes a parent constructor. Constructors establish valid object state and should not call overridable methods.

## References

[JLS constructors](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html)
