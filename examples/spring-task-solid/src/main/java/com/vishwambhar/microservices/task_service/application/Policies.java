package com.vishwambhar.microservices.task_service.application;

import java.util.Comparator;
import java.util.List;
import com.vishwambhar.microservices.task_service.application.Models.Employee;

public final class Policies {
    private Policies() {}

    public static final class LeastLoaded implements AllocationPolicy {
        public String id() { return "least-loaded"; }

        public long choose(List<Employee> eligible) {
            return eligible.stream()
                .min(Comparator.comparingInt(Employee::openTasks)
                    .thenComparingLong(Employee::id))
                .orElseThrow().id();
        }
    }

    public static final class HighestSkill implements AllocationPolicy {
        public String id() { return "highest-skill"; }

        public long choose(List<Employee> eligible) {
            return eligible.stream()
                .min(Comparator.comparingInt(Employee::skill).reversed()
                    .thenComparingLong(Employee::id))
                .orElseThrow().id();
        }
    }
}
