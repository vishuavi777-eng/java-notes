# Docker, Jenkins and CI/CD — Quick Revision

| Interview question | Speakable answer |
|---|---|
| Image vs container? | Image is read-only layers and metadata; container is an instance with runtime settings and writable layer. |
| Container vs VM? | Containers share a kernel; VMs have guest kernels. Namespaces isolate views, cgroups control resources. |
| What is PID 1? | Main process controls container lifetime and must handle shutdown signals. |
| RUN vs CMD vs ENTRYPOINT? | RUN builds; ENTRYPOINT selects executable; CMD supplies defaults. |
| Why multi-stage? | Build with Maven/JDK, run packaged JAR with smaller JRE. |
| Why COPY POM first? | Cache dependency resolution independently of frequently changing sources. |
| ARG vs ENV? | ARG is build input; ENV persists as runtime default; neither is appropriate for secrets. |
| EXPOSE vs publish? | EXPOSE documents a port; publish maps a host port to a container port. |
| Why not localhost for Redis? | Each container has its own network namespace; use service DNS and internal port. |
| Volume vs bind mount? | Docker manages named volume; bind mount uses host path. |
| Compose stop vs down? | Stop retains containers; down removes containers/network, normally keeps volumes. |
| Does depends_on guarantee health? | Only configured healthy dependencies are awaited; live failures still need handling. |
| CI vs CD? | CI validates integration; delivery keeps release ready; deployment automatically promotes qualifying changes. |
| Why use Maven verify? | Compiles, tests, packages and runs configured integration/quality checks. |
| Maven deploy vs release? | Maven deploy publishes artifacts, not running applications. |
| Maven Wrapper? | Project-pinned Maven distribution; agent needs Java and access/cache. |
| Jenkins controller vs agent? | Controller coordinates; agent executes build commands in workspace. |
| Declarative vs Scripted? | Declarative has structured pipeline syntax; Scripted uses Groovy control flow. |
| Why Jenkinsfile? | Pipeline as code, versioned and reviewed with the source. |
| Webhook vs polling? | Event-driven notification vs periodic SCM change checks. |
| How build multiple services? | Separate working dirs, paths and reports; parallelize independent services. |
| Why archive artifacts? | Retrieve exact verified JAR and trace build to commit. |
| JaCoCo vs SonarQube? | Coverage tool vs broader analysis and quality gates. |
| How secure secrets? | Scoped credential bindings in trusted jobs; never embed secrets or expose to untrusted PRs. |
| Tag vs digest? | Tag mutable; digest identifies image manifest content. |
| Rolling vs blue-green vs canary? | Gradual replacement vs environment switch vs small initial traffic share. |
| Readiness vs liveness? | Readiness controls traffic; liveness identifies restart need. |
| How roll back? | Restore previous compatible digest/config; DB and published events need separate recovery. |

## Senior-level project answer

When a developer pushes a change, Jenkins checks out the exact revision on a labeled agent, runs Maven verify and publishes JUnit reports. Passing quality gates allow Docker to build from the verified JAR. A disposable Compose smoke test checks health and an actual business operation. A trusted release pipeline publishes the image, records the digest, verifies staging, approves promotion when required and deploys the same digest. Monitoring and rollback protect the release.

[Full lessons](../docker-ci-cd/index.md) · [Hands-on lab](../docker-ci-cd/employee-delivery-lab.md)
