# RabbitMQ and Kafka — Visual Revision

[Canonical lessons](../../messaging/index.md) · [Quick revision](../../quick-revision/messaging.md) · [Spring Task/Notification lab](../../messaging/task-notification-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Follow one task event through both brokers

![RabbitMQ routes a task assignment through an exchange to the notification queue. A worker acknowledges the delivery after processing. Kafka appends a task assignment to one partition. Notification and audit groups read the retained log independently, using their own committed offsets.](../../assets/diagrams/task-messaging-rabbitmq-kafka.svg)

In RabbitMQ, workers on the same queue share deliveries. If audit also needs the message, bind a separate queue. In Kafka, the notification and audit groups can read the same topic independently. The notification group's commit records its progress, and audit can still replay retained records. [Run both paths](tutorial.md)

**Recall check.** When does RabbitMQ return an unroutable message? Why can a Kafka group read the same partition after another group commits? In either system, what can happen if a worker crashes just after saving a database change? [Review delivery guarantees](deep.md#9-delivery-guarantees-and-idempotency)
