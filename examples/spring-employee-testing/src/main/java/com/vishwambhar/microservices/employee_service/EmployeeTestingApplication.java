package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.Optional;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class EmployeeTestingApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeTestingApplication.class, args);
    }
}

@Entity
@Table(name = "employees")
class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected Employee() {}

    Employee(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findFirstByNameIgnoreCaseOrderByIdAsc(String name);
}

record CreateEmployeeRequest(@NotBlank String name) {}
record EmployeeView(Long id, String name) {}

@ResponseStatus(HttpStatus.NOT_FOUND)
class EmployeeNotFound extends RuntimeException {}

@Service
class EmployeeService {
    private final EmployeeRepository repository;

    EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    EmployeeView create(String name) {
        Employee employee = repository.save(new Employee(EmployeeName.normalize(name)));
        return new EmployeeView(employee.getId(), employee.getName());
    }

    @Transactional
    public void createThenFail(String name) {
        repository.saveAndFlush(new Employee(EmployeeName.normalize(name)));
        throw new IllegalStateException("Simulated failure after flush");
    }

    EmployeeView find(long id) {
        Employee employee = repository.findById(id).orElseThrow(EmployeeNotFound::new);
        return new EmployeeView(employee.getId(), employee.getName());
    }
}

@RestController
@RequestMapping("/employees")
class EmployeeController {
    private final EmployeeService service;

    EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<EmployeeView> create(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeView employee = service.create(request.name());
        return ResponseEntity.created(URI.create("/employees/" + employee.id())).body(employee);
    }

    @GetMapping("/admin")
    java.util.Map<String, String> admin() { return java.util.Map.of("status", "ok"); }

    @GetMapping("/{id}")
    EmployeeView find(@PathVariable("id") long id) {
        return service.find(id);
    }
}
