# Traditional and Modern Switch

## Traditional switch

In Java 17 without preview features, switch accepts byte, short, char, int, their wrappers, enum and String (not long, float, double or boolean). Null selector throws NullPointerException for reference selectors under ordinary Java 17 switch semantics. Case labels must be appropriate compile-time constants or enum constants, distinct within a switch.

```java
int x = 1;
switch (x) {
    case 1: System.out.print("A");
    default: System.out.print("B");
    case 2: System.out.print("C");
}
System.out.println(); // ABC
```

Fall-through occurs without break (even through default). Cases need not be ordered by value. default can appear anywhere. An ordinary non-final int variable is not a legal constant case label.

## Switch expressions (Java 14+)

Arrow cases do not fall through. Switch expressions return a value and must be exhaustive. Multiple labels can share one case. A block uses yield to return its value, not break.

```java
int day = 2;
String label = switch (day) {
    case 1, 3, 4, 5 -> "Weekday";
    case 2 -> {
        String name = "Tuesday";
        yield name;
    }
    case 6, 7 -> "Weekend";
    default -> "Invalid";
};
System.out.println(label); // Tuesday
```

Arrow rules also work in switch statements. Colon-style switch expressions can use yield. A statement need not be exhaustive under the ordinary Java 17 rules; an expression must be.

```java
enum Status { OPEN, DONE }
Status status = Status.OPEN;
String code = switch (status) {
    case OPEN -> "O";
    case DONE -> "D";
};
System.out.println(code); // O
```

For an enum expression covering every declared constant, explicit default is not required. If a new enum constant is introduced later, recompile clients and revisit exhaustiveness.

## Version traps

- String switch: Java 7.
- Switch expressions and arrow rules: permanent in Java 14.
- Pattern matching for switch: preview in Java 17; permanent in Java 21. It requires a different version/preview setup; not included in the ordinary Java 17 examples.
- Pattern matching for instanceof is permanent from Java 16; see [modern Java](modern-java-features.md).

## Interview Answer

Traditional switch can fall through and uses break; modern switch expression returns a value, supports grouped arrow cases and must be exhaustive. A block uses yield. On Java 17 I use enum or String switch expressions for clear status mapping and avoid preview pattern switch unless explicitly enabled.

## References

[JLS switch statements](https://docs.oracle.com/javase/specs/jls/se17/html/jls-14.html) · [JLS expressions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html) · [Java language updates](https://docs.oracle.com/en/java/javase/17/language/java-language-changes-summary.html)
