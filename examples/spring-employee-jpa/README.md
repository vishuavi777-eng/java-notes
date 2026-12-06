# Employee JPA lab

Java 17 / Spring Boot 4.1.0, H2 in-memory database. Standalone CLI application, not your production Employee service and not a replacement for the previous REST example.

Run from this directory with JDK 17+ and Maven:

```bash
mvn spring-boot:run
```

The runner asserts identity map reuse, dirty checking without save, rollback after flush, equal DTOs and three versus one prepared statements, and rejection of a stale detached edit. It uses two distinct departments and fresh service transactions with caching/batch fetch disabled. The exact SQL is Hibernate/H2-specific. The command should end with "All JPA lab assertions passed"; assertion or application failure indicates a failed exercise. This project has not been dependency-compiled or executed in the documentation environment.

H2 and create-drop are strictly local disposable settings. Do not point this at an existing DB. See the canonical [lab lesson](../../docs/spring/data-jpa/employee-jpa-lab.md).
