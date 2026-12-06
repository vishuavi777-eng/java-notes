# Annotations, Reflection and Serialization

## Annotations

Annotations attach metadata to declarations or types; they do not execute behavior independently. Tools or frameworks interpret them. RetentionPolicy.SOURCE is discarded by compilation, CLASS is recorded in class files but not generally visible at runtime, RUNTIME is available through reflection. @Target restricts allowed locations.

```java
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Audited {}
@Audited class PaymentService {}
class Example {
    public static void main(String[] args) {
        System.out.println(PaymentService.class.isAnnotationPresent(Audited.class));
    }
}
```

Output: true. @Override is compiler validation; @Inherited applies to class annotations via superclass inheritance, not interface or method inheritance.

## Reflection

Reflection inspects types and may invoke members or construct objects dynamically. It supports framework DI, testing and mapping, but trades away static guarantees.

```java
class Service {
    public String ping() { return "pong"; }
}
class Example {
    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Service.class;
        Object instance = type.getDeclaredConstructor().newInstance();
        System.out.println(type.getMethod("ping").invoke(instance));
    }
}
```

Output: pong. getMethods includes inherited public methods; getDeclaredMethods includes methods declared by the class, including nonpublic ones. Reflection respects access control and Java modules; setAccessible(true) is not an unconditional bypass. Prefer a typed API where possible. InvocationTargetException wraps a failure thrown by the invoked method.

## Native Java serialization

Serializable is a marker interface for Java's built-in object serialization. ObjectOutputStream encodes serializable graphs, ObjectInputStream reconstructs them; static fields and transient fields are not serialized by default. serialVersionUID helps detect incompatible class versions. A Serializable class's ordinary constructor generally does not run during default deserialization; the first non-serializable superclass's accessible no-arg constructor does (records have special rules).

Never deserialize untrusted native Java serialization streams without a carefully designed security strategy; prefer explicit data formats and schemas for service boundaries. ObjectInputFilter can restrict permitted classes and graph limits, but is not a complete guarantee. JSON serialization libraries have their own rules and are not governed by Serializable.

## Interview takeaways

- Annotation retention and targets control metadata availability and location.
- Reflection can fail at runtime even when code compiles; use typed alternatives where feasible.
- transient is not encryption; it only affects default native serialization.
- Java's module boundaries can restrict deep reflection.

See [class loading](jvm/classloader-and-class-lifecycle.md).

## References

[JLS annotations](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html#jls-9.6) · [Class API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Class.html) · [Serialization spec](https://docs.oracle.com/en/java/javase/17/docs/specs/serialization/) · [ObjectInputFilter API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/ObjectInputFilter.html)
