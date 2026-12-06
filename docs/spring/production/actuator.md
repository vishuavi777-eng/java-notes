# Spring Boot Actuator

## Definition

Spring Boot Actuator provides production-ready endpoints to monitor and manage an application.

## Why It Matters

Production systems need health checks, metrics, and visibility. Actuator helps teams know whether the app is running correctly.

## Core Example

```text
/actuator/health
```

## Common Traps

- Exposing sensitive actuator endpoints publicly.
- Not enabling health checks.
- Ignoring metrics.
- Exposing environment details without security.
- Thinking Actuator replaces logging or monitoring.

## Interview Answer

Spring Boot Actuator provides endpoints like health, metrics, info, loggers, and environment details. In production, health endpoints are useful for deployment and monitoring tools. Sensitive endpoints should be secured and not exposed publicly.

## Quick Revision

- Actuator gives production endpoints.
- `/actuator/health` shows health status.
- `/actuator/metrics` gives metrics.
- Secure sensitive endpoints.
- Useful for monitoring and deployment checks.

## Deep Dive

### Common Endpoints

| Endpoint | Use |
| --- | --- |
| `/actuator/health` | Application health |
| `/actuator/info` | Application information |
| `/actuator/metrics` | Runtime metrics |
| `/actuator/loggers` | Logger levels |
| `/actuator/env` | Environment details |

### Example Configuration

```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when_authorized
```

### Employee Task Project Connection

Health checks can tell whether the Employee Task API is running and whether important dependencies like database are available.

### Health, readiness and liveness

Add spring-boot-starter-actuator. Endpoint access, web exposure and authentication are distinct controls: exposure does not grant or secure access. Health is exposed over web by default in a standard Boot configuration; inspect version and custom security config before assuming more. Use a narrow exposure list, protect sensitive management endpoints, and restrict network access. Avoid exposing env, configprops, heapdump and loggers to untrusted clients.

For an orchestrated deployment, readiness determines whether traffic should be sent to the instance; liveness detects when the process needs restarting. Do not put shared downstream failures into liveness checks or you may trigger restart storms. Readiness membership is a deliberate design choice. Boot can expose liveness/readiness health groups; outside Kubernetes explicitly enable probes when needed.

```properties
management.endpoint.health.probes.enabled=true
management.endpoints.web.exposure.include=health
```

The health group paths are /actuator/health/liveness and /actuator/health/readiness when enabled. Micrometer metrics and observations complement logging/tracing; Actuator is not a monitoring backend. Use an authorized scrape/telemetry configuration and measure request latency, error rates, pool saturation and dependency health.

See [auto-configuration](../core/auto-configuration-and-startup.md) and [official Boot endpoints](https://docs.spring.io/spring-boot/4.1/reference/actuator/endpoints.html).

### Common Interview Questions

- What is Actuator?
- What is `/actuator/health`?
- Which Actuator endpoints should be exposed?
- Why should some Actuator endpoints be secured?

