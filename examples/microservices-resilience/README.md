# Employee/Task Microservices and Resilience4j Lab

Java 17, Spring Boot 4.1.0, Spring Cloud 2025.1.2, Resilience4j 2.3.0 core APIs.

Read [the complete lab guide](../../docs/microservices/employee-task-lab.md) for startup, routes, failure experiments and limitations. Run from this directory:

```bash
mvn clean package
python3 checks/reference_checks.py
python3 checks/spring_http_smoke.py
```

The last command starts and stops the four-module lab's two direct-mode service jars (ports 8081 and 8082 must be free), simulates failure and recovery, and checks real HTTP results. The dependency-free reference checks run against a Python test HTTP server and a small policy model; they do not verify Spring or the Resilience4j implementation.

Never expose this unauthenticated in-memory lab publicly. The local state resets on restart. No external services or database are required for the direct mode. For optional Eureka/Gateway startup, see the lab guide. The full Maven build and actual Spring HTTP smoke test are not yet verified in the editing environment.
