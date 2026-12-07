# SOLID in a Spring Boot Task Service

Java 17 + Spring Boot 4.1.0 (same baseline as the Employee API lab). This is a small HTTP application with process-local in-memory state. It is not a production service: no authentication, durable database, remote Employee Service, completion/release workflow or message delivery.

## Run

Use a JDK 17 or later and Maven 3.6.3 or later, with access to Maven dependencies.

~~~bash
cd examples/spring-task-solid
mvn test
mvn spring-boot:run
~~~

With a fresh server:

~~~bash
curl -i http://localhost:8080/tasks/101
curl -i -X POST http://localhost:8080/tasks/101/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"least-loaded"}'
curl -i -X POST http://localhost:8080/tasks/102/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
curl -i -X POST http://localhost:8080/tasks/103/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
curl -i -X POST http://localhost:8080/tasks/104/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
~~~

Expected: GET returns OPEN; first three assignments return 200 and employee IDs 1, 2, 2; fourth returns 409 because available capacity is exhausted. Reassigning task 101 returns 409. Restart to reset demo data. GET /tasks/999 returns 404; an unknown or missing policy returns 400.

## Java-only checks (no Maven/Spring required)

From the lab directory, with JDK 17 on PATH:

~~~bash
mkdir -p target/plain-checks
javac --release 17 -d target/plain-checks \
  $(find src/main/java -path '*/application/*.java' -o -path '*/adapter/*.java') \
  checks/SolidChecks.java
java -cp target/plain-checks SolidChecks
~~~

Expected: SOLID checks passed: 27. There is also a JUnit HTTP integration test (run with mvn test) that starts the real embedded server on a random port.

## Read the lesson

[Part 1.7 — SOLID in a Real Spring Boot Application](https://github.com/vishuavi777-eng/java-notes/blob/docs/deep-refactoring/docs/solid-principles/07-solid-in-spring-boot.md).
