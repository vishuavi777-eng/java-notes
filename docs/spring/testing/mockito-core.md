# Mockito, Mocks, Stubs and Spies

Mockito replaces collaborators when a test should exercise one class without a database, network or full Spring context. It is not a replacement for integration testing.

| Double | Meaning |
|---|---|
| Dummy | Fills parameter, not used |
| Stub | Returns predetermined results |
| Fake | Working simplified implementation, e.g. in-memory store |
| Mock | Programmable double with interaction verification |
| Spy | Partial double, calls real methods by default |

A Mockito mock can act as both stub and mock. Unstubbed methods return defaults (zero, null or empty values depending on return type and default answer), not a real database result.

## Initialization and dependency injection

```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository repository;
    EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(repository);
    }
}
```

Or use explicit mock(EmployeeRepository.class) with constructor injection. @InjectMocks can instantiate subject and inject available mocks using constructor, setter or field strategy; it is not a DI container and unresolved parameters may be null. Explicit constructor injection makes required dependencies visible. Do not mock the class under test. MockitoExtension from mockito-junit-jupiter initializes annotations and applies strictness; if using MockitoAnnotations.openMocks manually, close AutoCloseable afterwards.

## Mock vs spy

```java
List<String> mockList = mock(List.class);
when(mockList.size()).thenReturn(5);

List<String> spyList = spy(new ArrayList<>());
spyList.add("Asha"); // real behavior
doReturn(5).when(spyList).size();
```

Calling when(spy.get(0)) actually invokes get at stubbing time and can throw if empty. Use doReturn(...).when(spy)... for this case. Spy may copy the supplied instance's state; interact with the spy rather than assuming subsequent changes to original object are reflected. Prefer real small value objects to spies; legacy seams only when necessary.

## Mockito vs Spring bean overrides

| Annotation | Scope |
|---|---|
| @Mock | Plain Mockito field, not application bean |
| @InjectMocks | Mockito constructs/injects subject |
| @Spy | Mockito partial double |
| @MockitoBean | Spring TestContext replaces or creates singleton mock bean |
| @MockitoSpyBean | Wrap existing singleton bean in spy |

Boot 4 uses Spring Framework annotations in org.springframework.test.context.bean.override.mockito. Old @MockBean and @SpyBean belong to older Boot versions. Override only necessary collaborators; use enforceOverride=true if a missing existing bean should fail. Qualify when multiple candidates exist; bean overrides influence context-cache keys.

## Interview Answer

I use mocks for collaborators and test the real service. Stubbing controls return values; verification checks interactions. Spies invoke real methods unless stubbed, so I use them sparingly. MockitoBean is for Spring context tests, not ordinary unit tests.

[Mockito 5.23 API](https://javadoc.io/doc/org.mockito/mockito-core/5.23.0/org/mockito/Mockito.html) · [Spring bean overrides](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-mockitobean.html)
