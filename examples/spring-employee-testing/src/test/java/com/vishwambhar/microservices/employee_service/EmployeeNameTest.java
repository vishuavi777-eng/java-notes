package com.vishwambhar.microservices.employee_service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import static org.junit.jupiter.api.Assertions.*;

class EmployeeNameTest {
    @ParameterizedTest
    @ValueSource(strings = {"Asha", " Asha ", "\tAsha\n"})
    void normalizesName(String input) {
        assertEquals("Asha", EmployeeName.normalize(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingName(String input) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> EmployeeName.normalize(input));
        assertEquals("Name is required", error.getMessage());
    }
}
