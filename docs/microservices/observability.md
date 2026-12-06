# Observability and incident diagnosis

Logs explain individual events; metrics summarize rates, durations and saturation; traces connect operations across processes. Use all three together.

| Signal | Employee/Task example |
| --- | --- |
| Structured logs | task creation rejected, trace ID, dependency, failure category; no secrets or unnecessary PII |
| Metrics | logical task requests, physical employee calls, retry attempts, timeout count, breaker state, bulkhead saturation, rate denials |
| Traces | gateway → Task Service → Employee Service, with child spans for outbound calls |

Spring Boot Actuator exposes health and metrics endpoints when configured; Micrometer instruments measurements, Prometheus scrapes metrics and Grafana displays dashboards. Micrometer Tracing can export traces to a compatible backend such as Zipkin using configured bridges/exporters. Propagate W3C trace context over HTTP and across asynchronous boundaries; correlation IDs alone are not distributed traces.

Resilience4j core decorators do not automatically register all Spring actuator metrics. Bind core registries with resilience4j-micrometer (e.g. TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(registry).bindTo(meterRegistry)); check actual exported names and tag values in the running application. Avoid user IDs, request IDs or full URLs as metric labels.

## Prometheus queries

Examples assume the corresponding meters are exported and labels match the deployment.

```promql
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
/
sum(rate(http_server_requests_seconds_count[5m]))
```

```promql
histogram_quantile(0.95,
  sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
```

The second query requires histogram buckets to be enabled. Use recording rules or labels to separate services and routes; avoid dividing by zero on idle traffic. Track p95/p99 rather than averages alone. Alerts should reflect sustained error-rate or latency SLO impact, with context on downstream saturation.

For log aggregation, a collector such as Grafana Alloy can ship logs to Loki, queried from Grafana. Avoid indexing highly variable IDs as labels. Protect actuator and observability endpoints, configure sampling and retention, and keep secrets out of telemetry.

## Incident workflow

1. Identify affected endpoint and time range; check request rate, failures and latency.
2. Use a trace to locate slow downstream spans; check retry amplification and connection saturation.
3. Inspect breaker transitions, rejected calls and dependency health; compare recent deployment/config changes.
4. Mitigate safely (roll back, reduce traffic, disable unsafe retries), then verify SLO recovery and record corrective actions.

**Interview answer:** I measure request rate, errors, latency and resource saturation, correlate logs and traces, and monitor resilience policies so protection does not hide a downstream outage.
