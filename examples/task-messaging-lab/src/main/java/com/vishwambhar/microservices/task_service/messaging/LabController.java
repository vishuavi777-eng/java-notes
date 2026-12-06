package com.vishwambhar.microservices.task_service.messaging;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
class LabController {
    private final TaskStore tasks;
    private final JdbcTemplate jdbc;
    private final NotificationProcessor processor;
    private final OutboxRelay relay;
    LabController(TaskStore tasks,JdbcTemplate jdbc,NotificationProcessor processor,OutboxRelay relay) {
        this.tasks=tasks;
        this.jdbc=jdbc;
        this.processor=processor;
        this.relay=relay;
    }

    record CreateTask(@NotBlank @Size(max=200) String title) {}

    @PostMapping("/tasks")
    ResponseEntity<TaskEvent> create(@Valid @RequestBody CreateTask request,
                @RequestParam(name="simulateRollback",defaultValue="false") boolean rollback) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tasks.create(request.title(),rollback));
    }

    @PostMapping("/lab/replay/{eventId}")
    ResponseEntity<Void> replay(@PathVariable("eventId") String eventId) {
        if (!tasks.replay(eventId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/lab/stats")
    Map<String,Long> stats() {
        return Map.of("tasks",count("SELECT COUNT(*) FROM tasks"),
            "pending",count("SELECT COUNT(*) FROM task_outbox WHERE published=false"),
            "published",count("SELECT COUNT(*) FROM task_outbox WHERE published=true"),
            "effects",count("SELECT COUNT(*) FROM notification_effects"),
            "attempts",processor.attempts.get(),"duplicates",processor.duplicates.get(),
            "publishFailures",relay.publicationFailures.get());
    }
    private long count(String sql) { return jdbc.queryForObject(sql,Long.class); }
}
