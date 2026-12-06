# Overriding, Dynamic Dispatch, super and Constructors

## Compile time vs runtime

Compiler checks members and overloads using the declared reference type. At runtime an overridden instance method is selected using the actual receiver's class.

```java
class Parent {
    String name = "parent";
    static String kind() { return "parent static"; }
    String speak() { return "parent method"; }
}
class Child extends Parent {
    String name = "child";
    static String kind() { return "child static"; }
    @Override String speak() { return "child method"; }
}
class Example {
    public static void main(String[] args) {
        Parent p = new Child();
        System.out.println(p.name);
        System.out.println(p.kind());
        System.out.println(p.speak());
    }
}
```

Output:

```text
parent
parent static
child method
```

Fields are hidden, static methods are hidden, instance methods are overridden. Use class names for static calls in production.

## Overriding rules

Same signature (subject to subsignatures with generics), same or covariant return type, no narrower visibility, no broader checked exceptions. Unchecked exceptions are not subject to this restriction. Private methods are not inherited; final methods cannot be overridden. Constructors are not inherited or overridden. Use @Override to detect incorrect signatures.

## super and this

this refers to the current object; super accesses superclass members from subclass code and bypasses overriding for an explicitly selected superclass method. Neither is available in static context. A Java 17 constructor may begin with this(...) or super(...), not both. The chain must eventually invoke a superclass constructor.

```java
class Base {
    Base(int id) { System.out.println("Base " + id); }
    String label() { return "base"; }
}
class Derived extends Base {
    Derived() { this(7); }
    Derived(int id) { super(id); }
    @Override String label() { return super.label() + " + derived"; }
}
class Example {
    public static void main(String[] args) {
        System.out.println(new Derived().label());
    }
}
```

Output: Base 7, then base + derived on the next line.

## Constructor trap

An overridden method called from a superclass constructor still dispatches to the subclass implementation, even when subclass fields have not yet been initialized. See [initialization](initialization-and-constructor-traps.md).

## Interview follow-ups

- Downcasting changes the static type of a reference, not its object.
- A null receiver cannot invoke an instance method; a static call through a null reference can work but is misleading.
- A superclass method calling another overridable method on this also dispatches dynamically.
- Interface default methods follow class-wins and most-specific-interface rules; resolve unrelated defaults explicitly.

See [Overloading and overriding](../07-method-overloading-and-overriding.md) for overload resolution.

## References

[JLS inheritance and overriding](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.4.8) · [JLS method invocation](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html#jls-15.12)
