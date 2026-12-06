# Employee testing lab

Java 17 / Boot 4.1.0, with Boot-managed JUnit Jupiter 6.0.3 and Mockito 5.23.0. Disposable test-only application with H2 and random loopback port, ephemeral RSA keys. Never reuse the intentionally public example routes or schema settings in production.

Run from this folder with JDK 17+ and Maven:

```bash
mvn test
mvn clean verify
mvn -Dtest=EmployeeSecurityTest test
# Requires Docker/image access:
mvn -Pcontainers -Dtest=EmployeeMySqlTest test
```

Coverage report after verify: target/site/jacoco/index.html. Test reports: target/surefire-reports. Container tests excluded by default. No Maven wrapper supplied. For framework-free checks:

```bash
mkdir -p target/checks
javac --release 17 -d target/checks src/main/java/com/vishwambhar/microservices/employee_service/EmployeeName.java checks/EmployeeNameCheck.java
java -cp target/checks com.vishwambhar.microservices.employee_service.EmployeeNameCheck
```

The standalone check passed in the documentation environment; no Maven/Spring/Docker runtime suite or coverage report has been executed. See [canonical lab lesson](../../docs/spring/testing/employee-testing-lab.md).
