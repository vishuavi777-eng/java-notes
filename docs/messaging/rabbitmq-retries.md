# RabbitMQ retry, backoff and dead letters

An immediate requeue repeatedly delivers the same failing message and can overload the broker/consumer. Retry transient failures with bounded attempts and backoff (jitter in production); reject malformed or permanent failures without endless retry. A DLX is an exchange; DLQ is a queue bound to it.

![Retry and dead-letter flow](../assets/diagrams/rabbitmq-retry-flow.svg)

A message can be dead-lettered because it was rejected without requeue, its TTL expired, queue length limits were exceeded, or a quorum queue exceeded its delivery limit. Exact behavior depends on queue type/config. If no DLX is configured, a rejected non-requeued delivery can be discarded.

| Strategy | Benefits | Limits |
| --- | --- | --- |
| In-listener bounded retries | Easy, preserves record scope | Occupies worker/thread while sleeping |
| Retry queue with TTL + DLX back to main | Delays work without occupying listener | Manage retry count, ordering, routing and TTL/head-of-line issues |
| Final DLQ | Isolate poison messages and investigate | Not a retry scheduler or infinite storage |

Example local exercise: attempt notification delivery twice (one retry), then throw AmqpRejectAndDontRequeueException. Broker routes to the configured DLX, whose binding sends it to the DLQ. Count attempts; alert on DLQ depth and age; inspect payload safely; fix cause then replay with the same event ID. Do not blindly replay all poison messages.

Broker DLX transfer reliability depends on queue type and configuration. Default dead-lettering is not guaranteed atomic with delivery to destination; quorum queues support explicitly configured at-least-once dead-lettering (with compatible overflow/policy), possibly duplicates. Monitor target availability and do not claim DLQ is loss-proof. Prefer operational policies where possible.

Use a unique idempotency constraint before acknowledging; if a retry is an external email call, a provider idempotency key or a separate delivery ledger/reconciliation is needed.

**Interview answer:** I distinguish transient and permanent errors, use a bounded retry/backoff policy, then isolate failures through DLX/DLQ. I monitor and replay deliberately, and protect effects from duplicate deliveries.

References: [Dead lettering](https://www.rabbitmq.com/docs/dlx), [Consumer ACK and reject](https://www.rabbitmq.com/docs/confirms).
