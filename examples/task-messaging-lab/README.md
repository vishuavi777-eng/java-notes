# Task notification messaging lab

Java 17, Spring Boot 4.1.0, H2, RabbitMQ AMQP 0.9.1 and Kafka. The RabbitMQ and Kafka profiles use the same outbox/consumer processing model; enable exactly one. See the [lab guide](../../docs/messaging/task-notification-lab.md) for commands, expected outcomes, and caveats.

Run the independent reference checks with Python 3:

```bash
python3 checks/reference_checks.py
```

For the actual Spring smoke, build with Maven, start a **fresh isolated local lab broker** with Docker Compose, then run:

```bash
mvn clean package
docker compose up -d rabbit
python3 checks/spring_broker_smoke.py rabbit
# Or, independently, with a fresh Kafka lab:
docker compose up -d kafka
python3 checks/spring_broker_smoke.py kafka
```

The smoke script requires an empty lab topic/queue, uses a fresh in-memory DB, and never purges/reset brokers. On an existing lab broker with retained records, use a fresh isolated broker instance; don't point the smoke at production. The actual Maven build and broker tests have not run in the editing environment. The reference model tests SQLite transactions, not Spring or broker behavior.
