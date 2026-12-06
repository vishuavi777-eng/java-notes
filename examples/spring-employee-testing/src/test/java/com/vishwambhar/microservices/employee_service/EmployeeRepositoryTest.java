package com.vishwambhar.microservices.employee_service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class EmployeeRepositoryTest {
    @Autowired
    private EmployeeRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void findsEmployeeIgnoringCase() {
        Long id = repository.saveAndFlush(new Employee("Asha")).getId();
        entityManager.clear();

        Employee result = repository.findFirstByNameIgnoreCaseOrderByIdAsc("aSHA").orElseThrow();

        assertEquals(id, result.getId());
        assertEquals("Asha", result.getName());
    }
}
