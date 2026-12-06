package com.vishwambhar.microservices.employee_service.cache;

import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;

@Component
class CacheMetrics {
    final AtomicLong sourceReads = new AtomicLong();
    final AtomicLong sourceRejections = new AtomicLong();
    final AtomicLong getErrors = new AtomicLong();
    final AtomicLong putErrors = new AtomicLong();
    final AtomicLong evictionErrors = new AtomicLong();

    Map<String, Long> snapshot() {
        return Map.of("sourceReads", sourceReads.get(),
            "sourceRejections", sourceRejections.get(),
            "getErrors", getErrors.get(), "putErrors", putErrors.get(),
            "evictionErrors", evictionErrors.get());
    }
}
