# Access Modifiers and Packages

## Definition

Access modifiers control which code can access types and members. Use the narrowest visibility that supports the intended API.

| Modifier | Same class | Same package | Subclass outside package | Other package |
|---|---|---|---|---|
| private | Yes | No* | No | No |
| Package-private (no keyword) | Yes | Yes | No | No |
| protected | Yes | Yes | Yes, restricted receiver | No |
| public | Yes | Yes | Yes | Yes, subject to module accessibility |

*Nested types belonging to the same top-level nest can access each other's private members under Java rules.

Top-level types can be public or package-private, not private/protected. Nested member types can use those modifiers. Fields, constructors and methods have their own access rules. Package p1 and p1.sub are different packages.

## Cross-package protected rule

In the package of declaration, protected is accessible to ordinary same-package code. In a subclass outside that package, protected instance access through a qualified receiver requires the receiver's compile-time type to be that subclass or a subtype of it.

The following are separate files:

```text
// p1/A.java
package p1;
public class A {
    protected int x = 10;
}

// p2/B.java
package p2;
import p1.A;
public class B extends A {
    void test(B b, A a) {
        System.out.println(this.x);  // legal
        System.out.println(super.x); // legal
        System.out.println(b.x);     // legal
        // System.out.println(a.x);  // illegal even if a refers to a B
    }
}
```

The restriction prevents a subclass in another package from accessing protected state of an arbitrary superclass instance. Protected constructors have additional rules: a cross-package subclass may invoke super(...), but cannot generally instantiate an arbitrary superclass using new A(...).

## Encapsulation and module access

```java
class Employee {
    private int salary;
    public int getSalary() { return salary; }
    public void setSalary(int salary) {
        if (salary < 0) throw new IllegalArgumentException("salary");
        this.salary = salary;
    }
}
```

Encapsulation protects invariants, not merely hiding fields. Package-private helpers keep implementation details internal to a package. In Java's module system (Java 9+), a public class in an unexported package may not be accessible to another module. Reflection access may also be limited by module opens rules.

## Common Traps

- default access is not a Java modifier keyword.
- A public field in a package-private type is not necessarily reachable from outside.
- protected does not mean "only subclasses"; package peers can access.
- Access is checked using declared types and lexical context, not only runtime objects.
- Overrides may increase visibility, not reduce it.

## Interview Answer

Java has private, package-private, protected and public access. Protected allows same-package access and restricted subclass access across packages. For cross-package instance access, a subclass cannot use an arbitrary superclass-typed receiver. I use private state and a carefully designed public API to protect invariants.

## References

[JLS accessibility](https://docs.oracle.com/javase/specs/jls/se17/html/jls-6.html) · [JLS protected access](https://docs.oracle.com/javase/specs/jls/se17/html/jls-6.html#jls-6.6.2)
