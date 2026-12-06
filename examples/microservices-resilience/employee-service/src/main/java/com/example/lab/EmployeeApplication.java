package com.example.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@SpringBootApplication
@RestController
public class EmployeeApplication {
    @Value("${lab.mode:OK}") private String mode;

    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }

    public record Eligibility(long employeeId, boolean active) {}

    @GetMapping("/employees/{id}/eligibility")
    public Eligibility eligibility(@PathVariable("id") long id) throws InterruptedException {
        if ("FAIL".equals(mode))
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated outage");
        if ("SLOW".equals(mode)) Thread.sleep(1000);
        if (id != 1 && id != 2)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        return new Eligibility(id, id == 1);
    }
}
