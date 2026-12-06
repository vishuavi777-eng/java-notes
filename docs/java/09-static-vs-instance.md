# Static vs Instance Members

## Definition

A static member belongs to the loaded class; an instance member belongs to each object. The same binary class loaded by different defining class loaders can have distinct static state.

| Aspect | Static | Instance |
|---|---|---|
| Association | Class identity | Object |
| Access | ClassName.member | reference.member |
| this / super | Not available in static method | Available in instance context |
| Dispatch | Static methods hidden | Overridable instance calls dispatched dynamically |
| Initialization | Class initialization | Object construction |

```java
class Example {
    static int x = 10;
    int y = 0;
    static { x += 5; }
    { x += 2; }
    Example() { x += 3; y++; }
    public static void main(String[] args) {
        Example a = new Example();
        Example b = new Example();
        System.out.println(x + " " + a.y + " " + b.y); // 25 1 1
    }
}
```

The static block executes once, the instance block and constructor run per new object. Static methods cannot access instance data without a receiver. You cannot declare two fields with the same name in the same class merely by making one static.

## Field hiding vs method overriding

```java
class Example {
    static class A {
        int x = 10;
        String show() { return "A"; }
        static String who() { return "A-static"; }
    }
    static class B extends A {
        int x = 20;
        @Override String show() { return "B"; }
        static String who() { return "B-static"; }
        void printFields() { System.out.println(x + " " + super.x); }
    }
    public static void main(String[] args) {
        A a = new B();
        System.out.println(a.x + " " + a.show()); // 10 B
        ((B)a).printFields(); // 20 10
        System.out.println(A.who() + " " + B.who()); // A-static B-static
    }
}
```

Field access depends on compile-time reference type, not polymorphic dispatch. An actual B object can hold both A.x and B.x. Static method selection similarly uses declared type; instance overrides use actual receiver.

## Memory and concurrency

Static fields are conceptually class-associated. HotSpot stores static field values with the class mirror (java.lang.Class object); class metadata uses Metaspace. Exact physical placement is implementation-specific. A static reference can keep an object graph alive. Static mutable state is shared across threads in the same class identity: static int count++ is not atomic. Use appropriate concurrency control rather than assume static means safe.

## Common Traps

- static does not imply final, immutable, singleton, or thread-safe.
- A static method can invoke an instance method through an explicit object.
- Class initialization is triggered by certain active uses, not every reference. See [class lifecycle](jvm/classloader-and-class-lifecycle.md).
- Static methods should be qualified with the declaring class rather than an object.

## Interview Answer

Static fields and methods belong to the class, while instance fields and methods operate on individual objects. Static methods and fields are resolved using the declared type; overridden instance methods dispatch dynamically. Static shared mutable state needs synchronization or other concurrency guarantees.

## References

[JLS classes](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS class initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html)
