# Kafka producer internals and tuning

KafkaProducer.send usually returns a future before broker acknowledgement. The producer serializes key/value, selects a partition, appends to a per-partition batch in the accumulator; a sender thread sends batches to leaders, processes responses and retries eligible errors. send can still block waiting for metadata or buffer space up to max.block.ms.

| Setting | Purpose |
| --- | --- |
| batch.size | Target byte capacity for a partition batch |
| linger.ms | Allows a short wait for batching before sending |
| buffer.memory | Approximate buffering budget, not a strict total memory cap |
| compression.type | Reduce network/disk bytes at CPU cost |
| request.timeout.ms | Broker response wait for requests |
| delivery.timeout.ms | Upper bound on reporting success/failure after send returns, including delays/retries |
| max.in.flight.requests.per.connection | Outstanding requests; interacts with ordering/idempotence |

Use bounded send waits and futures/callbacks. A future timeout or connection failure can be ambiguous; the record may exist. Retrying business publication with a new send can create duplicates even if producer idempotence is enabled.

```properties
spring.kafka.producer.acks=all
spring.kafka.producer.properties.enable.idempotence=true
spring.kafka.producer.properties.max.in.flight.requests.per.connection=5
spring.kafka.producer.properties.delivery.timeout.ms=10000
spring.kafka.producer.properties.request.timeout.ms=5000
spring.kafka.producer.properties.linger.ms=5
```

Idempotence requires acks all, positive retries and max in-flight <= 5; Kafka preserves order for supported idempotent settings. Without idempotence, retrying an earlier batch while later batches succeed can reorder. Explicitly verify config; avoid adding unbounded retries at several layers. Balance throughput and latency with measured batch fill and compression. A hot key can bottleneck one partition.

**Interview answer:** Producer accumulates serialized records into partition batches and sends asynchronously; batching/compression improve throughput. I tune latency and memory, enable idempotence under compatible settings and track the future, including ambiguous outcomes.

Reference: [Kafka producer configs](https://kafka.apache.org/43/configuration/producer-configs/).
