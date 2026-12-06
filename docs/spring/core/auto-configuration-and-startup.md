# Auto-configuration, Starters and Conditional Beans

## Starter vs auto-configuration

A starter is a dependency descriptor, not itself a magic bean creator. Boot manages dependency versions via its BOM/parent. Auto-configuration contributes bean definitions when conditions match. For example, webmvc starter brings MVC and embedded server dependencies; Boot detects the servlet application and configures server and MVC infrastructure if conditions match. Without web classes, those configurations normally do not apply.

## How it works internally

1. @EnableAutoConfiguration imports candidates via AutoConfigurationImportSelector.
2. Boot discovers modern auto-configuration candidates from META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports resources. Older Boot 2 descriptions of spring.factories for auto-configuration are historical (imports introduced in 2.7).
3. Conditions inspect classpath, environment, application type and bean definitions. Matching configurations register eligible factory methods and definitions.
4. Bean creation happens through the container. User beans can cause conditional defaults to back off; not every auto-configured bean can be overridden merely by defining another one.

| Annotation | Meaning |
|---|---|
| @ConditionalOnClass | Required type available |
| @ConditionalOnMissingClass | Type absent |
| @ConditionalOnBean | Matching bean already known |
| @ConditionalOnMissingBean | No matching bean so far |
| @ConditionalOnProperty | Configuration property matches |
| @ConditionalOnWebApplication | Relevant web application type |

Ordering matters for bean-based conditions; prefer them on auto-configuration classes where user definitions are processed first. Do not confuse ordering of auto-configuration registration with bean initialization order.

## Example: conditional default clock

Illustrative library configuration (not a complete library):

```java
package com.example.clock;

import java.time.Clock;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(name = "employee.clock.enabled", havingValue = "true",
    matchIfMissing = true)
public class EmployeeClockAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(Clock.class)
    Clock employeeClock() {
        return Clock.systemUTC();
    }
}
```

A reusable library registers its class in:

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
com.example.clock.EmployeeClockAutoConfiguration
```

The first line above represents the resource path; the file itself contains only the fully-qualified class name on the second line. A user-defined Clock causes the default to back off; setting employee.clock.enabled=false prevents this configuration from applying. Do not add library auto-configurations to ordinary component scanning.

## Override, exclude and diagnose

- Prefer documented properties and extension points. Declare a user bean when a documented missing-bean condition allows it.
- Exclude an unwanted auto-configuration with @SpringBootApplication(exclude=...) or spring.autoconfigure.exclude using the correct version-specific class name.
- Run with --debug (or debug=true) to inspect the condition evaluation report. Positive matches explain what applied; negative matches explain missing classes/properties/beans.
- Actuator conditions and beans endpoints can assist in authorized diagnostics; do not expose them publicly.
- Use WebMvcConfigurer for MVC customizations while retaining Boot defaults. @EnableWebMvc opts into explicit MVC configuration instead of keeping Boot's normal MVC auto-configuration.

## Interview answer

Boot's starter adds compatible dependencies. AutoConfigurationImportSelector brings in candidate definitions, conditions decide which apply, and the IoC container creates instances. Missing-bean conditions allow certain user beans to replace defaults. For an unexpected bean I inspect configuration, classpath and condition report before excluding anything.

## References

[Auto-configuration](https://docs.spring.io/spring-boot/4.1/reference/using/auto-configuration.html) · [Custom auto-configuration](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html) · [Build systems](https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html)
