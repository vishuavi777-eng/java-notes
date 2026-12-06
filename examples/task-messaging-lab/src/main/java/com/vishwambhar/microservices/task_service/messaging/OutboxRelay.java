package com.vishwambhar.microservices.task_service.messaging;

import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class OutboxRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final TaskStore store;
    private final BrokerPublisher broker;
    final AtomicLong publicationFailures = new AtomicLong();
    OutboxRelay(TaskStore store, BrokerPublisher broker) { this.store=store; this.broker=broker; }

    // One relay in this lab. Multi-replica workers need durable atomic claim/lease.
    @Scheduled(fixedDelay=1000)
    public void publishPending() {
        for (var event : store.pending()) {
            try {
                broker.publish(event); // wait outside any relational transaction
                store.markPublished(event.eventId());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception failure) {
                publicationFailures.incrementAndGet();
                log.warn("publish_failed eventId={} type={}",event.eventId(),failure.getClass().getSimpleName());
                // Leave durable row pending. Next scheduled pass retries; duplicates possible.
            }
        }
    }
}
