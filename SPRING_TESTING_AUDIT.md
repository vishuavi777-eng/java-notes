# Milestone 8 — JUnit, Mockito and Spring Boot Testing

## Baseline and scope

Reviewed six canonical testing pages, four existing technical-interview-prep pages and Spring quick revision/tracker against original **Branch · JUnit Mockito Masterclass Roadmap** (JUnit 5, assertions, lifecycle, parameterized tests, Mockito core, stubbing, verification, matchers/captors, service and MVC testing, interview priorities, JaCoCo and integration backlog). Earlier deep notes and inline lab already teach several key ideas. Canonical pages were too brief and the MVC example used removed @MockBean. Preserve existing URLs and older interview notes with canonical links; do not publish conversations.

The learning version remains Java 17 / Boot 4.1.0. Its BOM manages Jupiter 6.0.3, Mockito 5.23.0 and Testcontainers 2.0.5. JUnit 5 concepts remain applicable to Jupiter 6. Use Boot 4's modular slice starters and Spring Framework MockitoBean, not older Boot MockBean/SpyBean.

| Concept | Baseline | Revised canonical destination |
|---|---|---|
| Unit, slice, integration, end-to-end, pyramid | Basic | [Overview](docs/spring/testing/index.md) |
| JUnit Platform/Jupiter, AAA, assertion types, expected exceptions | Partial/scattered in deeper notes | [JUnit foundations](docs/spring/testing/junit-basics.md) |
| Lifecycle annotations, default per-method, per-class | Partial | [Lifecycle](docs/spring/testing/junit-lifecycle-parameterized.md) |
| ValueSource, CSV, null/empty, MethodSource | Partial | [Parameterized tests](docs/spring/testing/junit-lifecycle-parameterized.md) |
| Dummy/stub/fake/mock/spy, Mock/InjectMocks/extension | Partial | [Mockito core](docs/spring/testing/mockito-core.md) |
| MockBean migration; MockitoBean/MockitoSpyBean vs plain mocks | Inaccurate in canonical MVC | [Mockito core](docs/spring/testing/mockito-core.md) |
| Stubbing, doReturn/when spies, void methods, thenAnswer | Partial | [Stubbing and verification](docs/spring/testing/mockito-stubbing-verification.md) |
| Matchers, primitive/null, all-arguments rule | Partial | [Stubbing and verification](docs/spring/testing/mockito-stubbing-verification.md) |
| times/never/InOrder, captor, strictness | Partial | [Stubbing and verification](docs/spring/testing/mockito-stubbing-verification.md) |
| Service rules, meaningful interactions, failure paths | Basic | [Service unit test](docs/spring/testing/service-unit-test.md) |
| MVC slice, binding/validation, HTTP JSON/headers/error cases | Partial | [MockMvc](docs/spring/testing/mockmvc-controller-test.md) |
| JPA slice, flush/clear, rollback, constraints | Partial | [Repository test](docs/spring/testing/repository-test.md) |
| Full-context MOCK/RANDOM_PORT, thread/transaction boundary, context cache | Partial | [Integration test](docs/spring/testing/integration-test.md) |
| Security test identity vs real decoder, 401/403, CSRF | Limited | [Security testing](docs/spring/testing/security-testing.md) |
| Testcontainers 2 and ServiceConnection, external HTTP boundaries | Basic | [Testcontainers](docs/spring/testing/testcontainers.md) |
| JaCoCo metrics, lifecycle, reports, CI | Partial | [Coverage and CI](docs/spring/testing/coverage-and-ci.md) |
| Determinism, mocks and test quality | Basic | [Testing traps](docs/spring/testing/common-testing-traps.md) |
| Practical coherent project | Existing four-layer inline manual tutorial; no checked-in project | [Employee testing lab](docs/spring/testing/employee-testing-lab.md) |

## Delivered

Six canonical pages rewritten; eight new lessons; three new SVG diagrams. Kept four interview prep pages and linked canonical material, updated quick revision, tracker, navigation and roadmap. The separate Employee test-only fixture contains Java 17 source, seven test classes (27 default invocations counted from source plus one opt-in MySQL test), JPA H2, test-specific RSA keys and actual signed bearer negative cases, test transaction rollback, JaCoCo Maven report and a standalone dependency-free check. The deliberately public create/read routes isolate API behavior; only admin route is protected. Never deploy this fixture as production security or point tests at real DBs.

## Validation

- Seven framework-independent normalization/rejection cases compiled with Java 21 targeting Java 17 and executed successfully. All eleven Java files parsed with Java 17 syntax.
- Maven XML, SVG XML, strict MkDocs build and generated testing pages/assets verified.
- Maven, Spring/JUnit/Mockito dependencies and Docker unavailable; no dependency compile, JUnit suite results, actual MockMvc/HTTP/JPA/JWT/container test results, or JaCoCo coverage percentage. Manual browser rendering not checked. Optional tagged MySQL test excluded unless containers profile explicitly selected. Reports and test invocation counts are expected, not measured.
- Existing page URLs retained; heading fragments may differ. No deployment or main merge. Future extensions: test method-level security/ownership with real services, concurrency/locking on target DB, broker/Redis containers, contract tests, full multi-service integration and CI pipeline integration.

## Sources

- [Boot 4.1.0 dependency BOM](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-dependencies/4.1.0)
- [JUnit 6.0.3](https://docs.junit.org/6.0.3/)
- [Mockito 5.23 API](https://javadoc.io/doc/org.mockito/mockito-core/5.23.0/org/mockito/Mockito.html)
- [Boot 4 migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
- [Spring Boot application tests](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html)
- [Bean overrides](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-mockitobean.html)
- [Spring Security OAuth2 testing](https://docs.spring.io/spring-security/reference/7.1/servlet/test/mockmvc/oauth2.html)
- [Boot Testcontainers](https://docs.spring.io/spring-boot/4.1/reference/testing/testcontainers.html), [MySQL module](https://java.testcontainers.org/modules/databases/mysql/)
- [JaCoCo Maven](https://www.jacoco.org/jacoco/trunk/doc/maven.html), [coverage counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
