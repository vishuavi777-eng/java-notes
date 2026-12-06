# JUnit Lifecycle and Parameterized Tests

![Jupiter lifecycle](../../assets/diagrams/testing-junit-lifecycle.svg)

| Annotation | Timing |
|---|---|
| @BeforeAll | Once before all tests in class; usually static |
| @BeforeEach | Before each test invocation |
| @Test | One test |
| @AfterEach | After each test invocation, used for cleanup |
| @AfterAll | Once after all tests; usually static |
| @DisplayName | Human-readable label |
| @Nested | Group related tests |

Default PER_METHOD lifecycle creates a fresh test instance per invocation. PER_CLASS reuses one instance and allows nonstatic BeforeAll/AfterAll; reset mutable state. Test order is not a business dependency. Spring context caching is independent of JUnit instance lifecycle. Extensions participate in lifecycle (MockitoExtension initializes mocks, SpringExtension provides TestContext).

## Parameterized tests

```java
@ParameterizedTest
@ValueSource(strings = {"Asha", "  Asha  ", "\tAsha\n"})
void normalizesName(String input) {
    assertEquals("Asha", EmployeeName.normalize(input));
}

@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {" ", "\t"})
void rejectsMissingName(String input) {
    assertThrows(IllegalArgumentException.class, () -> EmployeeName.normalize(input));
}
```

Each argument set is a separate invocation with lifecycle callbacks. Use junit-jupiter-params (included by appropriate test starter).

| Source | Use |
|---|---|
| ValueSource | One primitive/string/class argument |
| NullSource / EmptySource / NullAndEmptySource | Null/empty applicable reference types |
| CsvSource | Multiple simple values |
| EnumSource | Enum choices |
| MethodSource | Rich objects and multiple arguments |

```java
@ParameterizedTest
@CsvSource({"' Asha ', Asha", "' Ravi ', Ravi"})
void normalizes(String input, String expected) {
    assertEquals(expected, EmployeeName.normalize(input));
}

static Stream<Arguments> names() {
    return Stream.of(Arguments.of("  Asha", "Asha"), Arguments.of("Ravi", "Ravi"));
}

@ParameterizedTest
@MethodSource("names")
void normalizesFromFactory(String input, String expected) {
    assertEquals(expected, EmployeeName.normalize(input));
}
```

MethodSource factory usually static (PER_CLASS permits instance methods); imports org.junit.jupiter.params/ provider and java.util.stream.Stream. CSV quoting/empty/null behavior is defined by source; prefer MethodSource for complex cases.

## Practical organization

Use BeforeEach for small common fixtures, per-test setup for behavior-specific stubs; AfterEach for resources not auto-managed. @TempDir provides isolated temp directory. Do not repeat expensive context startup for each method; Spring caches compatible contexts. Prefer meaningful named inputs/outputs rather than a huge obscure table.

## Interview Answer

JUnit creates a fresh instance per test by default. BeforeEach/AfterEach surround every test, BeforeAll/AfterAll run once per class. Parameterized tests execute the same behavior with multiple inputs and independent lifecycle.

[JUnit lifecycle and parameterized tests](https://docs.junit.org/6.0.3/)
