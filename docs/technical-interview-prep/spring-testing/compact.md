# JUnit, Mockito, and Spring Testing — Compact Interview Notes

[Canonical testing roadmap](../../spring/testing/index.md) · [Checked-in Employee testing lab](../../spring/testing/employee-testing-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Test scope diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## What kind of test should you write?

A **unit test** checks one class or unit of behavior. You can give the class a mock for a dependency it calls. An **integration test** checks that real parts work together, such as a repository and database. An **end-to-end test** checks a user journey through the running pieces of the system.

Use many small tests for rules and edge cases. Add integration tests for parts that need to work together, and end-to-end tests for important journeys. This balance is often called the **test pyramid**. Choose the test based on what could fail.

## JUnit basics

JUnit Jupiter gives you annotations and assertions to write Java tests. **Arrange, Act, Assert** means set up the input, run the code, and check the result. Name the test after the behavior you expect. `assertEquals` compares an expected value with the actual one. `assertThrows` checks an exception and returns it so you can inspect it.

`@BeforeEach` and `@AfterEach` run for every test. They help prepare and clean up test data. `@BeforeAll` and `@AfterAll` run once for the test class. Use `@ParameterizedTest` when the same behavior should work for several inputs. Each input gets its own result.

## Mockito and test doubles

A **mock** stands in for a dependency. You can tell it what to return and check how it was used. **Stubbing** means setting up that return value or failure. A **spy** uses a real object and normally runs its methods. Mock a dependency you want to control and keep the class you are testing real.

`@Mock` creates a mock for a test. With JUnit, `MockitoExtension` can set it up before the test runs. `@InjectMocks` can create the class under test and supply the mocks. Calling its constructor yourself also works. `@MockitoBean` puts a mock into a Spring test context, so Spring can inject it into a controller or another bean.

## Stubbing, matchers, and verification

Use `when(...).thenReturn(...)` to give the dependency a result. Use `thenThrow` to test a failure. For a spy, `doReturn` can set up the answer without calling the real method during setup.

Matchers let you match a type or a value. If you use a matcher for one argument, use matchers for all arguments in that call. For example, use `eq(id)` for the exact ID and `any(Request.class)` for an object of that type.

Use `verify` to check a call that matters to the behavior. Use `never()` when a specific method should stay untouched. An `ArgumentCaptor` lets you check the actual values inside an object passed to the dependency. Check the result as well when the caller expects a return value.

## Controller testing with MockMvc

`@WebMvcTest` loads the Spring MVC layer for the selected controller. Use `@MockitoBean` to supply its service if the controller only needs a controlled result. **MockMvc** sends a test request through Spring MVC without starting a server. You can check the status, headers, and JSON and exercise validation.

In the Employee API lab, the blank-name request returns 400 before it calls the service. A direct call to the controller method skips the request validation step. If the route uses Spring Security, keep the relevant filters when the goal is to test who can access it.

## Repository testing with @DataJpaTest

`@DataJpaTest` loads repositories, entities, and database support. Its tests normally roll back after each test. Use it to check that a query, mapping, or database rule works. Flush writes when you need to check the SQL or constraints. Clear the persistence context if the goal is to read the data again from the database.

H2 is easy to start for a test. Use the same database engine as production when the test needs its SQL features or locking rules. Testcontainers can start that database for an integration test.

## Full tests with @SpringBootTest

`@SpringBootTest` loads the full application context. The default can work with MockMvc and no running server. Use `RANDOM_PORT` with an HTTP client to send a real request to a server. This can check controller, service, and repository wiring together.

The server handles a real HTTP request on a different thread from the test. You need cleanup or a fresh test database for writes made by that server. A transaction on the test method cannot roll those writes back.

## Test quality and coverage

Use clear assertions for success, errors, and important boundary values. Make each test independent. Use fixed test data and control time when time affects the result. Verify the few calls that matter to the behavior so normal refactoring stays easy.

JaCoCo reports which lines and branches the tests run. Use it to find paths you may have missed. The assertions tell you whether your tests actually check the outcome.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What is the difference between a unit test and an integration test?"

    A unit test checks one class or behavior with dependencies I control. An integration test checks real parts together. I'd unit test the name-cleaning rule and integration test a query against a database.

    **Follow-up** — When would you also add a full end-to-end test?

??? question "2. When do you use a parameterized test?"

    I'd use it when the same behavior needs several inputs. Each input runs as its own test case, so I can see which case failed.

    **Follow-up** — What is the difference between `@BeforeEach` and `@BeforeAll`?

??? question "3. What is the difference between a mock and a spy?"

    A mock gives me controlled behavior without running the real dependency. A spy starts with a real object and normally runs its methods. I'd use a spy only when some real behavior is useful in the test.

    **Follow-up** — Why use `doReturn` when stubbing a spy?

??? question "4. What is the difference between @Mock and @MockitoBean?"

    `@Mock` creates a Mockito object for a test. `@MockitoBean` registers a mock in the Spring test context so Spring-managed beans can receive it.

    **Follow-up** — When would you use `@InjectMocks`?

??? question "5. When is an ArgumentCaptor useful?"

    I use it when I need to check what the service passed to another object. In the lab, it shows whether the service sent the trimmed name to the repository.

    **Follow-up** — What happens if you mix a matcher with a plain value in the same call?

??? question "6. Why use MockMvc instead of calling the controller directly?"

    MockMvc runs the request through Spring MVC. That lets me test routing, JSON, validation, and the status code. Calling the method directly only checks what its Java code does with the object I pass it.

    **Follow-up** — How would you check that a blank name never reaches the service?

??? question "7. What does @DataJpaTest check?"

    It checks repositories and entity mapping with database support. I can insert test data and run the real repository query. The test normally rolls back afterward.

    **Follow-up** — When would you choose a MySQL container instead of H2?

??? question "8. When would you choose @SpringBootTest with RANDOM_PORT?"

    I'd use it when I want a real HTTP request to go through the full app. For example, I can create an employee and read the saved record back in another request.

    **Follow-up** — Why does the test need to clean up the server's writes?
