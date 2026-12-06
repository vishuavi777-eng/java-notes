# Testing Spring Boot Applications

Tests provide evidence that a specified behavior works. Choose the smallest scope that exercises the behavior you want to protect. A unit test is not defined by using Mockito, and a full-context test is not automatically end-to-end.

![Testing scope](../../assets/diagrams/testing-scope-levels.svg)

| Scope | Real components | Typical target |
|---|---|---|
| Unit | Class/value under test | Validation, branching, domain rules |
| MVC slice | MVC binding, validation, controller, filters as configured | HTTP contract, security policy |
| JPA slice | ORM/repository and test DB | Mapping, SQL, constraints |
| Full context mock web | Application wiring, MVC, services, DB | Cross-layer flow without socket |
| Real HTTP | Embedded server and configured components | Network HTTP boundary, committed writes |
| End-to-end | Deployed cooperating services | A few critical workflows |

A test pyramid is a heuristic, not a mandated proportion. Prefer fast deterministic tests plus enough boundary/integration coverage of risk. A contract test checks communication expectations independently of an entire deployed system.

## Version baseline

Java 17, Spring Boot 4.1.0 manages JUnit Jupiter **6.0.3** and Mockito **5.23.0**. The familiar JUnit 5 Jupiter model (annotations, assertions, extensions, parameterized tests) applies; JUnit 6 requires Java 17+. Use the Boot-managed versions rather than forcing older JUnit artifacts. Boot 4 removed Boot's deprecated MockBean/SpyBean; use Spring Framework's MockitoBean/MockitoSpyBean. Boot 4 uses modular test starters and relocated slice packages.

## Learning order (interview priority)

1. [JUnit foundations and assertions](junit-basics.md)
2. [Test lifecycle and parameterized tests](junit-lifecycle-parameterized.md)
3. [Mockito test doubles](mockito-core.md)
4. [Stubbing, verification and captors](mockito-stubbing-verification.md)
5. [Service unit test](service-unit-test.md)
6. [MockMvc controller test](mockmvc-controller-test.md)
7. [Repository test](repository-test.md)
8. [Integration test](integration-test.md)
9. [Security testing](security-testing.md)
10. [Testcontainers and external boundaries](testcontainers.md)
11. [Coverage and CI](coverage-and-ci.md), [common traps](common-testing-traps.md)
12. [Employee testing lab](employee-testing-lab.md)

## Interview Answer

I test business rules with plain JUnit and Mockito, the HTTP contract with a web slice, mappings and queries with a database test, and critical workflows with the full application. I use actual infrastructure where behavior depends on it, and focus assertions on outcomes rather than test count.

[Boot 4.1 testing](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html) · [Boot 4.1.0 dependency BOM](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-dependencies/4.1.0)
