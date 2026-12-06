# Method Overloading and Overriding

## Definition

Overloading chooses between methods with the same name and different parameter lists at compile time. Overriding replaces inherited instance behavior in a subclass; the selected instance implementation depends on the runtime receiver.

| Aspect | Overloading | Overriding |
|---|---|---|
| Binding | Compile-time overload resolution | Runtime dispatch of selected instance signature |
| Parameters | Must differ | Same or valid subsignature |
| Return | Cannot distinguish alone | Same or covariant reference return |
| Exceptions | Independent | Cannot broaden checked exceptions |
| Visibility | Independent | Cannot reduce access |
| Static | Can overload | Hides, not overrides |
| Private/final | May overload | Not overridable |

## Overload resolution

The compiler first seeks fixed-arity methods using strict invocation (identity/widening); then fixed-arity methods with boxing/unboxing; then variable arity. Among applicable candidates in a phase it chooses the most specific if unique. Expression's declared type matters, not runtime subtype.

```java
class Example {
    static void show(long value) { System.out.println("long"); }
    static void show(Integer value) { System.out.println("Integer"); }
    static void show(int... values) { System.out.println("varargs"); }
    static void print(Object o) { System.out.println("Object"); }
    static void print(String s) { System.out.println("String"); }
    public static void main(String[] args) {
        show(10); // long
        show(Integer.valueOf(10)); // Integer
        show(); // varargs
        print(null); // String
        Object text = "abc";
        print(text); // Object
    }
}
```

Null can match reference parameters; String is more specific than Object. If overloads accept String and Integer (or StringBuilder), null is ambiguous because neither is the more specific type. An explicit cast such as print((String)null) resolves ambiguity. Overloads differing only by return type or having the same erased parameter signature are illegal.

## Runtime overriding and static hiding

```java
class Example {
    static class Parent {
        Number value() { return 1; }
        void show() { System.out.println("Parent show"); }
        void display() { System.out.println("Parent display"); }
        static void who() { System.out.println("Parent"); }
    }
    static class Child extends Parent {
        @Override Integer value() { return 2; }
        @Override void show() { System.out.println("Child show"); }
        void display(int n) { System.out.println(n); }
        static void who() { System.out.println("Child"); }
    }
    public static void main(String[] args) {
        Parent p = new Child();
        p.show(); // Child show
        p.display(); // Parent display
        System.out.println(p.value()); // 2
        Parent.who(); // Parent
        Child.who(); // Child
    }
}
```

p.display(1) does not compile using a Parent reference even though the actual object is Child. The overload must exist on the compile-time type. A static invocation written as p.who() resolves to Parent.who; use class qualification for clarity.

## Overriding rules

- @Override lets the compiler detect mistaken signatures.
- Covariant return types work for references (Integer is a subtype of Number), not numeric narrowing for primitives.
- Checked exceptions can be the same, fewer or narrower; unchecked exceptions are not similarly constrained.
- A method declared public must stay public when overridden.
- Constructors and private methods are not inherited as overridable methods.
- A static method cannot override an instance method, nor vice versa.
- Calling a virtual method from a constructor invokes the override before subclass fields may be initialized; see [constructor traps](oop/initialization-and-constructor-traps.md).

## Interview Answer

Overloading is compile-time selection based on declared argument types and parameter signatures. Overriding is runtime dispatch of an inherited instance method based on the actual object. Static methods are hidden, not overridden. Return type alone cannot overload, and overrides must preserve compatible return, access and checked-exception rules.

## References

[JLS class methods](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS overload resolution](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html)
