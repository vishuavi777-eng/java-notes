# RabbitMQ publication, durability and acknowledgements

The publisher and consumer have different reliability signals.

![Independent RabbitMQ reliability stages](../assets/diagrams/rabbitmq-ack-stages.svg)

| Signal | What it establishes | What it does not establish |
| --- | --- | --- |
| Publisher confirm ACK | Broker accepted/handled publication according to queue type | Routing to expected queue, consumer processing |
| Publisher confirm NACK / timeout | Failure or uncertainty, depending on outcome | Message definitely absent |
| Mandatory return | No destination queue matched (when returned) | Consumer failure |
| Consumer ACK | Consumer tells broker processing is complete | Publisher received its confirm; external side effect exactly once |

An unroutable mandatory message can be returned and positively confirmed: the exchange handled it. Spring correlation data's returned message is populated before the confirm future completes when both features are configured. Use a fresh correlation ID per publish attempt but stable business eventId across attempts. Commit outbox publication state only after positive confirm and no return. If there is an alternate exchange, a routed fallback may not be returned; confirm does not prove the intended destination.

Durable exchange/queue declarations survive restart; persistent message delivery mode requests persistence. Durable topology alone does not protect transient messages in classic queues. Quorum queues replicate via a majority and persist their messages; plan an odd number of members (usually three or five), not one-node demo availability. Classic queues are not a substitute for replicated quorum queues. A confirm is not a transactional commit of your DB.

Consumer AUTO in Spring AMQP means container acknowledges on successful listener execution, not AMQP autoAck/no-ack. MANUAL allows explicit basicAck/basicNack; use delivery tag on its channel and only ACK after business commit. If the process dies before ACK, broker can redeliver. Auto/no-ack mode can lose work if process dies after delivery. Never ACK before the side effect is durable.

**Interview answer:** Publisher confirms protect publishing; mandatory returns detect unroutable messages; consumer ACK tracks processing. Durable topology, persistent delivery and quorum replication support broker durability, but duplicates and external consistency still require idempotency.

References: [RabbitMQ confirms](https://www.rabbitmq.com/docs/confirms), [Quorum queues](https://www.rabbitmq.com/docs/quorum-queues), [Spring AMQP template](https://docs.spring.io/spring-amqp/reference/amqp/template.html).
