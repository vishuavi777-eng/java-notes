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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "spring.datasource.url=jdbc:h2:mem:employee-api-integration",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EmployeeApiIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private EmployeeService service;

    @Test
    void rollsBackFlushedWrite() {
        long before = repository.count();
        assertThrows(IllegalStateException.class, () -> service.createThenFail("Rollback example"));
        assertEquals(before, repository.count());
    }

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
