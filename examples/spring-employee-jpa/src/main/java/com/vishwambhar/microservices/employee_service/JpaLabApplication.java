package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.dao.OptimisticLockingFailureException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication
public class JpaLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(JpaLabApplication.class, args);
    }

    @Bean
    CommandLineRunner runLab(EmployeeService service, EntityManagerFactory factory) {
        return args -> {
            long id = service.seed();

            System.out.println("Step A: change a managed employee");
            service.rename(id, "Asha Rao");
            check("Asha Rao".equals(service.nameOf(id)), "Dirty checking committed");
            System.out.println("Name after commit: " + service.nameOf(id));

            System.out.println("Step B: flush, then roll back");
            try {
                service.renameAndRollBack(id, "Temporary name");
                throw new AssertionError("Expected rollback exception");
            } catch (LabRollbackException ex) {
                System.out.println("Rollback requested");
            }
            check("Asha Rao".equals(service.nameOf(id)), "Flush rolled back");
            System.out.println("Name after rollback: " + service.nameOf(id));

            System.out.println("Step C: load employees with lazy departments");
            Statistics stats = factory.unwrap(SessionFactory.class).getStatistics();
            stats.clear();
            List<EmployeeSummary> lazy = service.listEmployees(false);
            long lazyStatements = stats.getPrepareStatementCount();
            System.out.println(lazy);
            System.out.println("Step D: load employees with a fetch join");
            stats.clear();
            List<EmployeeSummary> fetched = service.listEmployees(true);
            long fetchStatements = stats.getPrepareStatementCount();
            check(lazy.equals(fetched), "Same DTO results");
            check(lazyStatements == 3 && fetchStatements == 1,
                "Expected 3 vs 1 statements; observed " + lazyStatements + " vs " + fetchStatements);
            System.out.println("Prepared statements: " + lazyStatements + " vs " + fetchStatements);

            System.out.println("Step E: reject stale detached edit");
            Employee stale = service.detachedEmployee(id);
            service.rename(id, "Newer name");
            stale.rename("Stale edit");
            try {
                service.mergeEmployee(stale);
                throw new AssertionError("Expected optimistic-lock conflict");
            } catch (OptimisticLockingFailureException | OptimisticLockException expected) {
                System.out.println("Stale edit rejected");
            }
            check("Newer name".equals(service.nameOf(id)), "Newer edit preserved");
            System.out.println("All JPA lab assertions passed");
        };
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

@Entity
@Table(name = "departments")
class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @OneToMany(mappedBy = "department")
    private List<Employee> employees = new ArrayList<>();

    protected Department() {}

    Department(String name) {
        this.name = name;
    }

    Employee addEmployee(String name) {
        Employee employee = new Employee(name, this);
        employees.add(employee);
        return employee;
    }

    public String getName() {
        return name;
    }
}

@Entity
@Table(name = "employees")
class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    protected Employee() {}

    Employee(String name, Department department) {
        this.name = name;
        this.department = department;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    void rename(String name) {
        this.name = name;
    }

    public Department getDepartment() {
        return department;
    }
}

interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findAllByOrderByIdAsc();

    @Query("select e from Employee e join fetch e.department order by e.id")
    List<Employee> findAllWithDepartments();
}

record EmployeeSummary(String name, String department) {}

class LabRollbackException extends RuntimeException {}

@Service
class EmployeeService {
    private final EmployeeRepository employees;

    @PersistenceContext
    private EntityManager entityManager;

    EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    @Transactional
    public long seed() {
        Department engineering = new Department("Engineering");
        Department operations = new Department("Operations");
        entityManager.persist(engineering);
        entityManager.persist(operations);
        Employee asha = employees.save(engineering.addEmployee("Asha"));
        employees.save(operations.addEmployee("Ravi"));
        return asha.getId();
    }

    @Transactional
    public void rename(long id, String name) {
        Employee employee = findEmployee(id);
        if (employee != findEmployee(id)) throw new AssertionError("Identity map broken");
        System.out.println("Same managed instance: true");
        employee.rename(name);
    }

    @Transactional
    public void renameAndRollBack(long id, String name) {
        Employee employee = findEmployee(id);
        employee.rename(name);
        entityManager.flush();
        System.out.println("Flushed the change inside the transaction");
        throw new LabRollbackException();
    }

    @Transactional(readOnly = true)
    public String nameOf(long id) {
        return findEmployee(id).getName();
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummary> listEmployees(boolean fetchDepartments) {
        List<Employee> result = fetchDepartments
                ? employees.findAllWithDepartments()
                : employees.findAllByOrderByIdAsc();
        return result.stream()
                .map(employee -> new EmployeeSummary(
                        employee.getName(), employee.getDepartment().getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Employee detachedEmployee(long id) {
        return findEmployee(id); // context ends on return
    }

    @Transactional
    public void mergeEmployee(Employee detached) {
        employees.saveAndFlush(detached);
    }

    private Employee findEmployee(long id) {
        return employees.findById(id).orElseThrow();
    }
}
