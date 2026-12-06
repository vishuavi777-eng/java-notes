package com.vishwambhar.microservices.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class EmployeeDeliveryApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeDeliveryApplication.class, args);
    }
}

@RestController
class EmployeeViewsController {
    private final StringRedisTemplate redis;

    EmployeeViewsController(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @PostMapping("/employees/{id}/views")
    ViewCount addView(@PathVariable("id") long id) {
        long views = redis.opsForValue().increment("employee-delivery-lab:views:" + id);
        return new ViewCount(id, views);
    }

    record ViewCount(long employeeId, long views) {}
}
