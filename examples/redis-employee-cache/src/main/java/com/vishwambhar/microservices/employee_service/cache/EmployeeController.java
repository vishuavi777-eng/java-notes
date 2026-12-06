package com.vishwambhar.microservices.employee_service.cache;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class EmployeeController {
    private final EmployeeDepartments departments;
    private final CacheMetrics metrics;

    EmployeeController(EmployeeDepartments departments, CacheMetrics metrics) {
        this.departments = departments;
        this.metrics = metrics;
    }

    record DepartmentView(long id, String department) {}
    record DepartmentUpdate(@NotBlank @Size(max = 100) String department) {}

    @GetMapping("/employees/{id}/department")
    DepartmentView get(@PathVariable("id") long id) {
        return new DepartmentView(id, departments.read(id));
    }

    @PutMapping("/employees/{id}/department")
    DepartmentView put(@PathVariable("id") long id, @Valid @RequestBody DepartmentUpdate request,
                       @RequestParam(name = "simulateRollback", defaultValue = "false") boolean rollback) {
        return new DepartmentView(id, departments.update(id, request.department(), rollback));
    }

    @GetMapping("/lab/stats")
    Map<String, Long> stats() { return metrics.snapshot(); }

    @ExceptionHandler({RedisConnectionFailureException.class, QueryTimeoutException.class})
    ResponseEntity<Map<String, String>> unavailable(RuntimeException ex) {
        // A 503 after a PUT does NOT promise that source transaction rolled back.
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of("error", "Store or cache temporarily unavailable; write outcome may require reconciliation"));
    }
}
