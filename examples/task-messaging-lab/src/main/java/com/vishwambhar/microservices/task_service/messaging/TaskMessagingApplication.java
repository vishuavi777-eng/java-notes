package com.vishwambhar.microservices.task_service.messaging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TaskMessagingApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskMessagingApplication.class, args);
    }
}
