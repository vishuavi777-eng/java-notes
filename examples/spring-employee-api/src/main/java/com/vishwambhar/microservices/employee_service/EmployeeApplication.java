package com.vishwambhar.microservices.employee_service;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class EmployeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }

    @Bean
    EmployeeStore employeeStore() {
        return new EmployeeStore();
    }

    public record CreateEmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email) {}

    public record ReplaceEmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull Boolean active) {}

    public record ActiveRequest(@NotNull Boolean active) {}

    public record EmployeeResponse(long id, String name, String email, boolean active) {
        static EmployeeResponse from(EmployeeStore.Employee e) {
            return new EmployeeResponse(e.id(), e.name(), e.email(), e.active());
        }
    }

    public record Violation(String field, String message) {}
}

@Service
class EmployeeService {
    private final EmployeeStore store;

    EmployeeService(EmployeeStore store) { this.store = store; }

    List<EmployeeApplication.EmployeeResponse> all() {
        return store.findAll().stream().map(EmployeeApplication.EmployeeResponse::from).toList();
    }

    EmployeeApplication.EmployeeResponse find(long id) {
        return EmployeeApplication.EmployeeResponse.from(store.find(id));
    }

    EmployeeApplication.EmployeeResponse create(EmployeeApplication.CreateEmployeeRequest r) {
        return EmployeeApplication.EmployeeResponse.from(store.create(r.name(), r.email()));
    }

    EmployeeApplication.EmployeeResponse replace(long id, EmployeeApplication.ReplaceEmployeeRequest r) {
        return EmployeeApplication.EmployeeResponse.from(store.replace(id, r.name(), r.email(), r.active()));
    }

    EmployeeApplication.EmployeeResponse setActive(long id, boolean active) {
        return EmployeeApplication.EmployeeResponse.from(store.setActive(id, active));
    }

    void delete(long id) { store.delete(id); }
}

@RestController
@RequestMapping("/employees")
class EmployeeController {
    private final EmployeeService service;

    EmployeeController(EmployeeService service) { this.service = service; }

    @GetMapping
    List<EmployeeApplication.EmployeeResponse> all() { return service.all(); }

    @GetMapping("/{id}")
    EmployeeApplication.EmployeeResponse find(@PathVariable("id") long id) {
        return service.find(id);
    }

    @PostMapping
    ResponseEntity<EmployeeApplication.EmployeeResponse> create(
            @Valid @RequestBody EmployeeApplication.CreateEmployeeRequest request) {
        var employee = service.create(request);
        return ResponseEntity.created(URI.create("/employees/" + employee.id())).body(employee);
    }

    @PutMapping("/{id}")
    EmployeeApplication.EmployeeResponse replace(@PathVariable("id") long id,
            @Valid @RequestBody EmployeeApplication.ReplaceEmployeeRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}/active")
    EmployeeApplication.EmployeeResponse active(@PathVariable("id") long id,
            @Valid @RequestBody EmployeeApplication.ActiveRequest request) {
        return service.setActive(id, request.active());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable("id") long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

@RestControllerAdvice
@Order(-1)
class EmployeeExceptionAdvice {
    @ExceptionHandler(EmployeeStore.NotFound.class)
    ProblemDetail notFound(EmployeeStore.NotFound e) {
        return problem(HttpStatus.NOT_FOUND, "EMPLOYEE_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(EmployeeStore.DuplicateEmail.class)
    ProblemDetail duplicate(EmployeeStore.DuplicateEmail e) {
        return problem(HttpStatus.CONFLICT, "DUPLICATE_EMAIL", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        List<EmployeeApplication.Violation> violations = e.getBindingResult().getFieldErrors()
            .stream().map(f -> new EmployeeApplication.Violation(f.getField(), "Invalid value"))
            .toList();
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
            "Request validation failed");
        problem.setProperty("violations", violations);
        return problem;
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setProperty("code", code);
        return p;
    }
}
