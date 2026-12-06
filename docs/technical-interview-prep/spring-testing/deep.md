# JUnit, Mockito, and Spring Testing — Deep Preparation

[Canonical testing roadmap](../../spring/testing/index.md) · [Checked-in Employee testing lab](../../spring/testing/employee-testing-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Test scope diagram](diagrams.md)

The [Employee API lab](tutorial.md) tests one part of the system at a time, then runs a real HTTP request through the whole application. Its tests check different things. The service trims an employee's name. MVC turns invalid input into a 400 response. The repository runs a case-insensitive query. The full test creates an employee and reads it in a second request.

## 1. Choose the test scope

| Scope | What runs | What to check |
| --- | --- | --- |
| Unit test | The Java class and the dependencies you supply. | Business rules, return values, and important calls to collaborators. |
| MVC slice | The controllers and Spring MVC components selected for the test, with required collaborators supplied separately. | Request mapping, JSON, validation, error responses, and configured filters. |
| JPA slice | Repositories, entities, and database infrastructure. | Mapping, queries, constraints, and database behavior. |
| Full application test | The Spring Boot context. Choose a mock web environment or a real server. | Wiring and behavior across controller, service, and repository. |
| End-to-end test | A user journey across the relevant running components. | A few important workflows that depend on the deployed pieces working together. |

A **test pyramid** is a way to balance speed and confidence. Run many small tests for rules and edge cases, fewer integration tests for component boundaries, and a smaller set of end-to-end tests for key journeys. Choose the smallest test that can see the failure. A mock repository cannot tell you if a database query is wrong. A full server is unnecessary when you only want to test how a service normalizes a string. [Spring Boot testing scopes](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html) · [Spring Boot test slices](https://docs.spring.io/spring-boot/appendix/test-auto-configuration/slices.html)

## 2. JUnit Jupiter, assertions, and lifecycle

**JUnit Jupiter** provides Java test annotations and assertions. The **JUnit Platform** discovers and runs tests through engines. The extracted chat uses JUnit 5 terms. The lab uses the same Jupiter annotations with the JUnit version managed by Spring Boot 4.1.0. [JUnit overview](https://docs.junit.org/current/user-guide/)

Use **Arrange, Act, Assert**. Prepare the input and dependencies, call the behavior under test, then check what happened. Name the test for that behavior, such as `rejectsBlankNameBeforeCallingService`. Include success cases, failures, and useful boundary values.

- `assertEquals(expected, actual)` compares values. `assertTrue` checks a condition. Use the assertion that gives a helpful failure message.
- `assertThrows` checks the exception type or a subtype and returns the thrown exception. You can then check a relevant field or message when it is part of the contract. Use `assertThrowsExactly` if the exact type matters.
- `assertAll` runs several assertions and reports their failures together. For example, you can check two independent fields in one response.
- `@BeforeEach` and `@AfterEach` run for every test or parameterized invocation. Use them for fresh fixtures and cleanup. `@BeforeAll` and `@AfterAll` run once per class and are usually static. With `@TestInstance(PER_CLASS)`, JUnit can call instance methods for those hooks, so take care with shared mutable state.

`@ParameterizedTest` repeats one behavior for several inputs. Use `@ValueSource` for one argument at a time, `@CsvSource` for rows of inputs and expected values, or `@MethodSource` when cases need Java objects. Every invocation is reported separately. [JUnit User Guide](https://docs.junit.org/current/user-guide/)

## 3. Mockito and test doubles

A **test double** takes the place of a dependency. **Stubbing** defines the answer you want it to return. A **mock** can also record calls so the test can verify them. A **spy** wraps a real object and normally calls real methods unless they are stubbed. Mockito uses the same mock object for stubbing and verification.

Mock a dependency when you want to control its result or isolate an external boundary, such as a repository or HTTP client. Keep the class whose behavior you are testing real. In the lab, Mockito gives the service an empty result from `findById`. The service still runs its real code and decides how to report the missing employee.

`@Mock` creates a mock for the test. `@ExtendWith(MockitoExtension.class)` initializes mocks for Jupiter. `@InjectMocks` can build the object under test and try to inject its mocks. You can also call the constructor explicitly, as the lab does. `@MockitoBean` provides a mock inside a Spring test context, so a controller created by Spring can receive it. Older code may use Spring Boot's `@MockBean`. Use `@MockitoBean` with the Boot version in this lab. [Mockito API documentation](https://github.com/mockito/mockito/blob/main/mockito-core/src/main/java/org/mockito/Mockito.java) · [Spring @MockitoBean and @MockitoSpyBean](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-mockitobean.html)

## 4. Stub inputs and verify behavior

`when(repository.findById(99L)).thenReturn(Optional.empty())` controls the result of a lookup. Use `thenThrow` for a dependency failure and `doThrow` when stubbing a void method. For spies, `doReturn(...).when(spy).method(...)` can stub a method without calling the real implementation while setting up the test.

A matcher tells Mockito which arguments a setup or verification applies to. Use the actual values for simple calls. If you use a matcher for one parameter, use matchers for all parameters in that call. For instance, use `eq(id)` with `any(Request.class)`. A typed `any(Request.class)` matches non-null values of that type. Use `isNull()` when null is part of the behavior, and primitive matchers such as `anyLong()` when the method expects primitives.

`verify(repository).save(...)` checks one call by default. `never()` checks that a call did not happen. You can use `verifyNoInteractions` when an invalid request must stop before reaching any method on the dependency. An **ArgumentCaptor** captures the actual argument so JUnit can check its fields. In the lab, the service creates an Employee. The captor checks the value sent to the repository.

Verify interactions that matter to the contract. If a method returns the correct result, verifying every helper call can make the test fail after a harmless refactor. Set up only the stubs a test uses. Strict stubbing helps point out unused setup and calls that use different arguments from the stub. [Mockito stubbing, matchers, verification, and spies](https://github.com/mockito/mockito/blob/main/mockito-core/src/main/java/org/mockito/Mockito.java)

## 5. Test a controller through Spring MVC

`@WebMvcTest(EmployeeController.class)` starts a slice for Spring MVC. The controller, request conversion, and validation can run normally. Supply a service mock with `@MockitoBean` when the use case needs one. MockMvc calls Spring MVC with test request and response objects. You can check the status, headers, and JSON without starting an embedded server.

The lab checks a successful GET, a missing employee, and a blank name. The blank JSON uses a real request conversion and validation path. The mock then shows that the request stopped before the service. Calling the controller method directly would pass it a Java object and skip those MVC steps. [Spring MockMvc](https://docs.spring.io/spring-framework/reference/testing/mockmvc.html) · [Spring Boot MVC tests](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)

In an application with Spring Security, keep the relevant filters and security configuration in the test when access is part of the behavior. Spring Security test support can supply a test user or JWT for checking an authorization rule. A test user proves the rule for that identity. Checking real token validation needs a test that sends a token through the decoder. [Spring Security MockMvc support](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/index.html)

## 6. Test a repository and the database

`@DataJpaTest` starts the JPA part of the app and uses a test data source. The test runs in a transaction that rolls back by default. For a query test, create records with clear values, flush them, clear the persistence context if you want a fresh read, then check the query result. A test that only reads the same managed object may miss database mapping problems. A test that exits before flush may miss SQL or a constraint error.

Use an embedded database for a quick test when its behavior fits the goal. If the query uses native SQL, database-specific constraints, or locking that must match production, use the same database engine in a test container. An H2 pass only tells you how that query behaved on H2. Spring Boot can configure connection details for Testcontainers through `@ServiceConnection`. [Spring Boot JPA tests](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html) · [Spring Boot Testcontainers support](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html)

## 7. Test the full Spring Boot application

Use `@SpringBootTest` to start the full application context. The default web environment uses a mock setup, so it can pair with `@AutoConfigureMockMvc` to test all MVC layers and the real service while skipping a network port. Use `webEnvironment = RANDOM_PORT` when you want a real server and an HTTP client. The lab uses a real port and tests both create and read requests.

A real server handles requests on a different thread from the test. A transaction on the test method cannot automatically roll back writes made by that server thread. Use disposable test data, explicit cleanup, or a fresh database when necessary. Keep each test independent and use a test-only data source. [Spring Boot test web environments and rollback](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)

## 8. Coverage and tests that stay useful

JaCoCo can show the lines and branches executed by tests. Use coverage to find missed behavior. An executed line can still have a weak assertion, and branch coverage does not count exception handling as branches. Read the tests and ask what failure each one would catch. Add a targeted regression test when a bug exposes a missing case. [JaCoCo coverage counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)

Keep fixtures small and choose test data that makes the expected behavior visible. Use a fixed clock or a controlled collaborator for time-sensitive work. Avoid real external calls in unit tests. In a test suite that checks true integration, isolate the test services and clean up their state. Remove a behavior locally to see whether its test fails, then restore it. The lab includes three changes you can use for this check.

## Explain it aloud

> I use JUnit to run the tests and Mockito to control collaborators in service unit tests. For an HTTP contract, I use MockMvc with a Spring MVC slice so JSON conversion and validation run. For queries, I use a JPA test with a database. I keep a few full Spring Boot tests for flows that need real wiring, such as creating an employee and reading it in another request.
