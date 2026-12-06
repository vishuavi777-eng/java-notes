package com.vishwambhar.microservices.task_service.messaging;

public record TaskEvent(String eventId, String taskId, String title,
                        String eventType, int schemaVersion, String occurredAt) {}
