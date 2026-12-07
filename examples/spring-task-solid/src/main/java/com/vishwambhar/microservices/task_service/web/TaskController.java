package com.vishwambhar.microservices.task_service.web;

import org.springframework.web.bind.annotation.*;
import com.vishwambhar.microservices.task_service.application.*;
import com.vishwambhar.microservices.task_service.application.Models.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskReader reader;
    private final AssignmentService assignments;

    public TaskController(TaskReader reader, AssignmentService assignments) {
        this.reader = reader;
        this.assignments = assignments;
    }

    @GetMapping("/{id}")
    public Task find(@PathVariable("id") long id) {
        if (id <= 0) throw new IllegalArgumentException("Positive task ID required");
        return reader.find(id).orElseThrow(() -> new NotFound("Task not found"));
    }

    public record AssignmentRequest(String policy) {}

    @PostMapping("/{id}/assignment")
    public Task assign(@PathVariable("id") long id, @RequestBody AssignmentRequest request) {
        return assignments.assign(id, request == null ? null : request.policy());
    }
}
