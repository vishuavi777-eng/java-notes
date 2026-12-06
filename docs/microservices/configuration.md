# Central configuration and safe changes

Separate application code from environment settings (database URL, timeouts, feature flags). Spring Cloud Config Server can read versioned configuration and return it to clients by application name, profile and label. Secrets belong in a secret manager or secured environment injection, not committed plaintext.

## Configuration pattern

Server: a Spring Boot app with `spring-cloud-config-server`, `@EnableConfigServer`, and a configured Git backend. Client: `spring-cloud-starter-config`, with the following configuration:

```yaml
spring:
  application:
    name: task-service
  config:
    import: "configserver:http://localhost:8888"
```

The server can serve `task-service.yml` and `task-service-prod.yml`; active profile, label and property source precedence determine effective settings. Prefix the import with `optional:` only if startup without remote config is an intentional safe behavior. Required import fails startup when configuration cannot be loaded.

## Runtime refresh

A configuration file edit does not automatically recreate all existing objects. Spring Cloud refresh mechanisms can rebind supported configuration and recreate refresh-scoped beans; protected actuator refresh endpoints or Spring Cloud Bus are optional, explicitly configured mechanisms. Immutable clients, connection pools and constructed resilience policies may need controlled rebuild or rolling restart. Never expose refresh endpoints publicly.

Use validated config properties, review changes, test per environment, roll out to a small cohort, observe error/latency metrics, then either proceed or roll back. Pin a config revision where reproducibility matters. Secure both server and client access, and avoid logging secrets.

**Interview answer:** Central configuration lets services obtain versioned environment settings without rebuilding artifacts. It does not eliminate rollout, validation or secret-management requirements.

Reference: [Spring Cloud Config client](https://docs.spring.io/spring-cloud-config/reference/client.html).
