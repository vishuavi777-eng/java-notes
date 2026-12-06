# Ports, networking and DNS

Each container normally has its own network namespace. Its localhost is the container itself, not the host, Redis or Eureka.

![Host port and container network](../assets/diagrams/docker-network-path.svg)

## Ports

`-p 127.0.0.1:8085:8080` maps a host-loopback port to container port 8080. A process must listen on an appropriate interface (commonly 0.0.0.0 inside the container). `EXPOSE 8080` is metadata; it does not publish ports or change the listening address. Omitting the host IP commonly exposes the port on host interfaces, so restrict it for dev labs.

Containers on a user-defined bridge can resolve peers by name/alias via Docker DNS; the default bridge does not provide the same automatic name-based discovery. Compose creates a user-defined network by default.

```sh
docker network create employee-lab-net
docker run -d --name lab-redis --network employee-lab-net redis:8.0-alpine
docker run --rm --network employee-lab-net redis:8.0-alpine redis-cli -h lab-redis ping
docker stop lab-redis
docker rm lab-redis
docker network rm employee-lab-net
```

Expect PONG. Redis has no host-published port. Employee Service inside that network should use `lab-redis:6379`, not localhost.

## Network drivers and discovery

| Driver | Use |
|---|---|
| Bridge | Local isolated network; name-based discovery on user-defined bridges |
| Host | Shares host network on supported platforms/configurations; reduced isolation |
| None | No normal external networking |
| Overlay | Multi-node networking in supported orchestrated setups |

`docker network inspect` reveals participants; `docker network connect` can attach a running container to another network. Network aliases are scoped to networks. On Docker Desktop, `host.docker.internal` is a host-access name; Linux Engine can support explicit host-gateway mapping, and Colima behavior varies by configuration. Verify rather than hardcode host IPs. Prefer containerizing dependencies together.

## Microservice configuration

Compose service names are DNS, not automatically Eureka service IDs. If Eureka is used, its URL from a container might be `http://discovery:8761/eureka/`; clients must register an address reachable from peers. Gateway uses the routed service's internal port. Configure Spring profiles for Docker rather than replacing every address in code.

Debug from inside the relevant network: resolve service name, check port, inspect logs. A successful host curl does not prove container-to-container connectivity.

Reference: [Compose networking](https://docs.docker.com/compose/how-tos/networking/) and [port publishing](https://docs.docker.com/engine/network/port-publishing/).
