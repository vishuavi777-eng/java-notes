package com.vishwambhar.microservices.employee_service;

import java.util.*;

public final class EmployeeStore {
    public record Employee(long id, String name, String email, boolean active) {}

    public static final class NotFound extends RuntimeException {
        public NotFound(long id) { super("Employee " + id + " not found"); }
    }

    public static final class DuplicateEmail extends RuntimeException {
        public DuplicateEmail() { super("Email is already registered"); }
    }

    private final Map<Long, Employee> employees = new LinkedHashMap<>();
    private long nextId = 1;

    public synchronized List<Employee> findAll() {
        return List.copyOf(employees.values());
    }

    public synchronized Employee find(long id) {
        Employee employee = employees.get(id);
        if (employee == null) throw new NotFound(id);
        return employee;
    }

    public synchronized Employee create(String name, String email) {
        String normalized = normalizeEmail(email);
        ensureUnique(normalized, 0);
        String validName = checkedName(name);
        Employee employee = new Employee(nextId++, validName, normalized, true);
        employees.put(employee.id(), employee);
        return employee;
    }

    public synchronized Employee replace(long id, String name, String email, boolean active) {
        find(id);
        String normalized = normalizeEmail(email);
        ensureUnique(normalized, id);
        Employee employee = new Employee(id, checkedName(name), normalized, active);
        employees.put(id, employee);
        return employee;
    }

    public synchronized Employee setActive(long id, boolean active) {
        Employee current = find(id);
        Employee employee = new Employee(id, current.name(), current.email(), active);
        employees.put(id, employee);
        return employee;
    }

    public synchronized void delete(long id) {
        find(id);
        employees.remove(id);
    }

    private void ensureUnique(String email, long exceptId) {
        for (Employee employee : employees.values()) {
            if (employee.id() != exceptId && employee.email().equals(email))
                throw new DuplicateEmail();
        }
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email required");
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String checkedName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");
        return name.strip();
    }
}
