# RabbitMQ exchanges, queues and routing

![RabbitMQ routing](../assets/diagrams/rabbitmq-routing.svg)

A connection is a TCP/protocol connection; channels are lightweight sessions multiplexed on it. Delivery tags and publisher confirms are channel-scoped. Reuse connections; avoid sharing an unmanaged channel concurrently across threads. A virtual host is a logical namespace with its own exchanges, queues and permissions; it is not full physical isolation.

Producers send to exchanges rather than directly to queues. Bindings describe routing rules. Workers consuming one queue compete for deliveries; services needing independent copies get separate queues.

| Exchange type | Matching rule | Task example |
| --- | --- | --- |
| Direct | Exact routing key | task.assigned → notification |
| Fanout | Every bound queue; routing key ignored | Broadcast to notification and audit |
| Topic | Dot-separated words; * one word, # zero or more | task.* vs task.# |
| Headers | Match headers using x-match all/any | Match event type and scope |

Example topic bindings: `task.*` matches task.assigned, not task.assigned.email; `task.#` matches both and task. An exchange with no matching binding drops unroutable messages unless an alternate exchange or mandatory return handles them. Default exchange has empty name and binds each queue with its own name.

```java
@Bean
TopicExchange tasks() { return new TopicExchange("task.events"); }

@Bean
Queue notifications() { return QueueBuilder.durable("notification.tasks").build(); }

@Bean
Binding assignment(Queue notifications, TopicExchange tasks) {
    return BindingBuilder.bind(notifications).to(tasks).with("task.assigned");
}
```

Queue ownership usually belongs to the consumer; event contract/exchange ownership belongs to the producer or agreed platform. Declarations must match existing queue attributes and arguments or the broker can reject them (PRECONDITION_FAILED). Configure production DLX rules through policies where possible; changing baked-in queue arguments often requires migration.

**Interview answer:** Exchanges decide routing, queues hold deliveries and bindings connect them. Competing workers share one queue; independent subscribers need their own queues.

References: [Exchanges](https://www.rabbitmq.com/docs/exchanges), [Queues](https://www.rabbitmq.com/docs/queues), [Channels](https://www.rabbitmq.com/docs/channels).
