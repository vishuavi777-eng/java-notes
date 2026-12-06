# Abstract Class vs Interface

## Definition

An abstract class provides a partial implementation with state and shared behavior. An interface defines a contract that unrelated classes can implement, and can provide default behavior.

| Feature | Abstract class | Interface |
|---|---|---|
| Instance state | Yes | No declared instance fields |
| Constructors | Yes; called by subclass | No |
| Inheritance | One direct class superclass | Multiple interfaces |
| Methods | Abstract and concrete, various visibility | Abstract/default/static; private helper methods since Java 9 |
| Fields | Instance or static | Implicit public static final |
| Instantiate directly | No | No |

A concrete subclass must implement inherited abstract methods. An abstract class need not have any abstract methods; an abstract subclass can defer implementation. Interface methods are generally public unless private helpers; implementing methods cannot reduce visibility. Interface static methods are called using the interface name and not inherited as instance methods.

## Practical example

```java
interface PaymentProcessor {
    void process(int amount);
    default boolean supports(int amount) { return amount > 0; }
    static String type() { return "payment"; }
}
abstract class BaseProcessor implements PaymentProcessor {
    protected final String name;
    BaseProcessor(String name) { this.name = name; }
    protected void validate(int amount) {
        if (!supports(amount)) throw new IllegalArgumentException("amount");
    }
}
class CardProcessor extends BaseProcessor {
    CardProcessor() { super("card"); }
    @Override public void process(int amount) {
        validate(amount);
        System.out.println(name + " " + amount);
    }
}
```

Depend on the interface for interchangeability, use a base class only when shared state and invariants justify inheritance. In a Spring service, constructor-inject an interface with multiple implementations (strategy pattern), rather than using subclassing for every behavior.

## Default-method resolution

- An inherited compatible concrete class method takes precedence over an interface default.
- If interfaces are related, a more specific inherited declaration takes precedence (an abstract declaration can suppress a default).
- Two unrelated competing defaults require an explicit override. A static class method cannot satisfy an instance interface method; a private or insufficiently visible superclass method is not a public implementation.

```java
class Example {
    interface A { default String show() { return "A"; } }
    interface B { default String show() { return "B"; } }
    static class Both implements A, B {
        @Override public String show() { return A.super.show(); }
    }
    static class Parent { public String show() { return "Parent"; } }
    static class Child extends Parent implements A {}
    public static void main(String[] args) {
        System.out.println(new Both().show()); // A
        System.out.println(new Child().show()); // Parent
    }
}
```

Without Both.show the compiler reports conflicting defaults. A.super.show resolves an allowed direct superinterface default explicitly. See [functional interfaces](functional-interfaces-and-lambdas.md) for single abstract method interfaces.

## Interview Answer

An abstract class is suitable for shared state, constructor logic and partial implementation. Interfaces define contracts independent of hierarchy and allow multiple implementation relationships. Java supports default and static interface methods from Java 8 and private helpers from Java 9. I prefer composition and interface injection for interchangeable behavior, using an abstract base class only when the shared implementation is meaningful.

## References

[JLS classes](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS interfaces](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html)
