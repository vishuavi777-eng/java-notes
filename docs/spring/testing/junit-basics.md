# JUnit Jupiter Foundations and Assertions

JUnit is the test execution framework; Mockito is a collaborator mocking library. JUnit Platform discovers and runs engines; Jupiter defines the modern annotations and programming model; Vintage supported legacy JUnit 3/4 tests (deprecated in JUnit 6). Boot 4.1.0 uses Jupiter 6.0.3; JUnit 5-style Jupiter examples remain useful.

## Arrange, Act, Assert

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeeNameTest {
    @Test
    void stripsOuterWhitespace() {
        String input = "  Asha  ";     // arrange
        String result = input.strip(); // act
        assertEquals("Asha", result);  // assert
    }
}
```

This illustrates the pattern; test your own business rule rather than the standard library. Test names state behavior and condition.

| Assertion | Meaning |
|---|---|
| assertEquals(expected, actual) | Value equality |
| assertSame(expected, actual) | Same reference |
| assertTrue / assertFalse | Predicate |
| assertNull / assertNotNull | Null contract |
| assertIterableEquals / assertArrayEquals | Sequence/array contents |
| assertThrows(Type.class, executable) | Type or subtype; returns caught exception |
| assertThrowsExactly | Exact exception type |
| assertDoesNotThrow | No exception; may return result |
| assertAll | Evaluate grouped checks and report multiple failures |
| assertTimeout | Measure duration, not a performance benchmark |

```java
var error = assertThrows(IllegalArgumentException.class,
        () -> EmployeeName.normalize("  "));
assertEquals("Name is required", error.getMessage());
assertAll(
    () -> assertEquals("Asha", result.name()),
    () -> assertNotNull(result.id())
);
```

Illustrative lab normalization and persisted response; the unit save stub must return a persisted-looking result if asserting ID. Avoid assertThrows(Exception.class) that can pass for unrelated failures. Keep only the intended action in the lambda. Floating-point comparisons often require a tolerance. AssertJ fluent assertions and Hamcrest in MockMvc are alternatives, not another test engine.

## Time and assumptions

assertTimeout runs the executable in the invoking thread and checks elapsed time; assertTimeoutPreemptively can run in a separate thread and interrupt, which is hazardous for thread-bound Spring transactions. Use bounded deterministic synchronization for concurrency, not sleeps. Assumptions abort tests when prerequisites are absent, not mark failing behavior as passed. @Disabled needs a reason and tracked follow-up.

## Interview Answer

JUnit runs test methods and checks outcomes. I arrange inputs, execute the real behavior, assert expected values and specific failures. Tests remain independent and deterministic.

[JUnit 6.0.3 user guide](https://docs.junit.org/6.0.3/)
