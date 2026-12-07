package com.vishwambhar.microservices.task_service;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskHttpTest {
    @LocalServerPort
    int port;
    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).build();

    @Test
    void assignmentFlow() throws Exception {
        assertEquals(200, get(101).statusCode());
        assertTrue(get(101).body().contains("OPEN"));
        assertEquals(404, get(999).statusCode());
        assertEquals(400, assign(101, "unknown").statusCode());

        HttpResponse<String> first = assign(101, "least-loaded");
        assertEquals(200, first.statusCode());
        assertTrue(first.body().matches("(?s).*\"employeeId\"\\s*:\\s*1\\b.*"));
        assertTrue(get(101).body().contains("ASSIGNED"));
        assertEquals(409, assign(101, "least-loaded").statusCode());

        HttpResponse<String> second = assign(102, "highest-skill");
        assertEquals(200, second.statusCode());
        assertTrue(second.body().matches("(?s).*\"employeeId\"\\s*:\\s*2\\b.*"));
        assertEquals(200, assign(103, "highest-skill").statusCode());
        assertEquals(409, assign(104, "highest-skill").statusCode());
        assertTrue(get(104).body().contains("OPEN"));
    }

    private HttpResponse<String> get(long id) throws Exception {
        return client.send(request("/tasks/" + id).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> assign(long id, String policy) throws Exception {
        return client.send(request("/tasks/" + id + "/assignment")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("{\"policy\":\"" + policy + "\"}"))
            .build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .timeout(Duration.ofSeconds(5));
    }
}
