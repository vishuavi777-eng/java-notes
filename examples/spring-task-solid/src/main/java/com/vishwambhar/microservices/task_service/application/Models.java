package com.vishwambhar.microservices.task_service.application;

public final class Models {
    private Models() {}

    public enum Status { OPEN, ASSIGNED }

    public record Task(long id, String title, Status status, Long employeeId) {
        public Task {
            if (id <= 0 || title == null || title.isBlank() || status == null
                || (status == Status.OPEN && employeeId != null)
                || (status == Status.ASSIGNED && (employeeId == null || employeeId <= 0))) {
                throw new IllegalArgumentException("Invalid task");
            }
        }

        public Task assign(long employee) {
            if (status != Status.OPEN) throw new Conflict("Task already assigned");
            return new Task(id, title, Status.ASSIGNED, employee);
        }
    }

    public record Employee(long id, boolean active, int capacity, int openTasks, int skill) {
        public Employee {
            if (id <= 0 || capacity < 0 || openTasks < 0 || openTasks > capacity || skill < 0) {
                throw new IllegalArgumentException("Invalid employee");
            }
        }

        public boolean eligible() {
            return active && openTasks < capacity;
        }

        public Employee reserve() {
            if (!eligible()) throw new Conflict("Employee unavailable");
            return new Employee(id, active, capacity, openTasks + 1, skill);
        }
    }

    public static final class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }

    public static final class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }
}
