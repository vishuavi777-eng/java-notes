# JaCoCo, Coverage and CI

JaCoCo instruments Java bytecode (usually Java agent), measures executed instructions/lines/branches and produces reports. Coverage signals missing exercised paths, not quality of assertions. A line can execute with no useful assertion; branch coverage measures decision branches and does not count exception handling as branches.

| Metric | Meaning |
|---|---|
| Line | Lines with executed instructions |
| Branch | Executed if/switch branches |
| Instruction | JVM bytecode instructions |
| Complexity | Covered and missed cyclomatic complexity estimate |

## Maven flow

Use a pinned JaCoCo Maven plugin with prepare-agent before tests and report at verify. The [lab](employee-testing-lab.md) includes 0.8.14, compatible with Java 17.

```bash
mvn clean verify
# target/site/jacoco/index.html
# target/surefire-reports/
```

Surefire runs typical *Test classes in test phase, including the lab's integration test (name ends in Test). Failsafe is useful for separating *IT classes into integration-test/verify lifecycle and preserving teardown; configure explicitly, do not expect mvn test to run Failsafe suites. If overriding Surefire argLine, retain JaCoCo agent arguments (late evaluation) and don't disable forking if relying on instrumentation.

JaCoCo check goal can enforce coverage thresholds at verify; choose justified policy, e.g. business-package branch ratio, not an arbitrary universal percentage. CI should fail on test failures and publish reports even on failure.

## Test quality over numbers

For invalid input assert exception type, no side effect, and for API status/body. Mutation testing tools alter code to see whether assertions catch defects. A manual mutation exercise is sufficient for this lab: remove normalization/validation or ignore case, verify targeted tests fail, restore. Use coverage to guide missing behavior, not test framework getters solely to raise a number.

## Interview Answer

JaCoCo measures executed code, not correctness. I use reports to find uncovered decisions, keep meaningful assertions and run test/coverage gates in CI. Unit and integration suites may use Surefire and Failsafe respectively.

[JaCoCo Maven plugin](https://www.jacoco.org/jacoco/trunk/doc/maven.html) · [Coverage counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
