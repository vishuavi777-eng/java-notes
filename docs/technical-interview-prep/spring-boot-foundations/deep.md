# Spring Boot Foundations — Deep Preparation

[Updated canonical lessons](../../spring/core/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Compact interview notes](compact.md) · [Startup diagram](diagrams.md)

## 1. Spring Framework and Spring Boot

Spring Framework provides the container that creates and connects objects. It also provides features such as web MVC, transaction management, and AOP. Spring Boot starts the Spring application and supplies common defaults. A starter adds a group of dependencies for a feature, such as web MVC. Boot's dependency management helps keep library versions compatible. Auto-configuration uses the dependencies and application settings to decide which beans to register. [Spring container overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html) · [Spring Boot build systems](https://docs.spring.io/spring-boot/reference/using/build-systems.html) · [Auto-configuration](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html)

## 2. IoC, beans, and dependency injection

**Inversion of control (IoC)** means the container controls the creation and assembly of objects. A **bean** is an object the container manages. A bean definition is the container's recipe for it. The definition can specify the type, scope, and how Spring should create it.

**Dependency injection (DI)** is how an object receives the other objects it needs. In an employee application, Spring can create the repository and pass it to the service constructor. In a unit test, the same constructor can accept a fake repository without starting Spring.

**BeanFactory** provides basic bean creation and lookup. **ApplicationContext** builds on that and provides features such as events, resource loading, and access to the environment. Spring Boot starts an ApplicationContext for the application. [Spring container overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html) · [BeanFactory API](https://docs.spring.io/spring-framework/reference/core/beans/beanfactory.html)

## 3. How Spring registers beans

| Way to register | When to use it |
| --- | --- |
| Component scanning | Annotate a class you own. Spring finds it inside a scanned package and registers a bean definition. |
| A `@Bean` method | Use it when you control how to create an object, such as a Java `Clock` or a third-party client. Spring manages the returned object. |
| Auto-configuration | Let Spring Boot register common infrastructure when its conditions match the application. |

`@Component` is the general annotation for a scanned bean. `@Service` marks business logic. `@Repository` marks data access and can participate in Spring's persistence exception translation. `@RestController` marks a web controller whose method results go into the HTTP response body. [Component scanning](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html) · [Using @Bean](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html) · [Controller declarations](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann.html)

By default, component scanning starts in the package of the class annotated with `@SpringBootApplication` and includes its subpackages. Put that class above the application's controller, service, and repository packages. A service in a sibling package needs an explicit scan or import. If another bean needs the missing service, startup can fail. If only a controller is missing, the app can start and return HTTP 404 for that route. [Spring Boot code layout](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html)

## 4. Constructor selection and bean selection

**Which constructor should Spring call?** If a bean has one constructor, Spring can use it without `@Autowired`. When there are several constructors, annotate the one you want Spring to use. A default or primary constructor can affect the choice when none is marked. Constructor injection makes required dependencies visible and lets you store them in final fields. Setter injection can suit optional dependencies. Field injection hides the dependency from the constructor and makes a plain unit test more awkward. [Spring @Autowired rules](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)

**Which bean should Spring pass?** Spring looks for candidates by type. With several matching beans, `@Qualifier` narrows the choice for a specific injection point, and `@Primary` marks a preferred default when one bean is needed. If Spring still cannot choose, startup can fail with a bean ambiguity error. [Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html) · [Primary beans](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html)

If two services require each other in their constructors, neither can be created first. Look for a shared responsibility to move into a third service, or move the call so that dependencies go in one direction. [Spring dependency resolution and circular dependencies](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)

## 5. Bean scopes and lifecycle

- **Singleton** is the default. Spring keeps one instance per bean definition in a container. Many requests can share it. Keep request-specific data in method variables or in a suitable request-scoped bean. Shared mutable fields need their own thread-safety design.
- **Prototype** creates a new instance when the container is asked for the bean. Injecting a prototype into a singleton constructor happens once. Use `ObjectProvider` when a singleton needs to ask Spring for a fresh instance later. Spring runs initialization for prototype beans. The owner handles cleanup.
- **Request** scope gives one instance per HTTP request. **Session** scope gives one instance per HTTP session. Web scopes require a web-aware context. A scoped proxy or provider can find the correct shorter-lived bean when a longer-lived bean uses it. [Spring bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)

For a typical singleton, Spring creates the instance, supplies its dependencies, and runs initialization callbacks such as `@PostConstruct`. Bean post-processors can add behavior around initialization and can wrap the finished object in a proxy. When the context closes, Spring runs registered cleanup callbacks such as `@PreDestroy`. [Spring lifecycle callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html) · [Spring container extension points](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html)

## 6. What happens when Spring Boot starts?

1. The main method calls `SpringApplication.run`. Boot prepares settings from files, environment variables, and command-line arguments. It chooses an application context for the application type.
2. Spring reads the application configuration. `@SpringBootApplication` combines `@SpringBootConfiguration`, `@ComponentScan`, and `@EnableAutoConfiguration`. Configuration methods and scanning supply application bean definitions. Auto-configuration supplies matching infrastructure definitions.
3. Spring refreshes the context. This creates most non-lazy singletons and connects their dependencies. For an app that uses an embedded web server, the web context also sets up that server.
4. After context refresh, Boot calls any `ApplicationRunner` and `CommandLineRunner` beans. It then signals application readiness.

[Spring Boot startup and application events](https://docs.spring.io/spring-boot/reference/features/spring-application.html) · [@SpringBootApplication](https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html) · [Embedded web servers](https://docs.spring.io/spring-boot/reference/web/servlet.html)

### How auto-configuration decides

Boot imports candidate auto-configurations. `@ConditionalOnClass` can check for a library. `@ConditionalOnProperty` can check a setting. `@ConditionalOnMissingBean` can make a default apply only when an expected bean has not already been supplied. For example, when you define your own `DataSource`, default DataSource creation can back off. Run with `--debug` to see which conditions matched. To diagnose a missing default, check the dependency, the settings, and the beans Spring registered. [Auto-configuration conditions](https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html) · [Conditions report and overrides](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html)

## 7. Properties and profiles

Keep shared defaults in `application.properties` or `application.yml`. A profile-specific file such as `application-dev.properties` can supply values for an active profile. Spring also reads external configuration sources. When several sources supply a key, the source with higher priority wins. Check both the active profile and the winning source when a value looks wrong.

Use `@Value` for an individual value and `@ConfigurationProperties` for a group of related settings with Java types. Register a configuration properties class through `@ConfigurationPropertiesScan`, `@EnableConfigurationProperties`, or another bean registration method supported by the class. `@Profile` controls whether a bean is registered. Profile-specific files supply values. Supply secrets through deployment configuration or a secrets store. [Externalized configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html) · [Spring Boot profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html)

## 8. AOP and proxies

**Aspect-oriented programming (AOP)** lets Spring apply shared behavior, such as transactions, around business method calls. Spring commonly puts a **proxy** between the caller and the bean. For a transactional method, the proxy can start a transaction, call the target method, and handle commit or rollback after the method returns or throws.

A direct call such as `this.saveEmployee()` from another method on the same instance bypasses the proxy. The annotation on `saveEmployee()` will therefore not create a transaction boundary for that call. An existing transaction can still be active. Put the transaction on the appropriate entry method or call another managed service if you need a separate boundary. Spring AOP can use an interface-based JDK proxy or a subclass-based proxy. A subclass proxy can intercept methods it can override. [Spring AOP proxying and self-invocation](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)

## Worked example — Where does the dependency come from?

Place this example in `EmployeeApplication.java` in an app with the Spring Boot starter. The runner prints a timestamp at startup. This lets you trace the beans before adding an HTTP endpoint or a database.

~~~java
package com.example.employee;

import java.time.Clock;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@SpringBootApplication
public class EmployeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }

    @Bean
    Clock employeeClock() {
        return Clock.systemUTC();
    }

    @Bean
    CommandLineRunner reportStartup(EmployeeTimestampService service) {
        return args -> System.out.println(service.now());
    }
}

@Service
class EmployeeTimestampService {
    private final Clock clock;

    EmployeeTimestampService(Clock clock) {
        this.clock = clock;
    }

    Instant now() {
        return clock.instant();
    }
}
~~~

Spring finds `EmployeeTimestampService` through component scanning and creates the `Clock` through the `@Bean` method. It passes the clock to the service's only constructor and supplies the service to the runner. After the context starts, the runner calls the service. In a plain unit test, pass `Clock.fixed(...)` to the same constructor to control the returned time.

If you add a second `Clock` bean and both remain equally eligible, Spring reports that it cannot choose one. Use a qualifier on the constructor parameter or mark a default with `@Primary`. If you remove the only `Clock` bean, Spring reports a missing dependency.

## Explain it aloud

> Spring manages my objects as beans. Boot prepares the settings and starts the context. Component scanning finds classes such as my employee service. Auto-configuration adds infrastructure that matches the app's dependencies and settings. Spring passes the required beans into the service constructor. If I get a startup error, I check which dependency Spring could not provide or choose.
