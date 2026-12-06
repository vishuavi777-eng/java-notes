# Spring Boot Foundations — Compact Interview Notes

[Updated canonical lessons](../../spring/core/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Deep preparation notes](deep.md) · [Startup diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Spring Framework and Spring Boot

Spring Framework provides features such as dependency injection, web MVC, and transaction management. Spring Boot helps you start a Spring application with common defaults and less setup. A **starter** adds the libraries for a feature. **Auto-configuration** uses those libraries, your settings, and your existing beans to decide which default beans to add. Boot also helps manage compatible dependency versions.

## IoC, beans, and the application context

**Inversion of control (IoC)** means Spring takes care of creating and connecting objects. An object that Spring manages is called a **bean**. **Dependency injection** is how Spring gives a bean the objects it needs. For example, Spring can pass an employee repository into an employee service constructor.

**BeanFactory** provides basic bean creation and lookup. **ApplicationContext** adds application features such as events, resource loading, and access to configuration. Spring Boot starts an application context for you.

## How beans are registered

Spring can find classes through **component scanning**. Use `@Component` for a general component, `@Service` for business logic, `@Repository` for data access, and `@RestController` for HTTP endpoints that write data to the response body. A `@Bean` method gives you control over how to create an object that Spring should manage, including objects from libraries you cannot annotate.

Component scanning normally starts in the package of the main application class and includes its subpackages. Put the main class above the controller, service, and repository packages. If Spring cannot find a bean, check whether its class is in a scanned package or registered another way.

## Constructor injection and multiple beans

Constructor injection shows which dependencies are required and lets the class keep them in final fields. It also lets you pass a fake dependency in a unit test. Spring can use a bean's only constructor without `@Autowired`. If there are several constructors and you want Spring to use a specific one, mark it with `@Autowired`.

When more than one bean fits the required type, use `@Qualifier` to select the right candidate at that injection point. Use `@Primary` when one matching bean should be the normal choice. If two services need each other in their constructors, Spring cannot build either first. Change the design so the dependencies go in one direction.

## Bean scopes and lifecycle

- **Singleton** is the default. Spring keeps one instance per bean definition in a container. Multiple requests can share it, so keep request-specific data out of shared service fields.
- **Prototype** creates a new instance each time Spring is asked for it. A prototype injected directly into a singleton constructor is created for that injection and kept by the singleton. Use a provider if the singleton needs a fresh instance each time it uses the bean.
- **Request** scope gives one instance per HTTP request. **Session** scope gives one instance per HTTP session.

Spring creates a bean, gives it its dependencies, and runs initialization such as `@PostConstruct`. Spring can also wrap a bean in a proxy. When the context closes, it runs registered cleanup for singleton beans, such as `@PreDestroy`.

## Spring Boot startup and auto-configuration

`@SpringBootApplication` combines three annotations. `@SpringBootConfiguration` marks the application configuration, `@ComponentScan` finds your components, and `@EnableAutoConfiguration` turns on Boot's default configuration.

`SpringApplication.run` prepares configuration, starts the context, and creates the beans required at startup. For a web application with an embedded server, Boot also starts that server. After the context starts, any application runners can do their startup work before Boot signals that the app is ready.

Auto-configuration checks conditions before adding beans. A default can apply when a required library is present or when the app has not already supplied a matching bean. If you define your own `DataSource`, the default creation can back off. If a bean you expected is missing, run with `--debug` and check the conditions report.

## Configuration and profiles

Use `application.properties` or `application.yml` for shared settings. An active profile can add environment-specific settings from a file such as `application-dev.properties`. Environment variables and other configuration sources can also supply values. If a value is wrong, check the active profile and which source supplied the final value.

Use `@Value` for an individual property. Use `@ConfigurationProperties` to group related settings in one typed Java object. Use `@Profile` to decide whether Spring should register a bean for the active profile. Supply secrets through the deployment environment or a secrets store.

## AOP and proxies

**AOP** lets Spring add behavior around method calls. A **proxy** is an object in front of the real bean. For `@Transactional`, a proxy can start the transaction, call the method, and finish the transaction afterward.

A direct call from one method to another in the same object goes straight to the target method. The proxy does not see that call. If the second method needs its own transaction behavior, call it through a separate Spring-managed service or put the transaction on the entry method if that is the correct boundary.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What does Spring Boot add to Spring Framework?"

    Spring Framework supplies the container and application features. Spring Boot starts the app, adds common defaults through auto-configuration, and helps manage dependencies through starters and compatible versions.

    **Follow-up:** What is the difference between a starter and auto-configuration?

??? question "2. How would you register a third-party client as a bean?"

    I'd create a method annotated with `@Bean` and return the configured client from it. Spring manages that returned object. Other beans can receive it through constructor injection.

    **Follow-up:** Where does component scanning start by default?

??? question "3. When do you need @Autowired on a constructor?"

    With one constructor, Spring can use it directly. With multiple constructors, I'd annotate the constructor I want Spring to use when the choice needs to be explicit.

    **Follow-up:** If two beans match a constructor parameter, how do `@Qualifier` and `@Primary` help?

??? question "4. Is a singleton service thread-safe?"

    Multiple requests can use the same singleton service. I'd keep request data in method variables and handle any shared mutable state separately. The singleton scope controls the number of instances.

    **Follow-up:** What happens when a prototype bean is injected directly into a singleton?

??? question "5. What happens when Spring Boot starts?"

    Boot reads the configuration and starts the application context. Spring registers bean definitions from scans, configuration, and auto-configuration. It creates the beans needed at startup and wires them together. A web app can also start an embedded server.

    **Follow-up:** How would you find out why an auto-configuration was skipped?

??? question "6. How do you use different settings in development and production?"

    I'd keep shared values in the main configuration file and use profiles or external settings for environment-specific values. I'd check the active profile and property priority when a value is unexpected.

    **Follow-up:** When is `@ConfigurationProperties` a better fit than several `@Value` fields?

??? question "7. Why can @Transactional behave differently on a call inside the same class?"

    With Spring's proxy-based AOP, the transaction behavior runs when the call passes through the proxy. A call inside the same object reaches the method directly. I'd choose a transaction boundary that callers reach through a Spring-managed bean.

    **Follow-up:** Could there already be a transaction active when the inner method runs?
