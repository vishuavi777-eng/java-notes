package com.vishwambhar.microservices.task_service.application;

import java.util.*;
import com.vishwambhar.microservices.task_service.application.Models.Task;

public final class AssignmentService {
    private final AssignmentStore store;
    private final Map<String, AllocationPolicy> policies;

    public AssignmentService(AssignmentStore store, List<AllocationPolicy> available) {
        this.store = Objects.requireNonNull(store);
        Map<String, AllocationPolicy> registry = new HashMap<>();
        for (AllocationPolicy policy : available) {
            String id = policy.id();
            if (id == null || id.isBlank() || registry.putIfAbsent(id, policy) != null) {
                throw new IllegalArgumentException("Invalid or duplicate policy: " + id);
            }
        }
        if (registry.isEmpty()) throw new IllegalArgumentException("No policies configured");
        this.policies = Map.copyOf(registry);
    }

    public Task assign(long taskId, String policyId) {
        if (taskId <= 0 || policyId == null || policyId.isBlank()) {
            throw new IllegalArgumentException("Positive task ID and policy required");
        }
        AllocationPolicy policy = policies.get(policyId);
        if (policy == null) throw new IllegalArgumentException("Unknown policy: " + policyId);
        return store.assign(taskId, policy);
    }
}
