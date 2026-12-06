# Maven build and test lifecycle

Maven is a build tool with lifecycles, phases, goals and dependency resolution. The POM describes dependencies, plugins and build configuration. A phase runs its preceding phases within the same lifecycle; plugin goals perform the actual work.

| Phase | What it does |
|---|---|
| validate | Check project configuration |
| compile | Compile main classes |
| test | Compile/run configured unit tests |
| package | Produce artifact, e.g. Spring Boot executable JAR |
| integration-test | Run configured integration tests |
| verify | Check integration results and configured quality rules |
| install | Put artifact into local Maven repository |
| deploy | Publish Maven artifact to remote repository |

`mvn clean verify` first executes the separate clean lifecycle and then default phases through verify. Maven deploy does not mean deploying a running application. Surefire runs tests and emits XML under target/surefire-reports. Failsafe, when configured, runs integration tests and verifies outcomes, allowing post-integration-test cleanup; invoke verify, not just integration-test.

## Wrapper and agent PATH

From each service root use `./mvnw -B clean verify` when a wrapper is checked in. It obtains the configured Maven distribution if needed; Java and network/cache still must be available. Commit wrapper scripts and .mvn/wrapper configuration; review distribution URLs/checksums. On Unix commit the executable bit (or use `sh mvnw` when supported). Windows has mvnw.cmd.

```sh
java -version
./mvnw -v
./mvnw -B clean verify
```

If no wrapper exists, use configured Maven on PATH and `mvn -v`. An interactive terminal may load profile scripts that a Jenkins shell does not. Check actual agent PATH/JAVA_HOME, not controller's environment. Jenkins installations can expose named JDK/Maven tools; those names must match configured installations.

## Multi-module vs separate repositories

A Maven reactor builds modules from a parent POM and respects dependency order. Independent services with individual POMs can build in parallel if no shared-output writes or dependency ordering is required. Use `-pl module -am` in a reactor to build selected module and required dependencies. Cache Maven dependencies with isolated or controlled caches, never treat cached target output as a verified artifact.

Use Boot parent 4.1.0 with Java 17 for the lab; Spring Boot 4.1 requires Java 17 or later. Jenkins controller and agent remoting Java requirements may differ; the build JDK can be independently configured.

**Interview answer:** I run clean verify in CI because it compiles, tests, packages and runs configured verification. I use Maven Wrapper for a reproducible version and archive test reports and the exact successful JAR.

References: [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html), [Maven Wrapper](https://maven.apache.org/wrapper/), [Spring Boot 4.1 tutorial](https://docs.spring.io/spring-boot/4.1/tutorial/first-application/index.html).
