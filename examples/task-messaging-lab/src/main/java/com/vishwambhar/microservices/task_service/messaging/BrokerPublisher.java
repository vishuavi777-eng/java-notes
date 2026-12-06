package com.vishwambhar.microservices.task_service.messaging;

interface BrokerPublisher {
    void publish(TaskStore.Pending pending) throws Exception;
}
