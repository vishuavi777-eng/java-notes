package com.vishwambhar.microservices.task_service.messaging;

import java.time.Instant;
import java.util.UUID;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@Service
class TaskStore {
    private final JdbcTemplate jdbc;
    private final JsonMapper json;
    TaskStore(JdbcTemplate jdbc, JsonMapper json) { this.jdbc = jdbc; this.json = json; }

    @Transactional
    public TaskEvent create(String title, boolean rollback) {
        var event = new TaskEvent(UUID.randomUUID().toString(), UUID.randomUUID().toString(),
            title, "TaskAssigned", 1, Instant.now().toString());
        jdbc.update("INSERT INTO tasks(task_id,title) VALUES (?,?)", event.taskId(), title);
        jdbc.update("INSERT INTO task_outbox(event_id,task_id,payload) VALUES (?,?,?)",
            event.eventId(), event.taskId(), json.writeValueAsString(event));
        if (rollback) throw new ResponseStatusException(HttpStatus.CONFLICT, "Simulated rollback");
        return event;
    }

    record Pending(String eventId, String taskId, String payload) {}

    List<Pending> pending() {
        return jdbc.query("SELECT event_id,task_id,payload FROM task_outbox WHERE published=false ORDER BY created_at,event_id LIMIT 10",
            (rs,n) -> new Pending(rs.getString(1), rs.getString(2),rs.getString(3)));
    }

    void markPublished(String eventId) {
        jdbc.update("UPDATE task_outbox SET published=true WHERE event_id=?", eventId);
    }

    // Lab-only: force a fresh publish attempt with same business eventId.
    boolean replay(String eventId) {
        return jdbc.update("UPDATE task_outbox SET published=false WHERE event_id=?",eventId)==1;
    }
}
