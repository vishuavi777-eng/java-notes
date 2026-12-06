package com.vishwambhar.microservices.employee_service;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Asha", "  Asha  "})
    void savesCleanName(String input) {
        when(repository.save(any(Employee.class))).thenAnswer(call -> call.getArgument(0));

        EmployeeView result = service.create(input);

        assertEquals("Asha", result.name());
        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(saved.capture());
        assertEquals("Asha", saved.getValue().getName());
    }

    @Test
    void rejectsBlankWithoutSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.create(" "));
        verifyNoInteractions(repository);
    }

    @Test
    void reportsMissingEmployee() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFound.class, () -> service.find(99L));
    }
}
