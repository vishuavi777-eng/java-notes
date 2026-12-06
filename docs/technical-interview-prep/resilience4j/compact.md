# Resilience4j Compact Interview Notes

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Deep preparation notes](deep.md) · [Two revision diagrams](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Why use resilience patterns?

Task Service calls Employee Service through OpenFeign to check who can be assigned a task. If Employee Service is slow, each blocking call can keep a Task Service thread and an HTTP connection busy. When enough requests are waiting, even other Task Service endpoints can slow down. This is how a problem in one service can spread to another, which is called a **cascading failure**.

## Feign timeouts and TimeLimiter

A **connect timeout** limits how long the client waits to establish a connection. A **read timeout** limits waits while reading the response. The full request can also spend time waiting for a free connection, trying again, or doing work in Task Service. Allow for all of these when deciding how long the caller can wait.

Resilience4j **TimeLimiter** can limit how long a caller waits for an asynchronous result. The work may keep running after the caller receives a timeout, depending on whether the operation supports cancellation. For a blocking Feign call, start with the HTTP client's connect and read timeouts.

## Retry

Retry gives a call another chance after a temporary failure, such as a connection error. Use it when the operation is safe to repeat and there is time left for another attempt. Skip retries for invalid input, a confirmed missing employee, or a call rejected by an open circuit breaker. In Resilience4j, `maxAttempts` includes the first attempt.

**Backoff** means waiting before the next attempt. **Jitter** adds a small random change to that wait so that many requests do not retry at the same moment. Check whether the gateway or HTTP client also retries. If two layers both retry, one user request can produce many calls to the same downstream service.

A write can succeed on the server even if the client times out before getting the response. Repeating that write can create a duplicate. One way to make the retry safe is to send the same **idempotency key** with each attempt. The server uses the key to recognize the original operation and avoid applying it twice.

## CircuitBreaker

A circuit breaker stops sending new calls to a dependency when too many recent calls fail or run slowly. It uses a **sliding window** that looks at either the last configured number of recorded calls or the calls recorded in a recent time period.

- **CLOSED** allows calls and records the results. Once the minimum number of calls has been recorded, the breaker opens if the failure rate or the slow-call rate reaches its configured threshold. A call that succeeds can still count as slow.
- **OPEN** rejects new calls before they reach the downstream service. This gives the service time to recover. Calls that already started can still finish.
- **HALF_OPEN** allows a limited number of trial calls after the wait. It closes when both rates are below their thresholds and opens again if either rate reaches its threshold.

Choose which exceptions should count as dependency failures. A connection error can count as a failure. If the application represents an expected business result as an exception, you can configure the breaker to ignore it. An ignored exception is left out of both the success and failure counts.

## Bulkhead

A bulkhead limits how many calls can run **at the same time**. It keeps calls to one slow dependency from using up too much of the application's capacity.

A **semaphore bulkhead** gives each call a permit and uses the caller's thread. A **thread-pool bulkhead** runs the work on dedicated threads and can queue a limited amount of work. Once all permits are taken, a semaphore bulkhead configured with zero wait rejects the next call immediately.

## RateLimiter

A rate limiter controls how many calls can start **in a time period**. Resilience4j refreshes the available permits at the start of each period. If a permit is unavailable, a call can wait up to the configured limit or fail immediately when that wait is set to zero.

Each application instance has its own in-memory rate limiter. To enforce one quota across several instances, use a shared policy, such as a gateway backed by a shared store. A client that exceeds its quota can receive HTTP 429.

## Execution order

The outer policy sees the result of the work inside it. Suppose the first Feign attempt fails and the next one succeeds.

- **CircuitBreaker outside Retry.** The breaker sees the final result, so it records one success. Its timing includes both attempts and the wait between them.
- **Retry outside CircuitBreaker.** The breaker sees each allowed attempt. It can record one failure and one success if both attempts reach Feign and the first error is configured as a failure.

A bulkhead outside Retry holds a permit for the whole request, including the wait between attempts. A bulkhead inside Retry handles each attempt separately. Spring uses the configured order of the policies around the method. Check the actual order with a test that counts downstream calls and checks breaker events. [Execution order diagram](diagrams.md#execution-order)

## Fallback and API response

A **fallback** is an alternative action or response when a call fails. If employee details are optional on a read endpoint, Task Service can return what it has and mark the missing or cached details clearly. If an inner fallback returns a value, an outer Retry or CircuitBreaker can see that value as a success.

For task assignment, Task Service needs to confirm the employee before saving. If Employee Service is unavailable after the allowed attempts, Task Service should fail the request before saving and can return HTTP 503. If Employee Service confirms that the employee does not exist, return the appropriate business error.

## Monitoring and testing

Track request counts, error rates, and response times. The p95 response time is the time within which 95% of requests finish. Also track downstream attempts, calls that still fail after all retry attempts, breaker state and rejections, available bulkhead permits, and rate-limit rejections. If downstream attempts rise faster than incoming requests, check whether retries are adding extra load.

Test the behavior with a simulated failure. Check the API response, how many calls reached Employee Service, and what the circuit breaker recorded. For a required lookup, also check that the task assignment was never saved.

## Practice questions

Answer each question aloud, then open it to check your answer.

??? question "1. Why use Resilience4j around a Feign call?"

    A slow Employee Service can keep too many Task Service threads and connections busy. I'd set Feign timeouts and retry the employee lookup only for temporary failures. I'd use a circuit breaker to stop calls during an outage and a bulkhead to limit how many calls run at once.

    **Follow-up:** Which setting limits how long Feign waits to read a response?

??? question "2. How does a circuit breaker decide when to open?"

    It records recent calls in a sliding window. Once the minimum number of calls is reached, it opens if either the failure rate or the slow-call rate is high enough. While open, it rejects new calls. Later, it allows a few trial calls in HALF_OPEN to see if the service has recovered.

    **Follow-up:** The minimum is five calls and the threshold is 50%. What happens after four failures, then after one success?

??? question "3. What would you retry in this project?"

    I'd retry the employee lookup after a temporary connection problem if there is time left. I'd set an attempt limit and wait briefly before trying again. For a write, I'd first make sure the server can recognize a retry and avoid applying the same change twice.

    **Follow-up:** With `maxAttempts=3`, how many retries can happen after the initial attempt?

??? question "4. How do Feign timeouts and TimeLimiter differ?"

    Feign timeouts limit how long the HTTP client waits to connect or read a response. TimeLimiter can limit how long the caller waits for an asynchronous result. The operation can keep running after that timeout if it cannot be cancelled.

    **Follow-up:** What can happen if a downstream write times out before its response arrives?

??? question "5. How does a bulkhead differ from a rate limiter?"

    A bulkhead limits how many calls can run at the same time. A rate limiter controls how many calls can start in a time period. I'd use a bulkhead to protect threads and connections, and a rate limiter to control the rate of traffic reaching a service.

    **Follow-up:** With three Task Service replicas and an in-memory rate limiter on each, how would you enforce one shared quota?

??? question "6. What changes if you swap CircuitBreaker and Retry?"

    With CircuitBreaker on the outside, it sees the final result after Retry finishes. With Retry on the outside, the breaker sees each attempt it allows through. I'd check the order by counting calls to Employee Service and checking what the breaker recorded.

    **Follow-up:** If the bulkhead is outside Retry, when does it release its permit?

??? question "7. What response would you send if Employee Service is unavailable?"

    Task Service needs to confirm the employee before assigning the task. If it cannot do that, I'd return HTTP 503 and leave the task unassigned. If a read endpoint only needs employee details for display, it can return a partial result or a clearly marked cached value.

    **Follow-up:** What changes if Employee Service returns a valid response saying the employee does not exist?

??? question "8. How would you know if the policies are working?"

    I'd compare incoming requests with calls to Employee Service and check response times, errors, breaker rejections, and available bulkhead permits. Then I'd simulate a timeout and check the HTTP response and how many calls actually reached Employee Service.

    **Follow-up:** How would you distinguish an open circuit from a downstream timeout using metrics and logs?
