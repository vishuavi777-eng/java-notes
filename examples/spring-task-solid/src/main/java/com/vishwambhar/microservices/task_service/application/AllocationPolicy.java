package com.vishwambhar.microservices.task_service.application;

import java.util.List;
import com.vishwambhar.microservices.task_service.application.Models.Employee;

public interface AllocationPolicy {
    String id();

    // Input: non-empty, immutable list of eligible employees.
    // Output: the ID of a member of that list. No mutation, I/O or side effects.
    long choose(List<Employee> eligible);
}
