package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("container")
@Testcontainers
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeMySqlTest {
    @Container @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");
    @Autowired EmployeeRepository repository;
    @PersistenceContext EntityManager em;

    @Test void findsEmployeeOnMySql() {
        Long id = repository.saveAndFlush(new Employee("Asha")).getId();
        em.clear();
        assertEquals(id, repository.findFirstByNameIgnoreCaseOrderByIdAsc("aSHA")
                .orElseThrow().getId());
    }
}
