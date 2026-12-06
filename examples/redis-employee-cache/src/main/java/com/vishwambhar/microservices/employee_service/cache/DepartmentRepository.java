package com.vishwambhar.microservices.employee_service.cache;

import java.util.concurrent.Semaphore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Repository
class DepartmentRepository {
    private final JdbcTemplate jdbc;
    private final CacheMetrics metrics;
    private final Semaphore permits;

    DepartmentRepository(JdbcTemplate jdbc, CacheMetrics metrics,
                         @Value("${lab.source.max-concurrent}") int maxConcurrent) {
        if (maxConcurrent <= 0) throw new IllegalArgumentException("Source permits must be positive");
        this.jdbc = jdbc;
        this.metrics = metrics;
        this.permits = new Semaphore(maxConcurrent);
    }

    String read(long id) {
        if (!permits.tryAcquire()) {
            metrics.sourceRejections.incrementAndGet();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Source busy");
        }
        try {
            metrics.sourceReads.incrementAndGet();
            var rows = jdbc.query("SELECT department FROM employees WHERE id = ?",
                (rs, row) -> rs.getString(1), id);
            if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
            return rows.get(0);
        } finally {
            permits.release();
        }
    }

    @Transactional
    public String update(long id, String department, boolean simulateRollback) {
        if (jdbc.update("UPDATE employees SET department = ? WHERE id = ?", department, id) != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        // Lab-only experiment: a runtime exception after SQL must roll back.
        if (simulateRollback)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Simulated transaction rollback");
        return department;
    }
}
