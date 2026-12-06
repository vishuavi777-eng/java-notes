# Initialization and Constructor Traps

## Initialization sequence

For ordinary object construction: class initialization if required (superclass first), allocate object and default its fields, invoke superclass constructors, then run each class's instance field initializers and instance blocks in textual order before that class's remaining constructor body.

```java
class Parent {
    static { System.out.println("parent static"); }
    { System.out.println("parent instance"); }
    Parent() { System.out.println("parent constructor"); }
}
class Child extends Parent {
    static { System.out.println("child static"); }
    { System.out.println("child instance"); }
    Child() { System.out.println("child constructor"); }
}
class Example {
    public static void main(String[] args) {
        new Child();
        new Child();
    }
}
```

Output:

```text
parent static
child static
parent instance
parent constructor
child instance
child constructor
parent instance
parent constructor
child instance
child constructor
```

Static initialization runs once per successfully initialized class identity, not once per object. A this(...) chain runs instance initializers only once for that class.

## Dynamic dispatch during construction

```java
class Parent {
    Parent() { show(); }
    void show() {}
}
class Child extends Parent {
    private int count = 42;
    @Override void show() { System.out.println(count); }
}
class Example {
    public static void main(String[] args) {
        new Child().show();
    }
}
```

Output: 0 then 42. Memory initially contains default values; Parent calls Child.show before Child's initializer executes.

Avoid calling overridable methods or exposing this during construction. Prefer final/private initialization helpers and safe publication after construction.

## More traps

- A default no-argument constructor is generated only if no constructors are declared. Implicit super() fails if no accessible parent no-argument constructor exists.
- A blank final field must be definitely assigned on every normally completing constructor path.
- Passing this to a listener or starting a thread inside a constructor can leak a partially initialized object.
- Static field initializers and blocks execute in source order; reading a not-yet-initialized field indirectly may observe its default value.
- Failed static initialization usually yields ExceptionInInitializerError on first use (for non-Error failures); later initialization attempts can yield NoClassDefFoundError.

See [constructors](../08-constructors.md) and [class lifecycle](../jvm/classloader-and-class-lifecycle.md).

## References

[JLS initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.5) · [JLS constructor declarations](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.8)
