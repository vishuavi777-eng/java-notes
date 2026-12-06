# Integration Test

## What does full-context testing add?

@SpringBootTest loads application configuration and real bean wiring. It is useful to detect missing beans, configuration, transactions and cross-layer behavior. Integration testing is a scope, not one annotation.

| WebEnvironment | Behavior |
|---|---|
| MOCK (default) | Mock web environment; use AutoConfigureMockMvc for MVC |
| RANDOM_PORT | Real embedded server on ephemeral port |
| DEFINED_PORT | Real server at configured port; collision risk |
| NONE | Application context without web environment |

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"server.address=127.0.0.1",
                  "spring.datasource.url=jdbc:h2:mem:employee-api-integration"})
class EmployeeApiIntegrationTest {
    @LocalServerPort int port;
    // Java HttpClient POST /employees, then GET returned Location
}
```

Full code in the [lab](employee-testing-lab.md). A separate GET after POST verifies commit/read boundary. Assert response, persisted state and negative paths. Stub only unstable external boundaries; replacing every internal component makes this a deceptive integration test.

## Transaction and thread trap

![Real-server test transaction boundary](../../assets/diagrams/testing-http-transaction.svg)

A Spring test-managed @Transactional test can roll back DB work on its own thread. RANDOM_PORT processes requests on server threads with their own transactions; test rollback will not undo committed HTTP writes. Use isolated DB and explicit cleanup (or disposable schema), not shared production tables. Avoid transaction annotations on real-server test methods if expecting rollback of request writes.

To test a transactional service rollback, invoke the **real proxied bean** from a test with no enclosing transaction. After expected exception, verify in a separate transaction/read. A test-managed transaction might mask missing service annotations; assert committed state beyond boundary. Don't use preemptive timeouts for thread-bound transactions.

## Context caching and configuration

Spring TestContext caches contexts by configuration, profiles, properties and bean overrides. Same compatible config can reuse context across test classes; do not assume each test gets fresh DB data. @DirtiesContext invalidates cache, costly; prefer explicit isolation. @TestConfiguration adds test-only beans; @ActiveProfiles and @DynamicPropertySource configure the environment. Guard against real external calls; default profiles should never accidentally reach production.

## Interview Answer

@SpringBootTest verifies real wiring and cross-layer behavior. MOCK plus MockMvc avoids a socket; RANDOM_PORT verifies real HTTP. Cleanup matters because server transactions are not rolled back by the test thread.

[Spring Boot test environments](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html) · [Spring TestContext transactions](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html)
