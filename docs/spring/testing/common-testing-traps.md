# Common Testing Traps

| Trap | Better choice |
|---|---|
| Full Spring context for a simple rule | Plain JUnit; mock only collaborators |
| Mock the subject under test | Exercise real subject |
| Only happy path/no assertions | Boundary/failure cases and actual values/side effects |
| Strictly verify every internal method | Verify behavior and important interactions |
| Shared mutable fixtures/order reliance | Independent tests, deliberate cleanup |
| Unused stubs / lenient everywhere | Strict stubbing and per-test setup |
| Only test ORM managed object | Flush/clear; real queries/constraints |
| Test H2 and assume MySQL equivalence | Target-engine container for DB-specific paths |
| Test JWT jwt() and assume signature validation | Actual signed bearer token with real decoder |
| Disable filters to fix failing authorization | Correct test identity/config; verify denial |
| Random-port DB writes rolled back by test | Explicit cleanup/disposable DB |
| Real network calls or sleeps | Local stub/controlled clocks/latches and bounded timeouts |
| High coverage interpreted as correctness | Assert business behavior; regression mutation exercise |

## Determinism and maintainability

Use AAA, one coherent behavior per test and clear names. Keep test data small and purposeful, fixed time via Clock, deterministic random seed where relevant. Tests can run in parallel only when state isolated; no dependence on order. Don't share mutable singleton mock state across parallel tests. Keep CI credentials and configuration separate; no destructive tests against production. Use condition-based waits for asynchronous systems; a fixed sleep doesn't guarantee readiness.

## Employee Task Testing Strategy

Unit tests for normalization/assignment, MVC slices for contract/security, JPA for queries and constraints, full context for committed create/read and rollback, containers for native SQL and external system semantics. A few end-to-end cross-service flows complement but do not replace focused tests.

## Interview Answer

I use the smallest sufficient test scope, assert outcomes and negative paths, avoid implementation coupling, and isolate state. Integration tests cover risks mocks cannot, while coverage helps locate missing cases.
