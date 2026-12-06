# Microservices Architecture and Communication — Hands-on Tutorial

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Request flow diagram](diagrams.md)

This lab follows the extracted Employee Task project. Employee Service owns the employee status. Task Service owns the tasks and uses OpenFeign to check an assignee before creating a task. The lab uses two local processes with a configured URL and keeps the sample data in memory.

## 1. Set up the project

Use Java 17 or later and Maven. The two main classes live in separate packages so each Spring Boot process scans its own classes. This example uses Spring Boot 4.1.0 with the Spring Cloud 2025.1.2 release train. [Spring Cloud compatibility](https://spring.io/projects/spring-cloud)

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
    </parent>
    <groupId>com.example</groupId>
    <artifactId>employee-task-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2025.1.2</spring-cloud.version>
    </properties>
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-openfeign</artifactId>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
~~~

Put these settings in `src/main/resources/application.properties`.

~~~properties
server.address=127.0.0.1
spring.mvc.problemdetails.enabled=true
employee.service.url=http://127.0.0.1:8081
spring.cloud.openfeign.client.config.employee-service.connectTimeout=500
spring.cloud.openfeign.client.config.employee-service.readTimeout=1000
~~~

The timeouts apply to this named Feign client. They bound connection and read waits at the transport level. A full request budget also includes work such as connection-pool wait and Task Service's own processing. [OpenFeign client configuration](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)

## 2. Add Employee Service

Save as `src/main/java/com/example/employee/EmployeeApplication.java`. It owns the meaning of the employee ID and active flag. The endpoint returns only the fields that the caller needs.

~~~java
package com.example.employee;

import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
public class EmployeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }
}

record EmployeeStatus(long id, boolean active) {}

@RestController
class EmployeeController {
    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);
    private final Map<Long, EmployeeStatus> employees = Map.of(
            1L, new EmployeeStatus(1, true),
            2L, new EmployeeStatus(2, false));

    @GetMapping("/employees/{id}/status")
    EmployeeStatus status(@PathVariable("id") long id,
            @RequestHeader(value = "X-Correlation-Id", required = false) UUID correlationId) {
        log.info("employee_lookup correlationId={} employeeId={}", correlationId, id);
        EmployeeStatus employee = employees.get(id);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee was not found.");
        }
        return employee;
    }
}
~~~

## 3. Add Task Service and its Feign client

Save as `src/main/java/com/example/task/TaskApplication.java`. The package defines its own DTO for the Employee Service response. The services share the HTTP contract and can keep their own Java models.

~~~java
package com.example.task;

import feign.FeignException;
import feign.RetryableException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@EnableFeignClients(clients = EmployeeClient.class)
public class TaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskApplication.class, args);
    }
}

record EmployeeStatus(long id, boolean active) {}
record CreateTaskRequest(@NotBlank String title, @NotNull @Positive Long employeeId) {}
record TaskView(long id, String title, long employeeId) {}

@FeignClient(name = "employee-service", url = "${employee.service.url}")
interface EmployeeClient {
    @GetMapping("/employees/{id}/status")
    EmployeeStatus status(@PathVariable("id") long id,
            @RequestHeader("X-Correlation-Id") String correlationId);
}

@Service
class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final EmployeeClient employeeClient;
    private final AtomicLong nextId = new AtomicLong(1);
    private final ConcurrentNavigableMap<Long, TaskView> tasks = new ConcurrentSkipListMap<>();

    TaskService(EmployeeClient employeeClient) {
        this.employeeClient = employeeClient;
    }

    TaskView create(CreateTaskRequest request, String correlationId) {
        log.info("assignee_check correlationId={} employeeId={}", correlationId, request.employeeId());
        EmployeeStatus employee = lookupEmployee(request.employeeId(), correlationId);
        if (employee == null || employee.id() != request.employeeId()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Employee Service returned an unexpected result.");
        }
        if (!employee.active()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Employee is inactive.");
        }
        long id = nextId.getAndIncrement();
        TaskView task = new TaskView(id, request.title(), request.employeeId());
        tasks.put(id, task);
        return task;
    }

    private EmployeeStatus lookupEmployee(long employeeId, String correlationId) {
        try {
            return employeeClient.status(employeeId, correlationId);
        } catch (FeignException.NotFound error) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Employee does not exist.");
        } catch (RetryableException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Employee Service is unavailable.");
        } catch (FeignException error) {
            if (error.status() >= 500) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Employee Service is unavailable.");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Employee Service could not complete the lookup.");
        }
    }

    List<TaskView> list() {
        return List.copyOf(tasks.values());
    }

    TaskView get(long id) {
        TaskView task = tasks.get(id);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task was not found.");
        }
        return task;
    }
}

@RestController
@RequestMapping("/tasks")
class TaskController {
    private final TaskService service;

    TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<TaskView> create(@Valid @RequestBody CreateTaskRequest request) {
        String correlationId = UUID.randomUUID().toString();
        TaskView task = service.create(request, correlationId);
        return ResponseEntity.created(URI.create("/tasks/" + task.id()))
                .header("X-Correlation-Id", correlationId)
                .body(task);
    }

    @GetMapping
    List<TaskView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    TaskView byId(@PathVariable("id") long id) {
        return service.get(id);
    }
}
~~~

The task only reaches `tasks.put` after Employee Service confirms an active employee. The lab uses 422 to report a missing or inactive assignee and 503 when the lookup cannot be completed because the dependency is unavailable. The Feign interface turns the method call into HTTP. Spring Cloud OpenFeign disables Feign retries by default, so the lab uses one Feign attempt per lookup. [OpenFeign declarations and retry defaults](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)

## 4. Start the services and try a valid request

From the project directory, start Employee Service in one terminal.

~~~bash
mvn spring-boot:run \
  -Dspring-boot.run.main-class=com.example.employee.EmployeeApplication \
  -Dspring-boot.run.arguments="--server.port=8081 --spring.application.name=employee-service"
~~~

Start Task Service in another terminal from the same directory. Use `./mvnw` in place of `mvn` if your project has a Maven wrapper.

~~~bash
mvn spring-boot:run \
  -Dspring-boot.run.main-class=com.example.task.TaskApplication \
  -Dspring-boot.run.arguments="--server.port=8082 --spring.application.name=task-service"
~~~

In a third terminal, create a task with employee ID 1.

~~~bash
curl -i http://127.0.0.1:8082/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Prepare report","employeeId":1}'
~~~

Expect **201 Created**, a task body, and a `Location` header for the new task. Copy the `X-Correlation-Id` value from the response and find it in the logs from both services. This shows which Employee Service call came from that Task Service request. It is a log correlation ID. A distributed trace also records individual spans and their timing.

## 5. Check unavailable and invalid assignees

Repeat the POST with the employee IDs below. Use `curl -i http://127.0.0.1:8082/tasks` to check the stored tasks after each failed request.

| Input | Employee Service | Task Service |
| --- | --- | --- |
| ID 2 | Returns inactive status. | Returns 422 and saves no task. |
| ID 99 | Returns 404. | Returns 422 and saves no task. |
| No employee ID | Receives no request. | Returns 400 during input validation. |
| ID 1 after stopping Employee Service | The connection fails. | Returns 503 and saves no task. |

Use Ctrl+C in the **Employee Service terminal** for the last check. Keep Task Service running. Its GET `/tasks` should still return the existing successful task. Restart Employee Service and repeat the valid POST to see Task Service resume creation.

## 6. Connect the lab to the full project

In the Microservices Masterclass implementation, Task Service calls a service name and Spring Cloud LoadBalancer can select a registered Employee Service instance from Eureka. The project also adds a Gateway for client traffic, Config Server for shared settings, and observability for finding problems across services. A fixed URL in this lab keeps the two-process flow easy to trace. [Deep notes on discovery and gateway](deep.md#5-discovery-load-balancing-and-the-api-gateway)

**Interview exercise.** Explain what should happen if Employee Service confirms an active assignee but Task Service fails before saving the task. Then explain how the answer changes if Task Service saved the task and only the HTTP response was lost. Use the [deep notes on contracts and failure](deep.md#4-contracts-timeouts-and-failure) to check your answer.
