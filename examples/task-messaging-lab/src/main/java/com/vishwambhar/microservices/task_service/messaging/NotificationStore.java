package com.vishwambhar.microservices.task_service.messaging;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class NotificationStore {
    private final JdbcTemplate jdbc;
    NotificationStore(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    @Transactional
    public boolean record(TaskEvent event) {
        try {
            jdbc.update("INSERT INTO processed_events(event_id) VALUES (?)",event.eventId());
        } catch (DuplicateKeyException duplicate) {
            // H2 demo: duplicate statement fails without aborting whole transaction.
            // Adapt to native atomic insert-if-absent semantics on production DB.
            return false;
        }
        jdbc.update("INSERT INTO notification_effects(event_id,task_id,title) VALUES (?,?,?)",
            event.eventId(),event.taskId(),event.title());
        return true; // simulated DB notification, not real email
    }
}
