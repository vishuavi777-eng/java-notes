package com.example.lab;

import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.bulkhead.*;
import io.github.resilience4j.circuitbreaker.*;
import io.github.resilience4j.ratelimiter.*;
import io.github.resilience4j.retry.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@EnableFeignClients(clients = EmployeeClient.class)
@RestController
public class TaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskApplication.class, args);
    }
    public record Eligibility(long employeeId, boolean active) {}
    public record CreateTask(long employeeId, String title) {}
    public record Task(long id, long employeeId, String title) {}
    private record Entry(CreateTask request, Task task) {}

    static class BusinessRejected extends RuntimeException {}
    static class TemporaryDependencyException extends RuntimeException {
        TemporaryDependencyException(Throwable cause) { super(cause); }
    }
    static class DependencyContractException extends RuntimeException {
        DependencyContractException(Throwable cause) { super(cause); }
    }

    private final EmployeeClient employee;
    private final AtomicInteger attempts = new AtomicInteger();
    private final Map<String, Entry> tasks = new LinkedHashMap<>();
    private long nextId = 1;
    private final Retry retry = Retry.of("employee-eligibility", RetryConfig.custom()
        .maxAttempts(2).waitDuration(Duration.ofMillis(50))
        .retryOnException(e -> e instanceof TemporaryDependencyException).build());
    private final CircuitBreaker breaker = CircuitBreaker.of("employee-eligibility",
        CircuitBreakerConfig.custom()
            .slidingWindowSize(4).minimumNumberOfCalls(4)
            .failureRateThreshold(50).slowCallRateThreshold(75)
            .slowCallDurationThreshold(Duration.ofMillis(300))
            .waitDurationInOpenState(Duration.ofSeconds(5))
            .permittedNumberOfCallsInHalfOpenState(2)
            .ignoreExceptions(BusinessRejected.class).build());
    private final Bulkhead bulkhead = Bulkhead.of("employee-eligibility", BulkheadConfig.custom()
        .maxConcurrentCalls(4).maxWaitDuration(Duration.ZERO).build());
    private final RateLimiter rate = RateLimiter.of("employee-eligibility", RateLimiterConfig.custom()
        .limitForPeriod(20).limitRefreshPeriod(Duration.ofSeconds(1))
        .timeoutDuration(Duration.ZERO).build());

    TaskApplication(EmployeeClient employee) { this.employee = employee; }

    private Eligibility remote(long id) {
        attempts.incrementAndGet();
        try {
            Eligibility e = employee.eligibility(id);
            if (e == null || e.employeeId() != id) throw new DependencyContractException(null);
            if (!e.active()) throw new BusinessRejected();
            return e;
        } catch (FeignException ex) {
            if (ex.status() == 404) throw new BusinessRejected();
            if ((ex instanceof RetryableException && ex.status() == -1) || Set.of(502, 503, 504).contains(ex.status()))
                throw new TemporaryDependencyException(ex);
            throw new DependencyContractException(ex);
        }
    }

    private void checkEligibility(long id) {
        Supplier<Eligibility> call = () -> remote(id);
        call = Retry.decorateSupplier(retry, call);
        call = CircuitBreaker.decorateSupplier(breaker, call);
        call = Bulkhead.decorateSupplier(bulkhead, call);
        call = RateLimiter.decorateSupplier(rate, call);
        try {
            call.get();
        } catch (BusinessRejected ex) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Employee not eligible");
        } catch (TemporaryDependencyException | CallNotPermittedException |
                 BulkheadFullException | RequestNotPermitted ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Eligibility temporarily unavailable");
        } catch (DependencyContractException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dependency contract failure");
        }
    }

    // Single-user, in-memory demonstration only. In production, scope a unique
    // idempotency key by authenticated caller and commit result and task atomically.
    @PostMapping("/tasks")
    public ResponseEntity<Task> create(@RequestHeader("Idempotency-Key") String key,
                                      @RequestBody CreateTask request) {
        if (key.isBlank() || key.length() > 128 || request.employeeId() <= 0 ||
            request.title() == null || request.title().isBlank() || request.title().length() > 200)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid input");
        synchronized (tasks) {
            Entry old = tasks.get(key);
            if (old != null) return replay(old, request);
        }
        checkEligibility(request.employeeId()); // never hold local lock across HTTP
        synchronized (tasks) {
            Entry old = tasks.get(key);
            if (old != null) return replay(old, request);
            Task task = new Task(nextId++, request.employeeId(), request.title());
            tasks.put(key, new Entry(request, task));
            return ResponseEntity.status(HttpStatus.CREATED).body(task);
        }
    }

    private ResponseEntity<Task> replay(Entry old, CreateTask request) {
        if (!old.request().equals(request))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency key reused");
        return ResponseEntity.status(HttpStatus.CREATED).body(old.task());
    }

    @GetMapping("/tasks")
    public List<Task> list() {
        synchronized (tasks) {
            return tasks.values().stream().map(Entry::task).toList();
        }
    }

    @GetMapping("/lab/policy")
    public Map<String, Object> policy() {
        return Map.of("physicalAttempts", attempts.get(), "state", breaker.getState().name(),
            "bufferedCalls", breaker.getMetrics().getNumberOfBufferedCalls(),
            "failedCalls", breaker.getMetrics().getNumberOfFailedCalls());
    }
}
