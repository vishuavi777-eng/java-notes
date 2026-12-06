# Spring Boot messaging integration

For the project's Boot **4.1.0** baseline use spring-boot-starter-amqp (classic RabbitMQ AMQP 0.9.1) and spring-boot-starter-kafka. Do not blindly follow the newer Boot AMQP starter naming: changes proposed in 4.1 M3 were reverted in M4 for a later release. Boot manages client versions. See [the release note](https://spring.io/blog/2026/03/26/spring-boot-4-1-0-m4-available-now/).

| RabbitMQ | Kafka |
| --- | --- |
| RabbitTemplate | KafkaTemplate |
| Exchange, Queue, Binding beans | NewTopic beans / platform topic provisioning |
| @RabbitListener | @KafkaListener |
| CorrelationData + confirms/returns | Future of SendResult |
| Container ACK mode | Container offset commit mode |
| DLX + DLQ | DefaultErrorHandler + DeadLetterPublishingRecoverer |

```properties
spring.rabbitmq.publisher-confirm-type=correlated
spring.rabbitmq.publisher-returns=true
spring.rabbitmq.template.mandatory=true
spring.rabbitmq.listener.simple.acknowledge-mode=auto
spring.rabbitmq.listener.simple.default-requeue-rejected=false
```

```java
CorrelationData attempt = new CorrelationData(UUID.randomUUID().toString());
rabbitTemplate.convertAndSend("task.events", "task.assigned", json, attempt);
var confirm = attempt.getFuture().get(5, TimeUnit.SECONDS);
if (!confirm.ack() || attempt.getReturned() != null) {
    throw new IllegalStateException("Publish failed or unroutable");
}
```

Use stable eventId inside JSON, unique correlation ID per publication. AMQP 4.x Confirm record accessor ack() and CorrelationData.getReturned() are verified API names. Older callback examples use isAck(); avoid deprecated accessors.

Kafka:
```java
kafkaTemplate.send("task.events", Long.toString(taskId), json)
             .get(5, TimeUnit.SECONDS);
```

Future success is a broker acknowledgement, not consumer completion. Listener receives String JSON using String serializer/deserializer; parse into a known DTO (Boot 4 uses Jackson 3 by default). RabbitMQ also supports JSON MessageConverter but producer/consumer must agree on schema/type mapping; avoid default Java serialization across untrusted inputs. The lab uses string JSON on both brokers, avoiding class-name coupling.

Kafka record listener with enable-auto-commit=false and ack-mode=record; use CommonErrorHandler bean with DeadLetterPublishingRecoverer and FixedBackOff for bounded retries. Ensure DLT publish failure is surfaced so progress isn't treated as recovered prematurely. Non-blocking retry topics can violate per-partition completion ordering; choose based on workload.

**Interview answer:** I use templates for publishing and listeners for consumption. Confirm/future only means broker success; listener acknowledgement or commit follows durable processing. I configure routing, retries, DLT/DLQ and observability explicitly.

References: [Boot 4.1 AMQP](https://docs.spring.io/spring-boot/4.1-SNAPSHOT/reference/messaging/amqp.html), [Boot Kafka](https://docs.spring.io/spring-boot/reference/messaging/kafka.html), [Spring Kafka error handling](https://docs.spring.io/spring-kafka/reference/kafka/annotation-error-handling.html).
