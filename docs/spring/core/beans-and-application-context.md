# Beans, ApplicationContext and Bean Lifecycle

## Object vs bean vs bean definition

An ordinary Java object is not necessarily managed. A bean is an instance created or registered under container management. BeanDefinition is metadata (class/factory, dependencies, scope, lazy flag, lifecycle settings). BeanFactory provides fundamental management; ApplicationContext adds resource resolution, application events, internationalization, environment and automatic infrastructure integration.

## Ways to register beans

| Mechanism | Use |
|---|---|
| @Component | General scanned application component |
| @Service | Business service stereotype |
| @Repository | Persistence stereotype; can participate in exception translation with the appropriate processor |
| @Controller / @RestController | Web handlers |
| @Configuration + @Bean | Explicit factory, third-party classes, configuration |
| @Import | Explicitly import configuration or component |
| Auto-configuration | Infrastructure conditional on classpath/environment/beans |

```java
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

@Configuration(proxyBeanMethods = false)
class TimeConfiguration {
    @Bean
    Clock employeeClock() {
        return Clock.systemUTC();
    }
}

@Service
class EmployeeTimestampService {
    private final Clock clock;

    EmployeeTimestampService(Clock clock) {
        this.clock = clock;
    }
}
```

In a scanned application, Spring registers a Clock from the factory method, creates the service and supplies that Clock. @Bean method parameters can receive dependencies directly. With full @Configuration proxyBeanMethods=true, intercepted inter-bean calls can return managed beans; with false (or lite configuration) direct Java calls are ordinary calls, potentially making new objects. Prefer factory method parameter injection, not direct calls between bean methods.

## Bean lifecycle

![Bean lifecycle](../../assets/diagrams/spring-bean-lifecycle.svg)

Typical normal bean creation:

1. Definition registration (not instance creation).
2. Instantiation (constructor or factory).
3. Populate remaining dependencies/properties; aware callbacks when applicable.
4. BeanPostProcessor before initialization; Jakarta @PostConstruct through relevant processor.
5. InitializingBean.afterPropertiesSet, then custom init method if configured.
6. BeanPostProcessor after initialization; many AOP proxies created here.
7. Managed bean available for use.
8. On context close, destruction callbacks for managed singleton beans: @PreDestroy, DisposableBean.destroy, custom destroy method where applicable.

Special processors/proxies can alter lifecycle; a target's constructor or @PostConstruct is not an ordinary external proxied method invocation. BeanFactoryPostProcessor modifies bean metadata, BeanPostProcessor operates on instances. Avoid doing lengthy I/O inside constructors; use appropriate startup hooks and deadlines.

```java
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
class EmployeeLifecycle {
    @PostConstruct
    void initialize() {
        System.out.println("initialized");
    }

    @PreDestroy
    void cleanup() {
        System.out.println("closed");
    }
}
```

Expected lifecycle behavior in a managed singleton: init after dependency population, destroy during graceful context close. Abrupt process exit does not guarantee cleanup.

## Bean scopes

| Scope | Lifetime |
|---|---|
| singleton (default) | One object per bean definition per container |
| prototype | New instance on each container retrieval |
| request | One instance per HTTP request |
| session | One per HTTP session |
| application | One per ServletContext |
| websocket | One per WebSocket lifecycle |

Non-lazy singleton beans generally pre-instantiated on refresh; @Lazy postpones creation unless needed by an eager dependency. Spring does not manage prototype destruction after handing it to the caller. A prototype injected directly into singleton is resolved at singleton construction, not on each method call. Use `ObjectProvider<T>.getObject()` or a scoped proxy when fresh/request-scoped instance is needed.

Singleton is not the GoF singleton and not automatically thread-safe. Keep controllers/services stateless or use properly synchronized shared state. request scope does not create a global context outside web requests.

## Interview answer

BeanDefinition is the recipe; a bean is the managed instance. ApplicationContext adds infrastructure beyond BeanFactory. Spring creates, wires, initializes and may proxy beans, then destroys managed singletons at shutdown. Default singleton scope is per definition and context, not per JVM and not a thread-safety guarantee.

See [dependency injection](dependency-injection.md) and [AOP](aop-and-proxies.md).

## References

[Bean basics](https://docs.spring.io/spring-framework/reference/7.0/core/beans/basics.html) · [Scopes](https://docs.spring.io/spring-framework/reference/7.0/core/beans/factory-scopes.html) · [Lifecycle](https://docs.spring.io/spring-framework/reference/7.0/core/beans/factory-nature.html) · [Bean methods](https://docs.spring.io/spring-framework/reference/7.0/core/beans/java/bean-annotation.html)
