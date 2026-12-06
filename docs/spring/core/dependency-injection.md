# Dependency Injection and Autowiring

## Why constructor injection?

Dependencies become explicit and required, can be final, and a plain Java test can pass a fake collaborator. Container injects implementations rather than the class creating them.

```java
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

interface EmployeeNotifier {
    String channel();
}

@Service
@Primary
class EmailNotifier implements EmployeeNotifier {
    public String channel() { return "email"; }
}

@Service
class SmsNotifier implements EmployeeNotifier {
    public String channel() { return "sms"; }
}

@Service
class EmployeeService {
    private final EmployeeNotifier notifier;

    EmployeeService(@Qualifier("smsNotifier") EmployeeNotifier notifier) {
        this.notifier = notifier;
    }

    String channel() { return notifier.channel(); }
}
```

Expected channel: sms. A single constructor does not need @Autowired. If the qualifier is removed, the primary eligible candidate (email) is selected.

## Constructor, setter, field

| Style | Use / trade-off |
|---|---|
| Constructor | Required collaborators; explicit contract/final fields |
| Setter | Optional or reconfigurable dependency when justified |
| Field | Concise but hides required dependencies, awkward plain tests; avoid by default |

With multiple constructors, annotate the intended candidate when required. Spring applies constructor resolution rules (including primary/default constructor possibilities) rather than choosing randomly. @Autowired(required=false) and optional injection are distinct from ignoring required failures.

## Candidate resolution

Spring resolves eligible dependencies primarily by type (including generics), applies qualifiers and candidate rules. @Primary gives preference for single-valued injection if applicable; a matching qualifier narrows candidates before that selection. Parameter/field name fallback may select a matching bean name under applicable rules (constructor parameter names require metadata, generally -parameters). Modern Spring also supports @Fallback (Framework 6.2+). Do not reduce resolution to "always type then name" or a universal fixed simplified precedence.

| Need | Pattern |
|---|---|
| Specific implementation | @Qualifier |
| Default among several | @Primary |
| Optional / lazy retrieval | `Optional<T>`, `ObjectProvider<T>` |
| All implementations | `List<Interface>` / `Map<String,Interface>` (bean names as keys) |

@Order can order injected collections but does not set singleton startup order. @DependsOn expresses initialization dependency rather than normal wiring. @Resource has different by-name semantics; prefer constructor injection for required dependencies.

## Circular dependencies

If A's constructor requires B and B's constructor requires A, neither can be constructed first. Boot disallows circular references by default; enabling them does not solve constructor cycles. Redesign responsibilities, extract shared logic, or use events where suitable. @Lazy or ObjectProvider can defer lookup, but do not hide a flawed design.

## How to diagnose

- NoSuchBeanDefinitionException / UnsatisfiedDependencyException: missing type, scan, profile or conditional bean.
- NoUniqueBeanDefinitionException: multiple eligible candidates without disambiguation.
- BeanCurrentlyInCreationException: possible cycle or early initialization issue.

Inspect cause chain and context configuration. Test business service without Boot by constructing it with a fake or mock.

## Interview answer

Spring resolves managed dependencies and injects them into beans. I prefer constructor injection for required collaborators. Qualifier selects a specific candidate, Primary supplies a default, and I redesign circular dependencies rather than enabling them blindly.

## References

[Autowired](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html) · [Qualifiers](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired-qualifiers.html) · [Dependencies](https://docs.spring.io/spring-framework/reference/7.0/core/beans/dependencies/factory-collaborators.html)
