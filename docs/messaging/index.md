# RabbitMQ and Kafka

A broker decouples producers from downstream work. It changes the failure model rather than eliminating failures. Follow one Employee/Task assignment through routing, delivery, acknowledgement, retries and durable business effects.

| Stage | Lessons |
| --- | --- |
| Foundations | [Messaging fundamentals](fundamentals.md), [Choosing RabbitMQ or Kafka](broker-comparison.md) |
| RabbitMQ | [Exchanges and routing](rabbitmq-routing.md), [Confirms and reliability](rabbitmq-reliability.md), [Retries and dead letters](rabbitmq-retries.md), [Consumers and prefetch](rabbitmq-consumers.md) |
| Kafka | [Topics, partitions and storage](kafka-storage.md), [Consumer groups and offsets](kafka-consumers.md), [Replication and KRaft](kafka-replication.md), [Producer internals](kafka-producers.md), [Idempotence and transactions](kafka-transactions.md) |
| Production | [Delivery guarantees and outbox](delivery-guarantees.md), [Spring integration](spring-messaging.md), [Observability](observability.md) |
| Practice | [Task notification lab](task-notification-lab.md), [Quick revision](../quick-revision/messaging.md), [Study tracker](../study-tracker/messaging-progress.md) |

Java 17 and Spring Boot 4.1.0 are the application baseline. The lab compares AMQP 0.9.1 RabbitMQ and Kafka; full runtime tests require a local broker and Maven.
