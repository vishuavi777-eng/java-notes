# External Configuration, ConfigurationProperties and Profiles

## Why externalize configuration?

Keep the same compiled artifact across environments. Ports, timeouts, feature flags and endpoint URLs are deployment configuration, not hardcoded business logic. Secrets belong in approved secret stores or injected runtime configuration, not source control.

## Property sources and precedence

Boot combines defaults, configuration files, environment, system properties and other sources. Later/higher-priority sources override earlier/lower ones. Practical subset for a normal application (low to high): packaged config → external config → OS environment → Java system properties → command-line arguments. Profile-specific config generally overrides non-profile config in the same location. Tests, imports and special sources can change the overall order; consult exact reference for edge cases.

Example: application.yml sets server.port=8080, environment SERVER_PORT=8081, command line --server.port=8082. Typically final port is 8082.

```yaml
employee:
  client:
    base-url: https://example.invalid
    timeout: 2s
```

The URL is illustrative; do not call it. Use environment variables such as EMPLOYEE_CLIENT_BASEURL (relaxed binding removes hyphens) or a configuration import per deployment policy.

## @Value vs @ConfigurationProperties

@Value useful for individual values and expressions. @ConfigurationProperties binds grouped, typed data (relaxed names, durations, nested objects), supports validation and metadata. Prefer groups for application configuration.

```java
import java.net.URI;
import java.time.Duration;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "employee.client")
public record EmployeeClientProperties(
    @NotNull URI baseUrl,
    @NotNull Duration timeout
) {}
```

Register through @ConfigurationPropertiesScan on the application or @EnableConfigurationProperties(EmployeeClientProperties.class) on configuration. Record constructor binding works in current Boot; do not additionally create a scanned component with ordinary DI constructors. Add starter-validation for constraints. Validate positive timeout explicitly if required; @NotNull alone does not enforce range.

## Profiles

application.yml holds shared defaults. application-dev.yml and application-prod.yml override values for active profiles. Set spring.profiles.active externally (e.g. SPRING_PROFILES_ACTIVE=prod). @Profile controls bean registration, not just config file selection.

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
class EmployeeEnvironment {
    @Bean
    @Profile("dev")
    String employeeMode() { return "development"; }

    @Bean
    @Profile("!dev")
    String productionMode() { return "non-dev"; }
}
```

Illustrative beans only; do not inject a bare String globally in production. Profiles can be combined and default profile applies when no active profiles set. Avoid defining spring.profiles.active in a profile-specific file. Do not store production passwords in application-prod.yml.

## Interview answer

Boot resolves properties from multiple sources with documented precedence. I use typed @ConfigurationProperties with validation for related settings and @Value for simple values. Profiles control environment-specific config and bean registration. The same artifact can be deployed using external configuration and secret injection.

See [profiles](../production/profiles.md), [external config](../production/external-configuration.md).

## References

[Externalized configuration](https://docs.spring.io/spring-boot/4.1/reference/features/external-config.html) · [Profiles](https://docs.spring.io/spring-boot/4.1/reference/features/profiles.html)
