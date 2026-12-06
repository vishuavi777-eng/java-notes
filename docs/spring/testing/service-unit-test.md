# Service Unit Test

## Goal

Verify the service's business decisions in plain Java without loading Spring, Hibernate or a real repository. Use the [Employee lab](employee-testing-lab.md) to connect the examples.

```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository repository;
    EmployeeService service;

    @BeforeEach
    void setUp() { service = new EmployeeService(repository); }

    @Test
    void rejectsBlankNameWithoutSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.create("  "));
        verifyNoInteractions(repository);
    }

    @Test
    void reportsMissingEmployee() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFound.class, () -> service.find(99L));
    }
}
```

The real service calls EmployeeName.normalize before saving; that rule is tested independently and through the service. Stub persisted state accurately: if service consumes returned ID, return an entity with a fixture ID rather than claim the mock generated one.

## Scenario selection

| Behavior | Assertions and collaborators |
|---|---|
| Valid name | Normalized value, returned DTO, one save with correct fields |
| Null/blank | Specific error, no save |
| Missing employee | Domain exception, no writes |
| Repository failure | Propagates/translates according to business contract |
| Task assignment | Correct employee/status, missing task/owner, completed task rejection |

A separate service unit test for a Task aggregate can assert actual entity state change, rather than verify setters on mocks. Mock network/DB collaborators at boundary, not DTOs, lists, value types or every helper. Assert public behavior; do not test private method by reflection.

## Boundary limitation

A plain service instance has no Spring transaction or method-security proxy. @Transactional, @PreAuthorize and container validation are not exercised by this test. Test those in context with a real proxy. Unit tests also cannot verify actual query, database ID generation or constraint enforcement.

## Interview Answer

I instantiate the service with mocked collaborators, assert results and meaningful interactions, and test failure paths and no-side-effect conditions. Database queries, transaction and controller behavior need different tests.
