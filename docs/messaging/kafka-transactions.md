# Kafka idempotence, transactions and exactly-once scope

Idempotent producer uses producer ID/epoch and sequence numbers to deduplicate supported retries at the broker. It does not deduplicate arbitrary separate application sends, two producers or an external SQL/email effect.

A transactional producer has a transactional.id; initialize transactions, begin, send records, optionally associate consumer offsets with the transaction, then commit or abort. A new producer for the same transactional identity fences stale producers. Assign unique transaction IDs to concurrently running instances.

```java
producer.initTransactions();
producer.beginTransaction();
producer.send(new ProducerRecord<>("task-processed", key, value)).get();
producer.sendOffsetsToTransaction(offsets, consumer.groupMetadata());
producer.commitTransaction();
```

This successful-path-only consume-process-produce flow requires auto commit disabled, offsets for only completed input records, configured transactional.id and read_committed downstream consumers. On an abortable failure, abort the transaction; on fatal/fenced producer errors, close the producer. Production code handles fatal vs abortable errors and uncertain commit outcomes separately; do not blindly abort a fenced producer. A read_committed consumer does not expose aborted transactions, and records beyond an unresolved transaction may be delayed until it completes.

Choose Kafka transactions when publishing Kafka output and atomically committing Kafka input progress. Exactly-once Kafka processing semantics do not extend automatically to a MySQL update or external provider. For those use [idempotent consumers/outbox](delivery-guarantees.md). Spring Kafka can configure transaction-capable producers by transactional-id prefix and a transaction manager; configure unique prefixes per instance and understand rollback/recovery behavior.

**Interview answer:** Idempotence deduplicates producer retries; transactions atomically group Kafka records and offsets. Exactly-once has a Kafka scope; external business effects still need independent idempotency.
 
References: [Kafka design](https://kafka.apache.org/documentation/#semantics), [Spring Kafka transactions](https://docs.spring.io/spring-kafka/reference/kafka/transactions.html).
