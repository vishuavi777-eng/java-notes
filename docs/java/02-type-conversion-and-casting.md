# Type Conversion and Casting

## Definition

Conversion changes the type of a value. Java performs certain conversions implicitly; others require an explicit cast. Casting a reference changes how the compiler treats that reference, not the actual object.

## Primitive conversion

Widening usually requires no cast. Numeric widening paths include byte → short → int → long → float → double and char → int → long → float → double. Widening from int/long to float or long to double can lose precision.

Narrowing requires an explicit cast in ordinary assignment. Integral narrowing discards high bits; conversion from floating point to integer truncates toward zero (NaN becomes zero and out-of-range values saturate to the target int/long limit before any further narrowing). boolean cannot be converted to/from numeric types.

```java
int n = 130;
byte b = (byte) n;
System.out.println(b); // -126
System.out.println((int) -10.9); // -10
long large = 16_777_217L;
float f = large; // loses precision
System.out.println((long) f); // 16777216
```

## Numeric promotion and assignment

byte, short and char operands are normally promoted to int in arithmetic. With binary numeric promotion, double dominates float, float dominates long, long dominates int; otherwise the result is int. The operation is evaluated before assignment.

```java
byte a = 10, b = 20;
int sum = a + b;
final int constant = 10;
byte c = constant; // representable constant expression
byte d = 100;
d += 1; // implicit narrowing cast
System.out.println(sum + " " + c + " " + d); // 30 10 101
System.out.println(5 / 2); // 2
System.out.println(5 / 2 * 1.0); // 2.0
System.out.println(5 * 1.0 / 2); // 2.5
```

byte x = a + b does not compile (unless a and b are suitable constant variables). x += y behaves approximately like x = (type of x)(x + y), with x evaluated once. This can silently narrow/overflow. Similar rules apply to increment and decrement.

## Reference casting

Upcasting: subtype reference to a supertype, implicit. Downcasting: explicit, legal only in a compatible casting context; the runtime checks actual object type.

```java
class Animal {}
class Dog extends Animal { void bark() { System.out.println("woof"); } }
class Example {
    public static void main(String[] args) {
        Animal animal = new Dog();
        Dog dog = (Dog) animal;
        dog.bark(); // woof
        if (animal instanceof Dog d) {
            d.bark(); // woof
        }
    }
}
```

An Animal instance cannot be cast to Dog just because the types have an inheritance relationship. That compiles in a compatible context but fails at runtime with ClassCastException. Casting null to a reference type produces null; dereferencing it causes NullPointerException. instanceof returns false for null.

## Boxing and unboxing

int → Integer via boxing, Integer → int via unboxing. Null Integer unboxing throws NullPointerException. Java does not perform arbitrary widening-plus-boxing combinations: Long value = 1 does not compile, but Long value = 1L does.

## Common Traps

- Widening is not always lossless.
- (double)(5 / 2) is 2.0; (double)5 / 2 is 2.5.
- A cast cannot transform an Animal object into a Dog.
- Compound assignment can hide narrowing and overflow.
- Reference assignment never copies the object.

## Interview Answer

Widening conversions are usually implicit, while narrowing requires explicit casting and can lose information. Arithmetic on byte, short and char generally promotes to int. Upcasting a reference is safe; downcasting is runtime checked. I prefer instanceof pattern matching before casting if the actual type is uncertain.

## Quick Revision

- Primitive promotion and reference casts are different.
- Integer division truncates before assignment.
- Compound assignment includes a cast.
- Null unboxing throws NPE.

## References

[JLS conversions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-5.html) · [JLS expressions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html)
