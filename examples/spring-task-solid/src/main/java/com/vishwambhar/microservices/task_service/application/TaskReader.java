package com.vishwambhar.microservices.task_service.application;

import java.util.Optional;
import com.vishwambhar.microservices.task_service.application.Models.Task;

public interface TaskReader {
    Optional<Task> find(long taskId);
}
