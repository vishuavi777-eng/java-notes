# Employee Security lab (Java 17 / Spring Boot 4.1.0)

Disposable localhost exercise only. Set two temporary distinct passwords privately in LAB_USER_PASSWORD and LAB_ADMIN_PASSWORD. Run JDK 17+ and Maven from this folder with `mvn spring-boot:run`. In another terminal with the same environment run `python3 checks/http_check.py`. Never use shared or real credentials; no tokens are printed.

The local API uses the built-in resource server and in-memory refresh families. An already-issued access token remains usable until expiry after refresh logout; Redis denylisting is a documented design, not part of this example. No real authorization server, persistence, rate limiting, multi-instance or production guarantees.

The framework-independent store checks passed locally. To run with a JDK:

```bash
mkdir -p target/checks
javac --release 17 -d target/checks src/main/java/com/vishwambhar/microservices/employee_service/RefreshStore.java checks/RefreshStoreCheck.java
java -cp target/checks com.vishwambhar.microservices.employee_service.RefreshStoreCheck
```

The Maven application and HTTP exercises have not been dependency-compiled or run in the documentation environment. [Canonical lab lesson](../../docs/spring/security/employee-security-lab.md).
