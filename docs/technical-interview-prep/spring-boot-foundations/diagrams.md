# Spring Boot Foundations — Visual Revision

[Updated canonical lessons](../../spring/core/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md)

## From startup to a ready application

![SpringApplication.run prepares the environment and context. Scanning, configuration, and auto-configuration supply bean definitions. Spring creates beans and injects dependencies during context refresh. Boot calls startup runners and signals readiness.](../../assets/diagrams/spring-boot-startup.svg)

Follow a service through the diagram. Spring finds the service during component scanning. During context refresh, it creates the service and passes in the beans required by its constructor. If a required bean is missing, the app can fail before it is ready. [SpringApplication and startup events](https://docs.spring.io/spring-boot/reference/features/spring-application.html)

**Recall check.** Which step finds your service? Which step chooses a matching dependency? Where would you look if Boot skipped a default bean? [Deep notes on startup](deep.md#6-what-happens-when-spring-boot-starts)
