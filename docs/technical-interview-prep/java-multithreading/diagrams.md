# Java Multithreading — Visual Revision

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## What happens when the thread pool fills?

![A pool has one core worker, up to two workers, and one queue slot. While accepted tasks stay busy, the first task starts the core worker, the second waits in the queue, the third starts the second worker, and the fourth is rejected.](../../assets/diagrams/java-thread-pool-admission.svg)

The lab holds the workers so you can see the exact admission order. Notice that the third task starts an extra worker while the second is still queued. The order in which tasks are submitted does not guarantee the order in which they start. [Follow the full thread pool in the tutorial](tutorial.md#3-follow-the-full-thread-pool) · [ThreadPoolExecutor admission rules](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)

**Recall check.** If the queue could hold two tasks, which submission would start the second worker? What would happen if the queue could keep growing?
