# Rate limiter — low-level design

Limit calls by authenticated caller/route/window, not untrusted header. Define burst and sustained policy.

| Algorithm | Behavior | Trade-off |
| --- | --- | --- |
| Fixed window | Counter per period | Boundary bursts |
| Sliding log | Track timestamps | Precise but memory grows with traffic |
| Sliding window counter | Approximate previous/current counts | Efficient approximation |
| Token bucket | Refill at rate, consume one token per request | Explicit burst capacity |
| Leaky bucket | Drain at fixed rate / queue or meter | Smooth output; bounded queue necessary |

Token bucket example: capacity 5, refill 2 tokens/sec. Five immediate requests pass, sixth denied. After 0.5 seconds one token returns. Use monotonic time for elapsed intervals, cap token count, handle time and arithmetic carefully. Synchronize refill + consume per bucket as one operation. Bound number of tracked keys; distributed replicas require shared atomic state for a global quota. A local limiter is per process.

The Java lab implements a deterministic token bucket with injected monotonic clock and synchronized check/refill; tests verify burst, refill and concurrent attempts. It is deliberately per-bucket and process-local. Distributed Redis script, gateway quota, fail-open/closed policy and retry hints depend on workload.

**Interview answer:** I choose token bucket to allow controlled bursts, atomically refill and consume, use monotonic time, and distinguish local per-instance quota from distributed global quota.
