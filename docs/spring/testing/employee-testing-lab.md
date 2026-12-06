# Hands-on Employee Testing Lab

## Goal

Test one small Employee API at multiple levels instead of writing unrelated examples. Separate disposable Maven project (Java 17, Boot 4.1.0 / JUnit Jupiter 6.0.3 / Mockito 5.23.0); no changes to the actual Employee/Task microservices.

[Complete source and test project](https://github.com/vishuavi777-eng/java-notes/tree/docs/technical-refactoring/examples/spring-employee-testing)

Prerequisites: JDK 17+, Maven 3.6.3+, dependency access; Docker-compatible runtime only for the optional MySQL scenario. The app uses H2 on test classpath, a random loopback server port for HTTP tests and ephemeral RSA test keys. No real credentials or production services required.

```bash
cd examples/spring-employee-testing
mvn test
mvn clean verify
# JaCoCo report: target/site/jacoco/index.html
```

Run specific layers with mvn -Dtest=EmployeeServiceTest test (replace class name). All non-container tests are discovered by Surefire; the container tag is excluded by default.

| Class | Exercise |
|---|---|
| EmployeeNameTest | Parameterized input normalization and null/blank rejection |
| EmployeeServiceTest | Controlled repository, captured normalized entity, missing employee and no save on invalid input |
| EmployeeControllerTest | GET, POST 201 + Location, 404 and request validation |
| EmployeeRepositoryTest | Real H2 query, flush and clear |
| EmployeeApiIntegrationTest | POST and independent GET; real service proxy flush/rollback check |
| EmployeeSecurityTest | Synthetic USER/ADMIN, real signed JWT, invalid issuer/audience/expiry/signature, missing token |
| EmployeeMySqlTest | Optional real MySQL container case-insensitive lookup |

The default suite defines 27 expected test invocations, counting parameterized inputs separately; optional MySQL adds one. Counts are calculated from source, not an observed Surefire report.

## Why each layer matters

The plain EmployeeName class validates and normalizes strings. The service saves a normalized entity and returns DTO. MVC tests real request validation while mocking the service. Repository checks actual rows. Full context creates and reads after commit, then invokes the real proxied createThenFail service method; the rollback check compares row count in a new repository call.

Security fixture permits the example create/read routes solely to isolate the testing lesson and protects /employees/admin with ADMIN. The fixture signs test JWTs using temporary RSA keys. The synthetic jwt() tests assert authorization only; signed-bearer cases exercise the actual decoder and claim converter. No production login, real issuer or cookies in this lab.

## Optional target-engine test

```bash
mvn -Pcontainers -Dtest=EmployeeMySqlTest test
```

This enables the tagged container test, starts mysql:8.4, supplies connection details via ServiceConnection, and uses its own disposable create-drop schema. It intentionally fails if mandatory Docker infrastructure is missing; it does not silently skip. Do not connect any of these test settings to a real database.

## Exercise: intentionally break and restore

1. Replace EmployeeName.normalize's strip with unchanged input; normalization, service and full HTTP tests should fail.
2. Remove controller @Valid; blank request should reach service and MVC test should fail.
3. Change derived query to remove IgnoreCase in both declaration and test calls; H2 case-insensitive expectation may fail (collation dependent).
4. Remove @Transactional on createThenFail; independent repository transaction may commit flushed row and rollback assertion should fail.
5. Change ADMIN matcher to authenticated; USER authorization tests should fail.

Restore code after each exercise. The suite should pass with original sources, but no runtime report was generated in this documentation environment.

## What was actually verified

The seven normalization/rejection cases were executed using a framework-independent Java check; all passed. All eleven Java source files parsed with Java 17 syntax under the available Java 21 compiler. Maven, Spring dependencies and Docker runtime are unavailable, so JUnit/Mockito, real Spring HTTP, Hibernate, Testcontainers and JaCoCo execution remain unverified. No coverage percentage is claimed.
