# Task notification lab — RabbitMQ and Kafka

The standalone project `examples/task-messaging-lab` uses Java 17, Spring Boot 4.1.0 and H2, with either RabbitMQ (AMQP 0.9.1) or Kafka. It combines the Task API/relay and Notification consumer in one lab process for convenience; their database tables represent distinct responsibilities. In production deploy separately with independently owned durable databases. The notification effect is a DB record, not a real email/SMS.

## Start one broker and one profile

From the example directory:

```bash
mvn clean package
docker compose up -d rabbit
java -jar target/task-messaging-lab-1.0.0-SNAPSHOT.jar --spring.profiles.active=rabbit
```

RabbitMQ uses local port 5672, management UI 15672 and lab-only credentials lab / lab-only. The topology is an exchange, durable notification queue, DLX and DLQ. The listener uses AUTO container acknowledgement, not AMQP no-ack. Persistent messages and confirms are used; no multi-node quorum/failover is demonstrated.

Alternatively, stop the application and choose Kafka:

```bash
docker compose up -d kafka
java -jar target/task-messaging-lab-1.0.0-SNAPSHOT.jar --spring.profiles.active=kafka
```

Kafka official 4.3.0 image runs a single-node KRaft broker/controller; topics lab.task.events and lab.task.events.DLT have two partitions, replication factor one. The Kafka listener commits per record after successful return, disables auto commit, retries once with a short delay and publishes unrecoverable records to the DLT; DLT send failure is surfaced. The app profiles use distinct H2 files under data/ so a restart preserves the local source/outbox and simulated effect ledger. Run with exactly one profile and isolated lab brokers; do not reuse production credentials or endpoints.

## Save, publish and process

```bash
curl -i http://127.0.0.1:8084/tasks \
  -H 'Content-Type: application/json' -d '{"title":"Review employee task"}'
curl -sS http://127.0.0.1:8084/lab/stats
```

The response contains eventId, taskId, title, eventType, schemaVersion and occurredAt. HTTP 201 means task and outbox transaction committed, not notification completed. A scheduled relay waits outside the DB transaction for broker acceptance. Rabbit requires confirm ACK and no mandatory return; Kafka requires successful send future. A successful consumer transaction inserts the unique event ID and simulated effect together. Stats expose task count, pending/published outbox count, effect count, attempts, duplicate count and publishFailures.

The eventual expected changes on a fresh isolated lab: published=1, effects=1, pending=0.

## Exercise failures

```bash
curl -i -X POST 'http://127.0.0.1:8084/tasks?simulateRollback=true' \
  -H 'Content-Type: application/json' -d '{"title":"Never commit"}'
curl -i -X POST http://127.0.0.1:8084/lab/replay/EVENT_ID
curl -i http://127.0.0.1:8084/tasks \
  -H 'Content-Type: application/json' -d '{"title":"FAIL"}'
```

Replace EVENT_ID with the successful event ID above.

| Scenario | Expected outcome |
| --- | --- |
| Simulated source rollback | 409; task and outbox counts unchanged |
| Same event replay | The outbox row is marked pending again; duplicate delivery increments duplicate counter, no second effect |
| FAIL title | Two processing attempts, zero new effect and final DLQ/DLT entry |
| Broker unavailable | A committed source task remains in outbox; failed publish attempts are counted and retried on subsequent passes |
| Broker restored | Pending rows publish; duplicate delivery remains safe |
| Process crash after broker accept before outbox update | Possible duplicate publication; same event ID prevents duplicate DB effect |

Replay endpoint models the outcome of an uncertain publish, not a literal crash. The source API itself does not implement HTTP idempotency keys (see [distributed consistency](../microservices/distributed-consistency.md)); a repeated POST creates another task. Rabbit's lab DLX is default dead-lettering, not a loss-proof route. The Kafka DLT uses the same partition index and records retain their original payload.

Inspect RabbitMQ management at http://127.0.0.1:15672 (local lab), or read Kafka DLT independently:

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic lab.task.events.DLT \
  --from-beginning --max-messages 1 --timeout-ms 5000
```

A different consumer group can replay Kafka source events within retention. For example, in a fresh lab, use an independent group:

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic lab.task.events \
  --group lab-audit-example --from-beginning --max-messages 1 --timeout-ms 5000
```

Do not reset the live consumer group casually. For raw-client examples including mandatory return and replay, see the [original tutorial](../technical-interview-prep/rabbitmq-kafka/tutorial.md).

## Verification and production limitations

Run the checked-in Python scripts from the lab directory:

```bash
python3 checks/reference_checks.py
# After Maven packaging and starting a fresh isolated broker:
python3 checks/spring_broker_smoke.py rabbit
python3 checks/spring_broker_smoke.py kafka
```

The second and third commands are separate experiments requiring the respective fresh broker (no old queue/topic records); do not purge existing broker data automatically. The first ran 12 independent checks using SQLite transactions and a Python delivery model. It does not verify H2, Spring, RabbitMQ or Kafka. Actual Maven build and broker smoke tests remain pending because the environment lacks Maven and brokers/Docker.

Use durable outbox claims for multiple relay replicas, capped retry/backoff and poison-outbox handling, source/consumer database ownership, security, producer/consumer capacity, real provider idempotency, telemetry, dead-letter remediation, tested replication/failover and retention in production. This single scheduled relay deliberately retries pending rows on later passes, with no multi-worker coordination or exactly-once external email guarantee.

Stop only your lab app and brokers after the experiment (Ctrl+C and docker compose stop). Do not delete data files or reset offsets unless intentionally starting a new isolated lab.
