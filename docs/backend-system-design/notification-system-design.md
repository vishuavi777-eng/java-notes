# Notification System Design

## Definition

A notification system sends messages to users through email, SMS, push notification, or in-app notification.

## Why It Matters

Many business systems need notifications for task assignment, reminders, alerts, and status changes.

## Core Example

```text
Task Assigned -> Notification Event -> Queue -> Notification Worker -> SMS/Email
```

## Common Traps

- Sending notifications inside main transaction.
- No retry on provider failure.
- No notification history.
- Sending duplicate notifications.
- Not respecting user preferences.

## Interview Answer

A good notification system should be asynchronous. When an event happens, such as task assignment, the backend saves the main business data and publishes a notification job. A worker processes the job and sends email, SMS, or push notification. The system should track status, retry failures, and avoid duplicate notifications.

## Quick Revision

- Notifications should often be async.
- Use queue for reliability.
- Track notification status.
- Retry failed sends.
- Avoid duplicates.
- Respect user preferences.

## Deep Dive

### Basic Flow

```text
1. Task assigned.
2. Notification job created.
3. Worker picks job.
4. Message sent through provider.
5. Status saved as SENT or FAILED.
```

### Notification Table

```text
notifications
- id
- user_id
- type
- channel
- message
- status
- retry_count
- created_at
- sent_at
```

### Employee Task Example

When admin assigns a call to an employee, the system can send:

- in-app notification
- email
- SMS
- push notification

### Common Interview Questions

- How do you design notification system?
- Why use queue?
- How do you handle failed notifications?
- How do you avoid duplicate notifications?


## Delivery reliability and preference design

API commits domain event plus outbox; worker routes by channel and allowed preference, selects provider adapter, and records delivery attempt with a unique notification ID. Model PENDING, SENT/ACCEPTED, FAILED, DELIVERED only when provider evidence supports it. Provider ACK often means accepted, not delivery to recipient. Use per-recipient/channel dedup keys, rate limits, retry transient failures with jitter, dead-letter permanent failures, and reconcile ambiguous provider timeouts with provider idempotency/status API. Do not mark a delivery successful merely because broker acknowledged.

Respect consent/preferences, avoid logging sensitive content, and enforce tenant boundaries. User preference changes and cancellation require a policy for already queued work. Scale workers by backlog age and provider quota; isolate channels so one outage does not block all. Monitor pending age, retry rate, DLQ, provider latency and delivery outcome. [Messaging lab](../messaging/task-notification-lab.md) demonstrates durable event and duplicate-safe DB effect, not real email.
