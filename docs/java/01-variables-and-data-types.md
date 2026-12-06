# Variables and Data Types

## Definition

A variable is a named storage location with a declared type. A primitive variable holds a primitive value; a reference variable holds a reference to an object or null. Java is statically typed: the declared type controls which operations are legal at compile time.

## Primitive types

| Type | Width / representation | Example |
|---|---|---|
| byte | 8-bit signed, -128 to 127 | byte b = 10; |
| short | 16-bit signed | short s = 120; |
| int | 32-bit signed | int n = 42; |
| long | 64-bit signed | long n = 10_000_000_000L; |
| float | IEEE 754 binary32 | float f = 5.5f; |
| double | IEEE 754 binary64 | double d = 5.5; |
| char | 16-bit unsigned UTF-16 code unit | char c = 'A'; |
| boolean | true or false; no specified language storage size | boolean active = true; |

Integer types use two's complement. Integer arithmetic can overflow silently; use Math.addExact when overflow must be detected. Floating-point values cannot represent all decimal fractions exactly; for financial decimal arithmetic consider BigDecimal constructed from a string. A char is not necessarily one Unicode character: supplementary characters need two UTF-16 code units.

Boolean supports logical operations, not numeric conversions. JVM implementation storage for boolean depends on representation and context; do not give a universal byte count.

## Reference types and variable categories

Classes, interfaces and arrays are reference types. String is a class, not a primitive. A reference is not a guaranteed raw memory address in Java.

| Kind | Lifetime / ownership | Initial value |
|---|---|---|
| Local | Method/block execution, scope determines accessibility | Must be definitely assigned before reading |
| Parameter | Per invocation, receives copied argument | Argument value |
| Instance field | Per object | Default then initialization |
| Static field | Per loaded class (class-loader identity matters) | Default then class initialization |
| Array element | Per array object | Default |

Default values: numeric 0 (floating 0.0), char '\u0000', boolean false, reference null. A local declaration does not automatically receive a default usable value. Fields can be shadowed by parameters; this.field disambiguates.

## Core Example

```java
class Example {
    static int count;
    int age;
    boolean active;
    String name;
    public static void main(String[] args) {
        Example e = new Example();
        int local = 25;
        System.out.println(e.age + " " + e.active + " " + e.name); // 0 false null
        System.out.println(count + " " + local); // 0 25
        long large = 10_000_000_000L;
        float rate = 5.5f;
        System.out.println(large + " " + rate); // 10000000000 5.5
    }
}
```

Without L, 10000000000 is not a valid int literal in this assignment; without f, 5.5 is double and cannot implicitly narrow to float. A floating literal suffixed d is double.

## Constants, boxing and class initialization

A constant variable is final, has primitive or String type, and is initialized with a constant expression. A reference declared final is not necessarily a compile-time constant.

| Declaration | Compile-time constant? |
|---|---|
| static final int A = 10 | Yes |
| static final String S = "Hel" + "lo" | Yes |
| static final Integer B = 10 | No (wrapper reference) |
| static final String S = new String("Hello") | No |
| static final String S = readValue() | No |

References to constant fields may be inlined into client bytecode; reading a constant field need not initialize its declaring class. Changing a published constant requires recompiling dependent clients. See [class lifecycle](jvm/classloader-and-class-lifecycle.md) and [String pool](jvm/string-pool-and-object-creation.md).

## Common Traps

- int division truncates toward zero before assignment to double.
- Autoboxing can allocate or reuse an Integer; == compares references between wrapper operands. See [arrays and wrappers](14-arrays-and-wrapper-classes.md).
- Static field storage layout is a VM implementation choice, not a Java language guarantee.
- Scope, lifetime and object reachability are related but different; an object can outlive the method that created it.

## Interview Answer

Java has eight primitive types and reference types. Primitive variables contain values, references identify objects, and fields receive default values while local variables must be initialized before use. Static fields belong to a loaded class; instance fields belong to each object. Compile-time constants require final primitive or String values initialized with constant expressions.

## Quick Revision

- byte/short/int/long: 8/16/32/64 bits; char: 16-bit code unit.
- float/double: 32/64 bits; boolean storage is implementation-dependent.
- Java passes primitive and reference values by value.
- String is immutable, not primitive.
- final Integer is not a constant variable.

## References

[JLS types and variables](https://docs.oracle.com/javase/specs/jls/se17/html/jls-4.html) · [JLS lexical structure](https://docs.oracle.com/javase/specs/jls/se17/html/jls-3.html)
