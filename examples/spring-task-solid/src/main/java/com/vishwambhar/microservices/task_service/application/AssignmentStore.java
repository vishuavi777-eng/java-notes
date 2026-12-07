package com.vishwambhar.microservices.task_service.application;

import com.vishwambhar.microservices.task_service.application.Models.Task;

public interface AssignmentStore {
    // Atomically validate open task, select eligible employee, reserve capacity,
    // and save the assigned task. Missing task => NotFound; state/capacity => Conflict.
    Task assign(long taskId, AllocationPolicy policy);
}
