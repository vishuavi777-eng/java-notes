package com.vishwambhar.microservices.task_service;

import java.util.List;
import java.util.stream.LongStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.vishwambhar.microservices.task_service.application.*;
import com.vishwambhar.microservices.task_service.application.Models.*;
import com.vishwambhar.microservices.task_service.adapter.InMemoryTaskStore;

@Configuration(proxyBeanMethods = false)
public class TaskConfiguration {
    @Bean
    InMemoryTaskStore taskStore() {
        return new InMemoryTaskStore(
            LongStream.rangeClosed(101, 104)
                .mapToObj(id -> new Task(id, "Task " + id, Status.OPEN, null)).toList(),
            List.of(new Employee(1, true, 1, 0, 4),
                    new Employee(2, true, 2, 0, 9),
                    new Employee(3, false, 5, 0, 10)));
    }

    @Bean
    AllocationPolicy leastLoaded() { return new Policies.LeastLoaded(); }

    @Bean
    AllocationPolicy highestSkill() { return new Policies.HighestSkill(); }

    @Bean
    AssignmentService assignmentService(AssignmentStore store, List<AllocationPolicy> policies) {
        return new AssignmentService(store, policies);
    }
}
