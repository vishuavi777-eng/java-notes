# Discovery, load balancing and API gateway

Discovery maps a logical service name to available instances. Client-side load balancing selects an instance from that list. An API gateway provides an entry point and routes requests, often handling cross-cutting concerns such as authentication, CORS and public quotas.

![Discovery and gateway flow](../assets/diagrams/microservices-routing.svg)

1. Employee and Task register their network endpoints with Eureka and renew leases.
2. A discovery client obtains/caches the registry. Spring Cloud LoadBalancer chooses an eligible instance.
3. Gateway routes public task traffic to Task Service. Task Service calls Employee directly through its discovered name, rather than bouncing through the public gateway.
4. Registries and health signals are not instant; a stale entry can still fail. Timeouts and resilience remain necessary.

Gateway is not a place for business transactions. Prefer stateless gateway replicas, protect direct service access, and avoid forwarding untrusted identity headers. Kubernetes DNS/services are another discovery/load balancing approach; do not add Eureka just because the application uses microservices.

## Spring Cloud 2025.1 example

Gateway WebFlux uses the server WebFlux starter and route namespace:

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: tasks
              uri: lb://task-service
              predicates:
                - Path=/tasks,/tasks/**
```

Use `spring-cloud-starter-netflix-eureka-client` and `spring-cloud-starter-loadbalancer` on discovery clients; a registry uses the Eureka server starter and `@EnableEurekaServer`. Configure `eureka.client.service-url.defaultZone` to the registry URL. In Feign, remove any hard-coded URL when using discovery.

**Common mistake:** expecting discovery to replace health checks or circuit breakers; a reachable instance can still return slow or failing responses.

**Interview answer:** Discovery answers where instances are; load balancing chooses one; gateway decides how external traffic enters. These responsibilities are distinct.

References: [Spring Cloud Netflix](https://docs.spring.io/spring-cloud-netflix/reference/spring-cloud-netflix.html), [Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/reference/).
