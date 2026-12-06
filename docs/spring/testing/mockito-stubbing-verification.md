# Mockito Stubbing, Matchers, Verification and ArgumentCaptor

## Stubbing

```java
when(repository.findById(7L)).thenReturn(Optional.of(employee));
when(repository.findById(99L)).thenReturn(Optional.empty());
when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
when(client.fetch()).thenThrow(new IllegalStateException("down"));
when(client.status()).thenReturn("PENDING", "DONE");
```

Sequential stubbing repeats last behavior on further calls. thenAnswer computes based on invocation; doNothing (void mock is already no-op) / doThrow for void methods; doReturn for spies or when normal stubbing invokes unwanted real behavior.

```java
doThrow(new IllegalStateException("down")).when(notifier).send(anyString());
doReturn("cached").when(spy).fetch();
```

Use checked exceptions compatible with method signature. Keep stubs relevant; MockitoExtension strict stubbing detects unused stubs/mismatches. Do not globally use lenient to silence mistakes.

## Matchers

| Matcher | Meaning |
|---|---|
| eq(value) | Equal value |
| any() | Any reference, including null |
| any(Employee.class) | Non-null compatible type |
| anyLong() / anyInt() | Primitive-safe matching |
| isNull() / nullable(Type.class) | Null / null or matching type |
| argThat(predicate) | Custom predicate |

If any argument uses a matcher, all arguments must use matchers: verify(client).send(eq(id), any(Task.class)), not send(id, any(...)). Matchers record matching behavior and return dummy values; use only inside stubbing/verification, not normal method invocations. Use primitive matcher rather than generic any for auto-unboxing.

## Verify meaningful behavior

```java
verify(repository).save(any(Employee.class)); // once by default
verify(repository, never()).deleteById(anyLong());
verify(notifier, times(2)).send(anyString());
verifyNoInteractions(notifier);
```

atLeast/atMost are applicable only when contract needs them. InOrder verifies relevant call sequence (e.g. audit after successful operation), not every internal helper. verifyNoMoreInteractions can over-constrain harmless refactors. Verification is not assertion of returned value; use both where useful.

## ArgumentCaptor

```java
ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
verify(repository).save(captor.capture());
assertEquals("Asha", captor.getValue().getName());
```

Use getAllValues for repeated calls. Captured objects are references, not immutable snapshots; mutable arguments may change later. Prefer captor for verification, matcher for reusable stubbing. @Captor creates typed captor field. Use real DTO/entity and assert business fields instead of mocking getters.

## Interview Answer

Stubbing defines collaborator behavior. Verification checks meaningful calls. Matchers generalize arguments, while ArgumentCaptor inspects the actual object passed. I avoid overspecifying calls and excessive stubs.

[Mockito API](https://javadoc.io/doc/org.mockito/mockito-core/5.23.0/org/mockito/Mockito.html) · [Captor API](https://javadoc.io/doc/org.mockito/mockito-core/5.23.0/org/mockito/ArgumentCaptor.html)
