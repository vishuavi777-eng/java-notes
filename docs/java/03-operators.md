# Java Operators and Evaluation Order

## Core operator categories

| Category | Operators | Main rule |
|---|---|---|
| Arithmetic | + - * / % | Numeric promotion; + also concatenates strings |
| Unary | ++ -- + - ! ~ | Pre/post increment differ in returned value |
| Comparison | `< <= > >= == != instanceof` | == compares primitive values or reference identity |
| Logical | `&&`, &#124;&#124;, `!` | Short-circuit AND and OR |
| Bitwise | & , &#124;, ^, ~ | Integer bit operations; & and \| also work on booleans without short-circuit |
| Shifts | `<< >> >>>` | Left, signed right, unsigned right |
| Conditional | ?: | Only selected branch evaluated |
| Assignment | = += -= *= etc. | Compound assignment includes narrowing conversion |

Java evaluates operands left to right, but precedence determines grouping. Avoid unnecessary side effects in expressions.

## Increment and decrement dry runs

```java
int x = 10;
int y = x++ + ++x + x++;
System.out.println(y); // 34
System.out.println(x); // 13
```

First x++ yields 10 then x becomes 11. ++x becomes 12 and yields 12. The last x++ yields 12 then x becomes 13. Total = 34. Postfix returns the old value; prefix returns the updated value. This is deterministic in Java but poor production style.

Other traces: starting x=5, x++ + x++ + ++x yields 19 and x becomes 8; x++ + x++ + x++ yields 18 and x becomes 8.

## Short-circuit behavior

```java
int x = 5;
if (x > 10 && ++x > 6) {}
System.out.println(x); // 5
int y = 0;
if (true || ++y > 0) {}
System.out.println(y); // 0
int a = 0, b = 0;
if (a++ == 0 & b++ == 0) {}
System.out.println(a + " " + b); // 1 1
```

&& skips the right operand when left is false; || skips it when left is true. Boolean & and | evaluate both operands. This makes null checks like value != null && value.isEmpty() safe, whereas single & can still dereference null.

## Ternary operator

```java
int x = 10, y = 20;
int z = x > y ? x++ : y++;
System.out.println(z + " " + x + " " + y); // 20 10 21
```

Only one branch is evaluated. The result type follows conditional-expression rules, including numeric promotion; mixing boxed types and null can be surprising through unboxing.

## Bitwise operations and shifts

For 5 (0101) and 3 (0011): &:1, |:7, ^:6. ~ flips bits. The low bit determines parity: (n & 1) == 0 tests even.

```java
System.out.println(5 & 3); // 1
System.out.println(5 << 1); // 10
System.out.println(-4 >> 1); // -2
System.out.println(-4 >>> 1); // 2147483646
System.out.println(1 << 32); // 1
System.out.println(1 << 2 + 1); // 8
System.out.println((1 & 2) == 0); // true
System.out.println(-1 >>> 1); // 2147483647
```

Right shift >> extends the sign; >>> inserts zeros. int shift count uses only the low five bits (distance & 31); long uses low six. Left shift can overflow. Bit shifting is used in hash spreading, bit masks and flags.

## Precedence (high to low)

Postfix, unary, multiplicative, additive, shifts, relational, equality, bitwise &, ^, |, logical &&, ||, ternary, assignment. Parentheses clarify intent. 1 & 2 == 0 does not compile because equality binds first, producing incompatible int & boolean.

## Common Traps

- 5 + 2 + "x" is "7x"; "x" + 5 + 2 is "x52".
- Reference == does not compare String content.
- % is remainder, not mathematical floor modulus for negative operands; Math.floorMod is useful for nonnegative indices with positive divisor.
- Integer division by zero throws ArithmeticException; floating division by zero can produce infinity or NaN.
- Prefer simple statements rather than several increments in one expression.

## Interview Answer

Java evaluates operands left to right but uses precedence to determine expression grouping. Logical && and || short-circuit, while bitwise operators can also perform non-short-circuit boolean operations. Postfix increment returns the old value and prefix returns the new value. Shifts operate on bit patterns and the shift count is masked.

## References

[JLS expressions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html)
