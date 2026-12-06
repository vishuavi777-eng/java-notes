# Command Pattern

## Definition

Represents a request/action with the parameters needed to execute it, decoupling the initiator from execution.

## Why It Matters

Queue, schedule, log or retry work without tying the caller to the receiver implementation.

## Core Example

~~~java
interface Command { void execute(); }
interface TaskService { void assign(long taskId, long employeeId); }
record AssignTaskCommand(TaskService service, long taskId, long employeeId)
        implements Command {
    public void execute() { service.assign(taskId, employeeId); }
}
~~~

## Common Traps

- Do not serialize a live service reference across a broker.
- Retry does not become safe automatically; use stable operation IDs and durable idempotency.
- Undo is business compensation and may fail; not automatic transaction rollback.

## Interview Answer

Command makes an operation an object. For in-process execution it may hold a receiver; for durable messaging use a serializable command DTO and dispatch to a handler, with idempotency.

## Quick Revision

- Request as data/action.
- Invoker vs receiver.
- Retry/undo have explicit semantics.

## Deep Dive

### Command vs Strategy

A strategy represents an interchangeable algorithm; a command represents a particular action and data. Runnable is command-like. A scheduler can queue in-memory commands for short-lived work, but durable commands consist of versioned data and handler routing. Consider permission at execution time, duplicate commands, retry, expiry and audit. Undo can store previous state or apply compensating business operations; not all operations can be reversed. See [messaging](../messaging/delivery-guarantees.md).
