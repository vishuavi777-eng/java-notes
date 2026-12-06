# Compose and microservices

Docker Compose defines a group of services, networks, volumes and runtime configuration in a YAML file. A project name scopes its resources. Modern Compose uses the Compose Specification; the top-level version declaration is obsolete.

## Local stack

```yaml
services:
  employee:
    image: employee-delivery-lab:local
    environment:
      SPRING_DATA_REDIS_HOST: redis
    ports:
      - "127.0.0.1:8085:8080"
    depends_on:
      redis:
        condition: service_healthy
  redis:
    image: redis:8.0-alpine
    healthcheck:
      test: ["CMD", "redis-cli", "PING"]
      interval: 2s
      timeout: 1s
      retries: 15
    volumes:
      - redis-data:/data
volumes:
  redis-data:
```

Compose creates a default network. Employee calls redis:6379; host calls Employee on 8085. Health-dependent startup waits for Redis's health check, not just process creation. The application still needs timeouts and recovery after dependency failure. A health status by itself does not restart a healthy-running process under ordinary container restart policies.

## Multi-service layout

Eureka server exposes internal 8761, Employee and Task Services use their own internal ports, Gateway exposes one host port. Redis, MySQL, RabbitMQ and Kafka usually stay private unless local troubleshooting requires a bound host port. Each database/broker owns separate persistent state. Set appropriate advertised Kafka listeners for container vs host clients; compose DNS alone does not fix incorrect advertised listeners.

| Command | Effect |
|---|---|
| `docker compose config` | Resolve/validate compose model (may reveal settings; avoid logging secrets) |
| `docker compose build` | Build services with build definitions |
| `docker compose up -d` | Create/recreate and start required services |
| `docker compose ps` | Show project containers |
| `docker compose logs -f employee` | Follow service logs |
| `docker compose stop` | Stop while retaining containers |
| `docker compose down` | Remove project containers/networks; retain named volumes by default |
| `docker compose down --volumes` | Also delete project volumes; only disposable projects |

`restart` restarts existing containers; it does not necessarily apply changed image/config. Use up to reconcile changes. Use unique project names and ephemeral host ports for parallel CI smoke runs.

**Interview answer:** Compose is useful for local multi-service integration and repeatable tests. It provides service DNS and dependency order, but readiness is explicit and live failures require application resilience. For production multi-host scheduling I would use an appropriate orchestrator.

Reference: [Compose startup order](https://docs.docker.com/compose/how-tos/startup-order/).
