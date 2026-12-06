# Resilience4j Visual Revision

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md)

## Circuit breaker states

![CLOSED admits calls and opens when either threshold is met after the minimum sample. OPEN rejects new calls and moves to HALF_OPEN after the wait. HALF_OPEN admits probes and closes when both rates are below threshold or reopens when either meets threshold.](../../assets/diagrams/resilience4j-states.svg)

**Recall check.** With a five-call minimum, explain why four failed calls in a row leave the breaker closed. Then explain when the same breaker starts accepting recovery probes. [CircuitBreaker state and threshold rules](https://resilience4j.readme.io/docs/circuitbreaker)

## Execution order

![With CircuitBreaker outside Retry, one failure followed by success produces one recorded success. With Retry outside CircuitBreaker, the same sequence produces one recorded failure and one recorded success if both attempts are permitted.](../../assets/diagrams/resilience4j-execution-order.svg)

Read each chain from the outer wrapper toward Feign. Assume the first failure qualifies for Retry, both attempts are permitted, and the breaker records that failure type. If the bulkhead wraps Retry, its permit stays held through backoff and both attempts. [Deep notes on execution order](deep.md#6-execution-order-changes-what-gets-counted)
