# Control Flow and Loops

## Branching

if requires a boolean expression; Java does not treat an integer as truthy. Use braces to avoid dangling else and unintended statements outside the condition.

```java
int x = 0;
if (x > 0)
    if (x < 10) System.out.println("A");
    else System.out.println("B");
System.out.println("Done"); // Done
```

else belongs to the nearest unmatched if; because x > 0 is false neither branch executes. Use switch for discrete cases ([modern switch](05-modern-switch.md)).

## Loop selection

| Loop | Use | Condition check |
|---|---|---|
| for | Known range or counter | Before each body |
| enhanced for | Elements of array/Iterable | Each element |
| while | Condition-driven | Before body |
| do-while | At least one pass | After body |

```java
int i = 0;
do {
    i++;
} while (false);
System.out.println(i); // 1
for (int n = 0; n < 5; n++) {
    if (n == 2) continue;
    System.out.print(n);
}
System.out.println(); // 0134
```

A trailing semicolon is an empty statement. In while(x++ < 3); with x initially zero, the condition runs four times and x becomes 4. for(int i=0;i<3;System.out.print(i++)); prints 012 from the update expression, with an empty body.

## Nested loops and labels

A break exits the closest loop/switch; continue skips to the next iteration of the closest loop. A label can target an enclosing loop (continue requires a loop target).

```java
outer:
for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
        if (i == 2 && j == 2) break outer;
        System.out.print(i + "" + j + " ");
    }
}
System.out.println(); // 11 12 13 21
```

| Pattern | Iterations | Complexity |
|---|---:|---|
| Both loops 0..n-1 | n² | O(n²) |
| Inner loop 0..i-1 | n(n-1)/2 | O(n²) |
| Inner counter doubles until n | log n per outer pass | O(n log n) |

For i from 1 to 3, j from 1 to i prints growing rows of 1, 2 and 3 symbols. Reversing i produces decreasing row lengths. In an inner loop starting at i and ending at 3, row lengths decrease even when i increases. With i,j=1..3 and condition i==j, break skips the rest of that row while continue skips only the matching pair. Dry-run using the loop bounds, not the indentation.

## Common Traps

- Accidentally assigning inside a condition: if (x = 10) is invalid for int, but boolean assignment is legal and often a bug.
- Enhanced for is not a replacement for indexed modification; use iterators or supported collection APIs.
- Off-by-one: i < length vs i <= length.
- Infinite loops may be deliberate, but need an exit/interrupt strategy in long-running backend tasks.
- A return from inside a loop exits the method, unlike break.

## Interview Answer

I use for for count-based iteration, enhanced for for sequences, while for condition-driven execution, and do-while when at least one iteration is required. break exits and continue skips an iteration; labeled variants can target an outer loop. I check bounds, branch coverage and time complexity when reviewing nested loops.

## References

[JLS statements](https://docs.oracle.com/javase/specs/jls/se17/html/jls-14.html)
