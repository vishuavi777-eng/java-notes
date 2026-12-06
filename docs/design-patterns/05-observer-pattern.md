# Observer Pattern

## Definition

Establishes a one-to-many dependency: a subject publishes an event and registered observers react.

## Why It Matters

Avoid coupling the task workflow to every independent listener; separate optional reactions.

## Core Example

~~~java
record TaskAssigned(long taskId, long employeeId) {}
interface TaskListener { void onAssigned(TaskAssigned event); }
final class TaskEventPublisher {
    private final List<TaskListener> listeners;
    TaskEventPublisher(List<TaskListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }
    void publish(TaskAssigned event) {
        for (TaskListener listener : listeners) listener.onAssigned(event);
    }
}
~~~

## Common Traps

- In-process observers are not automatically asynchronous or durable.
- If a synchronous listener throws, later listeners may not execute.
- Unsubscribe or bound registrations; avoid memory leaks.
- Publish durable events after transaction commit/outbox when required.

## Interview Answer

Observer lets subscribers react to events without the subject knowing their concrete classes. I define delivery and failure semantics instead of assuming publish means reliable messaging.

## Quick Revision

- Subject knows abstraction, observers react.
- Synchronous vs async is separate choice.
- Use outbox for durable cross-service events.

## Deep Dive

### Observer vs broker publish/subscribe

In-process Spring ApplicationEventPublisher usually dispatches synchronously on the publishing thread unless configured otherwise; transactional event listeners can run after commit but are not durable outbox delivery. A broker separates processes and has explicit routing, ACK, retry and replay semantics. For the task assignment, an audit listener and notification listener can react independently; durable notification must be represented by an outbox. A thread-safe dynamic listener registry may use CopyOnWriteArrayList for read-heavy registration, but callbacks must be safe and exception policy deliberate. See [messaging](../messaging/index.md).
