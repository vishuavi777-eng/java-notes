package com.vishwambhar.microservices.task_service.messaging;

import java.util.UUID;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class NotificationProcessor {
    static class InvalidEvent extends RuntimeException {}
    static class TemporaryFailure extends RuntimeException {}
    private final JsonMapper json;
    private final NotificationStore store;
    final AtomicLong attempts=new AtomicLong();
    final AtomicLong duplicates=new AtomicLong();
    NotificationProcessor(JsonMapper json, NotificationStore store) { this.json=json; this.store=store; }

    void process(String payload) {
        attempts.incrementAndGet();
        TaskEvent event;
        try {
            event=json.readValue(payload,TaskEvent.class);
            if (event==null || event.schemaVersion()!=1 || !"TaskAssigned".equals(event.eventType())
                || event.title()==null || event.title().isBlank() || event.title().length()>200)
                throw new InvalidEvent();
            UUID.fromString(event.eventId());
            UUID.fromString(event.taskId());
            Instant.parse(event.occurredAt());
        } catch (RuntimeException invalid) {
            throw new InvalidEvent();
        }
        // Deterministic failure for retry/DLQ or DLT exercise; no real external provider.
        if ("FAIL".equals(event.title())) throw new TemporaryFailure();
        if (!store.record(event)) duplicates.incrementAndGet();
    }
}
