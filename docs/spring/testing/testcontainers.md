# Testcontainers and External Integration Boundaries

Testcontainers manages temporary real infrastructure with containers for integration tests. Use a database matching production when SQL, transaction behavior, collation or locks matter. It is slower than pure tests, needs a Docker-compatible runtime/image access, and should use private disposable data.

## Boot 4.1 / Testcontainers 2.x

Boot 4.1.0 manages Testcontainers 2.0.5. Use test scope dependencies org.springframework.boot:spring-boot-testcontainers, org.testcontainers:testcontainers-junit-jupiter and org.testcontainers:testcontainers-mysql, plus the MySQL JDBC driver for a MySQL app. Testcontainers 1.x used different module/package names; check BOM and module docs. Example for a dedicated test:

```java
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

@Testcontainers
@SpringBootTest
class EmployeeMySqlTest {
    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");
    // Apply the real schema migration, seed records, verify native queries.
}
```

Use the appropriate DB patch/image digest in CI; the shown tag illustrates a major/minor series. ServiceConnection gives Boot connection details, so random mapped ports don't need hardcoded JDBC URL. Alternative @DynamicPropertySource registers container JDBC URL/username/password dynamically. For JPA slice configure test database replacement to retain container when needed.

Static containers normally run for test class lifetime, instance containers per test; context caching may outlive a stopped container. Boot-managed container bean lifetime can align with application context. Avoid reuse of stale state. Use unique data, migrations and cleanup. Fail meaningfully if mandatory CI infrastructure unavailable; don't silently treat skipped tests as passed.

## External HTTP and messaging

Mock external clients in unit tests. For integration with HTTP boundaries use local stub server (e.g. WireMock) to simulate actual request/response status, timeouts, invalid JSON and retries. Contract tests verify assumptions providers/consumers make. For Kafka/Redis use disposable matching containers to check actual serialization, TTL, broker behavior and failure handling; do not call production services.

## Interview Answer

I use Testcontainers where real DB/broker behavior matters. It starts disposable infrastructure, Boot supplies connection details, and tests verify actual integration. H2 is fast but not a substitute for engine-specific behavior.

[Boot Testcontainers](https://docs.spring.io/spring-boot/4.1/reference/testing/testcontainers.html) · [Testcontainers MySQL module](https://java.testcontainers.org/modules/databases/mysql/)
