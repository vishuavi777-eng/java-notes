package com.vishwambhar.microservices.employee_service;

final class EmployeeName {
    private EmployeeName() {}
    static String normalize(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        return name.strip();
    }
}
