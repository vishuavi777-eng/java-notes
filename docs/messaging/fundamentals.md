# Messaging fundamentals

Asynchronous processing lets an API commit a task and return without waiting for email, report generation or audit work. The broker receives messages, stores or routes them according to its semantics and delivers them when consumers are ready. There is still a finite capacity and a maximum acceptable delay.

| Term | Meaning |
| --- | --- |
| Producer/publisher | Sends a message |
| Consumer/subscriber | Receives and processes a message |
| Command | Request to perform work (SendNotification) |
| Event | Fact that happened (TaskAssigned) |
| ACK | Acknowledgement of a particular stage, not universal success |
| NACK/reject | Signal failure; requeue or dead-letter according to policy |
| Backpressure | Limit admission/in-flight work when downstream cannot keep up |

## Task assignment

The user-facing API should promise that the task was stored, not that a notification is delivered. Save the task and an outbox record in one DB transaction, then publish asynchronously. The worker updates its notification status and handles duplicates. See [delivery guarantees](delivery-guarantees.md). If the client needs completion status, return an ID and expose a status endpoint. A command can use 202 Accepted when work is merely accepted, while a committed task can return 201 even if notifications are pending.

Use an event envelope with eventId (stable across retry), eventType, schemaVersion, taskId/aggregateId, timestamp, and relevant data. Do not publish JPA entities, secrets or unnecessary personal information. Changes should be backward compatible (add optional fields, tolerate unknown fields, do not silently change meaning).

Synchronous calls are appropriate when the caller needs an immediate answer. Asynchronous events provide independent consumption and burst absorption but introduce lag, retries, ordering and operational complexity.

**Interview answer:** A broker separates sender and receiver in time. I define the API promise, reliable publication, acknowledgement after successful processing and a strategy for duplicates and backlog.
