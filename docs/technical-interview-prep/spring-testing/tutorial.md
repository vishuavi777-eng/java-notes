# JUnit, Mockito, and Spring Testing — Hands-on Tutorial

This is the earlier, smaller manual lab. The checked-in project adds real JWT tests, rollback, JaCoCo and optional MySQL. All test counts below are expected, not observed.

[Canonical testing roadmap](../../spring/testing/index.md) · [Checked-in Employee testing lab](../../spring/testing/employee-testing-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Test scope diagram](diagrams.md)

This lab tests a small Employee API in four ways. You will check service behavior with Mockito, test the HTTP rules with MockMvc, run a real repository query in H2, and call the full app over HTTP. The same code runs under each test so you can see what each extra layer adds.

## 1. Set up the project

Use Java 17 or newer. Place the application in `src/main/java/com/vishwambhar/microservices/employee_service/EmployeeTestingApplication.java`. Place the four test classes under `src/test/java/com/vishwambhar/microservices/employee_service/`. This `pom.xml` uses Spring Boot 4.1.0 and its managed versions of JUnit Jupiter and Mockito.

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
    </parent>
    <groupId>com.vishwambhar.microservices</groupId>
    <artifactId>employee-testing-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
    </properties>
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
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
~~~

The lab starts the server from the integration test. H2 is on the test classpath and needs no separate database setup. [Spring Boot test slices and full application tests](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)

## 2. Add the Employee API

~~~java
package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.Optional;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class EmployeeTestingApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeTestingApplication.class, args);
    }
}

@Entity
@Table(name = "employees")
class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected Employee() {}

    Employee(String name) {
        this.name = name;
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }
}

interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findFirstByNameIgnoreCaseOrderByIdAsc(String name);
}

record CreateEmployeeRequest(@NotBlank String name) {}
record EmployeeView(Long id, String name) {}

@ResponseStatus(HttpStatus.NOT_FOUND)
class EmployeeNotFound extends RuntimeException {}

@Service
class EmployeeService {
    private final EmployeeRepository repository;

    EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    EmployeeView create(String name) {
        Employee employee = repository.save(new Employee(name.strip()));
        return new EmployeeView(employee.getId(), employee.getName());
    }

    EmployeeView find(long id) {
        Employee employee = repository.findById(id).orElseThrow(EmployeeNotFound::new);
        return new EmployeeView(employee.getId(), employee.getName());
    }
}

@RestController
@RequestMapping("/employees")
class EmployeeController {
    private final EmployeeService service;

    EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<EmployeeView> create(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeView employee = service.create(request.name());
        return ResponseEntity.created(URI.create("/employees/" + employee.id())).body(employee);
    }

    @GetMapping("/{id}")
    EmployeeView find(@PathVariable("id") long id) {
        return service.find(id);
    }
}
~~~

## 3. Test the service with JUnit and Mockito

Save as `EmployeeServiceTest.java`. JUnit runs the test methods. Mockito creates the repository mock. The service is a normal Java object.

~~~java
package com.vishwambhar.microservices.employee_service;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Asha", "  Asha  "})
    void savesCleanName(String input) {
        when(repository.save(any(Employee.class))).thenAnswer(call -> call.getArgument(0));

        EmployeeView result = service.create(input);

        assertEquals("Asha", result.name());
        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(saved.capture());
        assertEquals("Asha", saved.getValue().getName());
    }

    @Test
    void reportsMissingEmployee() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFound.class, () -> service.find(99L));
    }
}
~~~

Read `savesCleanName` as arrange, act, and assert. The stub returns the object that was passed to the repository, so the unit test can focus on the name. It does not ask a database to generate an ID. `verify` and the captor check the actual object sent to `save`. The parameterized test runs once for each input. [JUnit User Guide](https://docs.junit.org/current/user-guide/) · [Mockito API documentation](https://github.com/mockito/mockito/blob/main/mockito-core/src/main/java/org/mockito/Mockito.java)

## 4. Test the MVC layer with MockMvc

Save as `EmployeeControllerTest.java`. `@WebMvcTest` loads the MVC setup and the chosen controller. `@MockitoBean` provides the service bean that the controller needs. MockMvc sends requests through Spring MVC without opening a network port.

~~~java
package com.vishwambhar.microservices.employee_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EmployeeService service;

    @Test
    void returnsEmployeeJson() throws Exception {
        when(service.find(7L)).thenReturn(new EmployeeView(7L, "Asha"));

        mvc.perform(get("/employees/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Asha"));
    }

    @Test
    void mapsMissingEmployeeTo404() throws Exception {
        when(service.find(99L)).thenThrow(new EmployeeNotFound());

        mvc.perform(get("/employees/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankNameBeforeCallingService() throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
~~~

The blank-name test sends JSON through the real request validation. The service mock also tells you whether the request reached the business layer. [MockMvc](https://docs.spring.io/spring-framework/reference/testing/mockmvc.html) · [Spring bean overrides with @MockitoBean](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-mockitobean.html)

## 5. Test the real repository query

Save as `EmployeeRepositoryTest.java`. This test writes a row to H2 and checks that the derived query finds it when the input uses different letter case.

~~~java
package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class EmployeeRepositoryTest {
    @Autowired
    private EmployeeRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void findsEmployeeIgnoringCase() {
        Long id = repository.saveAndFlush(new Employee("Asha")).getId();
        entityManager.clear();

        Employee result = repository.findFirstByNameIgnoreCaseOrderByIdAsc("aSHA").orElseThrow();

        assertEquals(id, result.getId());
        assertEquals("Asha", result.getName());
    }
}
~~~

`saveAndFlush()` sends SQL in the test transaction. `clear()` removes the managed instance before the read. The repository query has to find the stored row. `@DataJpaTest` rolls the test transaction back by default. If the behavior you care about depends on your production database's SQL or locking, run that test against the same database engine. [Spring Boot JPA tests](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html) · [Testcontainers](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html)

## 6. Test the whole API on a real port

Save as `EmployeeApiIntegrationTest.java`. This test makes a real POST and a separate GET. The service and repository run normally. The test starts a server on a free port and uses a dedicated in-memory test database.

~~~java
package com.vishwambhar.microservices.employee_service;

import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "spring.datasource.generate-unique-name=true"
})
class EmployeeApiIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private EmployeeRepository repository;

    @AfterEach
    void cleanLabDatabase() {
        repository.deleteAllInBatch();
    }

    @Test
    void createsEmployeeAndReadsItInAnotherRequest() throws Exception {
        URI base = URI.create("http://127.0.0.1:" + port);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest create = HttpRequest.newBuilder(base.resolve("/employees"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"  Asha Rao  \"}"))
                .build();
        HttpResponse<String> created = client.send(create, HttpResponse.BodyHandlers.ofString());

        assertEquals(201, created.statusCode());
        URI employee = base.resolve(created.headers().firstValue("Location").orElseThrow());

        HttpRequest read = HttpRequest.newBuilder(employee)
                .timeout(Duration.ofSeconds(10))
                .GET().build();
        HttpResponse<String> found = client.send(read, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, found.statusCode());
        String name = JsonPath.read(found.body(), "$.name");
        assertEquals("Asha Rao", name);
    }
}
~~~

The create request saves a row. The separate GET checks that the row can be read across requests. With `RANDOM_PORT`, the server handles requests on different threads from the test, so a transaction on the test method cannot roll back those server writes. This lab clears its own test table after the test. [Spring Boot real-port tests and transactions](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)

## 7. Run the tests in order

~~~bash
mvn -Dtest=EmployeeServiceTest test
mvn -Dtest=EmployeeControllerTest test
mvn -Dtest=EmployeeRepositoryTest test
mvn -Dtest=EmployeeApiIntegrationTest test
mvn test
~~~

Use `./mvnw` in place of `mvn` when the project has a Maven wrapper. The full run should pass eight tests, including both inputs of the parameterized test.

## 8. See what the tests catch

1. Remove `.strip()` in the service. Run the suite. The service test for the padded name and the full API test should fail. The MVC slice still uses its service mock, and the repository test writes its own sample directly.
2. Restore `.strip()`, then remove `@Valid` from the POST method parameter. The MVC test for a blank name should fail. The example shows why directly calling a controller method does not test request validation.
3. Restore `@Valid`, then remove `IgnoreCase` from the repository method name and its call in the repository test. The repository test should fail because its input uses a different case from the stored row.

Restore the changed code after each exercise.
