package com.vishwambhar.microservices.task_service.adapter;

import java.util.*;
import com.vishwambhar.microservices.task_service.application.*;
import com.vishwambhar.microservices.task_service.application.Models.*;

public final class InMemoryTaskStore implements TaskReader, AssignmentStore {
    private final Map<Long, Task> tasks = new HashMap<>();
    private final Map<Long, Employee> employees = new HashMap<>();

    public InMemoryTaskStore(List<Task> tasks, List<Employee> employees) {
        for (Task task : tasks) {
            if (task.status() != Status.OPEN || this.tasks.putIfAbsent(task.id(), task) != null) {
                throw new IllegalArgumentException("Seed only unique open tasks");
            }
        }
        for (Employee employee : employees) {
            if (this.employees.putIfAbsent(employee.id(), employee) != null) {
                throw new IllegalArgumentException("Duplicate employee");
            }
        }
    }

    @Override
    public synchronized Optional<Task> find(long taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public synchronized Task assign(long taskId, AllocationPolicy policy) {
        Task task = tasks.get(taskId);
        if (task == null) throw new NotFound("Task not found");
        if (task.status() != Status.OPEN) throw new Conflict("Task already assigned");

        List<Employee> eligible = employees.values().stream()
            .filter(Employee::eligible).toList();
        if (eligible.isEmpty()) throw new Conflict("No eligible employee");

        long chosenId = policy.choose(eligible);
        Employee chosen = eligible.stream().filter(e -> e.id() == chosenId)
            .findFirst().orElseThrow(() -> new IllegalStateException("Invalid policy result"));

        Employee reserved = chosen.reserve();
        Task assigned = task.assign(chosenId);
        // Both immutable values are prepared before either map is updated.
        employees.put(chosenId, reserved);
        tasks.put(taskId, assigned);
        return assigned;
    }
}
