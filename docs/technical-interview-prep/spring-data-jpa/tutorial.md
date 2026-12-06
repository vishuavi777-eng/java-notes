# Spring Data JPA and Transactions — Hands-on Tutorial

For the enhanced, checked-in project with automatic assertions, follow the [canonical Employee JPA lab](../../spring/data-jpa/employee-jpa-lab.md). This inline historical tutorial is an alternate manual version; its outputs and counts are expected, not verified runtime results.

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Transaction diagram](diagrams.md)

The Employee API in the [previous chapter](../spring-mvc-rest/deep.md) stored employees in a map. This lab uses a database and adds a Department. It runs from the command line so you can focus on JPA and see which SQL statements run at each step.

## 1. Set up the project

Create a Spring Boot 4.1.0 Maven project with Java 17 or newer. Put the Java file in `src/main/java/com/vishwambhar/microservices/employee_service/JpaLabApplication.java` and the settings in `src/main/resources/application.properties`. Here is a complete `pom.xml` for the lab.

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
    </parent>
    <groupId>com.vishwambhar.microservices</groupId>
    <artifactId>employee-jpa-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
~~~

~~~properties
spring.datasource.url=jdbc:h2:mem:employee-lab
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=false
~~~

H2 keeps this database in memory for the lab. Hibernate creates the schema on startup and drops it on shutdown. In an existing MySQL project, use the project's data source and schema migrations. Use H2 for the steps here so that the SQL and query counts match the lab.

## 2. Add the entities, repository, and service

Copy the complete example into `JpaLabApplication.java`. At startup, the runner calls the injected service bean. Each service call can start its own transaction.

~~~java
package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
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
    CommandLineRunner runLab(EmployeeService service) {
        return args -> {
            long id = service.seed();

            System.out.println("Step A: change a managed employee");
            service.rename(id, "Asha Rao");
            System.out.println("Name after commit: " + service.nameOf(id));

            System.out.println("Step B: flush, then roll back");
            try {
                service.renameAndRollBack(id, "Temporary name");
            } catch (LabRollbackException ex) {
                System.out.println("Rollback requested");
            }
            System.out.println("Name after rollback: " + service.nameOf(id));

            System.out.println("Step C: load employees with lazy departments");
            System.out.println(service.listEmployees(false));
            System.out.println("Step D: load employees with a fetch join");
            System.out.println(service.listEmployees(true));
        };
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

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    void rename(String name) {
        this.name = name;
    }

    Department getDepartment() {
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
        System.out.println("Same managed instance: " + (employee == findEmployee(id)));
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

    private Employee findEmployee(long id) {
        return employees.findById(id).orElseThrow();
    }
}
~~~

## 3. Run it and follow the SQL

From the directory with `pom.xml`, run:

~~~bash
mvn spring-boot:run
~~~

Use `./mvnw spring-boot:run` if the project has a Maven wrapper. You will see schema creation and inserts first. Look for the four step labels among the SQL statements.

### A. Change an employee without calling save again

The first lookup inside `rename` loads Asha into the persistence context. The second lookup uses the same managed Java object and prints `Same managed instance: true`. Then the code changes the name. When the transaction finishes normally, Hibernate sees the change and sends an UPDATE during flush. The next call opens a new transaction and prints `Name after commit: Asha Rao`.

The UPDATE also includes a check on the old version. Since `Employee` has `@Version`, Hibernate can tell when another transaction has already changed that row. [Jakarta Persistence entity versions](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

### B. Flush a change and roll it back

`renameAndRollBack` changes the name and calls `flush()`. In the logs, you can see the UPDATE **before** `Flushed the change inside the transaction`. The method then throws a runtime exception. The transaction rolls back before the runner catches the exception. When the runner reads the employee in a new transaction, it prints `Name after rollback: Asha Rao`. The temporary name was sent to the database as SQL and rolled back. [Spring transaction rollback rules](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) · [Hibernate flushing](https://docs.hibernate.org/orm/current/userguide/html_single/#flushing)

### C. Spot the extra SELECTs

In the lazy-loading run, Hibernate first reads the two employees. The mapping code then calls `getDepartment().getName()` for each one. Because they belong to different departments, Hibernate reads each department separately. Count **three SELECTs** between the Step C and Step D labels. If both employees shared one department, the persistence context could reuse it and issue fewer SELECTs.

### D. Load what the use case needs

The second read calls `findAllWithDepartments`. The JPQL fetch join loads the employees and their departments with **one SELECT** in this lab. Both reads return the same employee summaries. The service maps to DTOs while the transaction is open, so the caller receives all the fields it needs. [Hibernate fetching](https://docs.hibernate.org/orm/current/userguide/html_single/#fetching)

## 4. Try these changes

1. In `rename`, put `entityManager.detach(employee)` immediately before changing the name. Predict the value printed after the method returns. The object is now detached, so the setter changes only that object and the database still returns `Asha`.
2. In Step B, keep the call to `flush()` and remove the exception from `renameAndRollBack`. The transaction can now commit. The next read returns `Temporary name`. Compare the output with the rollback run.
3. Change the second employee to use the Engineering department. In Step C, both employees now use the same managed Department once it is loaded. Count the statements again and explain why there is only one extra department SELECT.

Reset the earlier change before trying the next one so that each run starts from the original lab.
