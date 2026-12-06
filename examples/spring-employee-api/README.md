# Employee REST API learning lab

Java 17, Spring Boot 4.1.0, Spring MVC and Jakarta Validation. This is a separate illustrative in-memory project; it does not modify the real Employee/Task microservices. No authentication, database, or public deployment. It binds only to loopback by default.

From this directory, with Java 17+ and Maven 3.6.3+:

    mvn spring-boot:run

See the MkDocs Employee API lab for request examples and expected outcomes. Maven dependency resolution and the live Boot application were not executed in the documentation environment.

Run framework-independent store checks with a full JDK:

    javac -d /tmp/employee-lab-check src/main/java/com/vishwambhar/microservices/employee_service/EmployeeStore.java checks/EmployeeStoreCheck.java
    java -cp /tmp/employee-lab-check com.vishwambhar.microservices.employee_service.EmployeeStoreCheck

The synchronized store protects uniqueness within one process only. It is deliberately not a production persistence layer.
