# Docker and CI/CD — Deep Preparation Notes

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Pipeline diagram](diagrams.md)

The extracted Docker roadmap covers containers, Docker commands, ports, storage, networking, Dockerfiles, and Compose. The CI/CD roadmap follows an Employee Service change through Maven, Jenkins, test reports, quality gates, and deployment. This chapter connects those lessons using a Spring Boot service with Redis. [Docker roadmap](https://chatgpt.com/share/6b105d49-56b4-83ee-9b94-59f0fa61cc7f) · [CI/CD roadmap](https://chatgpt.com/share/6b105d6c-1b64-83ec-96a4-101ddf18c164)

## 1. Images, containers, and registries

An **image** contains application files, a runtime, and configuration for starting the process. A **container** is a running or stopped instance of an image, with its own runtime settings and a writable layer. You can start several containers from one image. A **registry** stores and distributes images. The Docker CLI sends commands to an engine, which manages images, containers, networks, and volumes. [Docker overview](https://docs.docker.com/get-started/docker-overview/)

Containers share a kernel. On Linux, namespaces give a container separate views of resources such as processes and networks. Control groups help account for and limit resources such as memory and CPU. A virtual machine typically runs its own guest kernel. On macOS or Windows, Docker commonly runs Linux containers inside a Linux VM. The container's process still uses the VM's Linux kernel.

`docker build` creates an image. `docker run` creates and starts a new container. `docker stop` asks a container's main process to exit and can force it to stop after a grace period. `docker start` restarts an existing container. `docker rm` removes the container and its writable layer. Use `docker ps -a`, `docker logs`, and `docker inspect` to understand what a container did before recreating it.

## 2. Dockerfiles, layers, and build speed

| Instruction | What it does |
| --- | --- |
| `FROM` | Starts a stage using a base image or earlier stage. |
| `WORKDIR` | Sets the working directory for later instructions and when the container starts. |
| `COPY` | Copies files from the build context or a named build stage. |
| `RUN` | Runs a command while building the image, such as downloading Maven dependencies. |
| `ENTRYPOINT` | Sets the program that runs when the container starts. |
| `CMD` | Supplies a default command, or default arguments when an exec-form entrypoint is set. |
| `USER` | Sets the user for later build commands in the stage and for the container's process. |

The **build context** is the set of files available to the build. With `docker build .`, it starts at the current directory. Use `.dockerignore` to exclude files such as local secrets, Git history, and build output that the image does not use. In a typical Spring Boot build stage, copy `pom.xml` before copying the source files. When the POM stays the same, Docker can reuse the layer used to resolve dependencies. If the POM changes, Docker can rerun that step. The build's output should still come from the checked-out source. [Dockerfile reference](https://docs.docker.com/reference/dockerfile/) · [Build cache](https://docs.docker.com/build/cache/optimize/)

A **multi-stage build** can compile and test in a Maven stage, then copy the JAR to a smaller stage with a JRE. The [tutorial](tutorial.md#2-build-the-docker-image) also shows how CI can pass an already verified JAR to the runtime target. Use an exec-form entrypoint such as `["java", "-jar", "/app/app.jar"]` so Java directly receives the stop signal. The app also needs enough shutdown time to finish work or release connections. [Multi-stage builds](https://docs.docker.com/build/building/multi-stage/)

## 3. Ports, service names, and configuration

A port mapping is `host_port:container_port`. Mapping `127.0.0.1:8085:8080` lets the host call the app on port 8085, while the process listens on 8080 inside the container. `EXPOSE 8080` documents the container's port. Docker publishes it when you provide a mapping. Within a Compose network, apps call each other by service name and container port. The Employee API connects to `redis:6379`. The app container's `localhost` refers to itself. Redis can stay on the Compose network without a host port. [Docker port publishing](https://docs.docker.com/engine/network/port-publishing/) · [Compose networking](https://docs.docker.com/compose/how-tos/networking/)

Inject environment-specific settings at runtime, such as a service address, Spring profile, or timeout. Compose can use a `.env` file or shell values to substitute variables into `compose.yaml`. The `environment` or `env_file` settings pass values into a container. Avoid putting credentials in a Dockerfile, Git, or image build arguments. Use the deployment platform's runtime secrets, Jenkins credentials for pipeline access, and build secret mounts when an image build itself needs a secret. [Compose variables](https://docs.docker.com/compose/how-tos/environment-variables/variable-interpolation/) · [Docker build secrets](https://docs.docker.com/build/building/secrets/)

## 4. Volumes, Compose, and startup

| Storage | Where it lives | Good fit |
| --- | --- | --- |
| Container writable layer | On the container; removed with it | Temporary files |
| Named volume | Managed separately by Docker | Persistent Redis or database data on that host |
| Bind mount | A path from the host | Source code or a host configuration file |

Compose describes services, networks, and volumes together. A named volume can survive replacing a container. A backup plan is still needed when the data must survive host failure. `docker compose stop` leaves containers in place. `docker compose down` removes service containers and the default network, and keeps named volumes by default. `docker compose down --volumes` also deletes the project's declared named volumes. [Docker volumes](https://docs.docker.com/engine/storage/volumes/) · [Compose down](https://docs.docker.com/reference/cli/docker/compose/down/)

A started process can still be warming up. A Compose dependency with `condition: service_healthy` waits for the dependency's configured health check to pass before creating the dependent service. The app also needs error handling for outages after startup. For a reachable app that cannot perform its work, check the actual dependency address, whether it resolves, whether the port accepts connections, and whether credentials and settings match. [Compose startup order](https://docs.docker.com/compose/how-tos/startup-order/)

## 5. Continuous integration, delivery, and deployment

**Continuous integration** means frequently integrating small changes and running automatic verification. A PR check can protect the main branch by requiring a successful build and tests before merge. A Git webhook can notify Jenkins about pushes or pull requests so the correct job starts. The job should build the revision that triggered it. Each pipeline result should be traceable to that revision.

**Continuous delivery** keeps successful changes ready to deploy. A production approval can be part of the flow. **Continuous deployment** automatically releases every change that passes the required pipeline checks. Tests, approvals, and release checks should match the impact of the change. A branch-based pipeline can run tests on PRs and let a protected branch publish or deploy. Short-lived branches reduce the amount of work that needs to be merged at once. [Jenkins branches and pull requests](https://www.jenkins.io/doc/book/pipeline/multibranch/)

## 6. Maven verification and artifacts

Maven runs earlier phases of the same lifecycle up to the requested phase. `mvn test` compiles and runs unit tests. `mvn package` also produces an artifact. `mvn verify` runs configured checks such as integration tests and coverage rules. `mvn install` copies the artifact to the local Maven repository. `mvn deploy` publishes it to a remote Maven repository. Deploying the running service is a separate pipeline operation. `clean` removes earlier build output, and `-B` is useful for non-interactive execution. [Maven build lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)

**Surefire** runs unit tests and writes test XML. **Failsafe** can run integration tests and verify their results when configured in the POM. Run `verify` for that setup so verification and any post-integration-test cleanup phases can run. Preserve test reports and the build log even when a test fails. Archive the successful JAR with its build or publish it to an artifact repository. Control the JDK, Maven and plugin versions so the agent and developer machines can reproduce failures.

## 7. Jenkins controller, agents, and credentials

The **controller** stores job configuration, queues work, and coordinates builds. An **agent** checks out the source in a workspace and runs the steps. Labels let a pipeline request an agent with the right tools. A **Jenkinsfile** puts the pipeline definition in version control, so the build steps are reviewed with the source. Declarative Pipeline groups work into stages and steps. Use `post` to collect reports or clean up when earlier stages fail. [Jenkins agents](https://www.jenkins.io/doc/book/using/using-agents/) · [Jenkinsfile](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/)

Use the credentials store for registry or deployment credentials and bind them only in the steps that need them. Keep publishing and deployment credentials away from jobs that run untrusted pull request code. An agent with Docker engine access is a privileged execution environment. Give that access to trusted jobs. Keep workspaces and deployment targets separate when builds run concurrently. [Jenkins credentials binding](https://www.jenkins.io/doc/pipeline/steps/credentials-binding/) · [Jenkins controller isolation](https://www.jenkins.io/doc/book/security/controller-isolation/)

## 8. Quality gates and failure feedback

A **quality gate** is a release condition backed by measurements or checks. Failing unit tests can stop image creation. **JaCoCo** measures code coverage during tests. A coverage report shows which lines or branches ran. A threshold configured in the build can make `verify` fail. **SonarQube** can analyze findings and apply a gate using rules such as coverage on new code. Coverage measures execution, while assertions verify behavior. A change can reach many lines without testing the important outcome. [JaCoCo check goal](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html) · [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates)

If a pipeline is red, identify its first real failure. A compile error points to the source or dependencies. A test error points to an assertion or test setup. An image build error can come from the context, base image, or a missing JAR. A smoke test failure needs runtime evidence. Read the container exit status, logs, and health result, then check network names, ports, and credentials. The [lab](tutorial.md#3-start-the-app-and-redis-with-compose) shows an app that starts but reports failure when Redis is unavailable.

## 9. Build once and promote the same image

A **tag** is a name for an image that can be reassigned. Use a commit or release ID for a traceable tag. A **digest** identifies image content. Publish the image verified by CI, store its digest with the build and commit, and deploy the same digest to each environment. Supply staging and production settings when the container runs. Rebuilding for each environment can change the bits because base images or dependencies changed between builds. [Docker image digests](https://docs.docker.com/dhi/core-concepts/digests/)

Pipeline stages can therefore be checkout, test and package, build image, smoke test, push, deploy to staging, approve if required, and promote. Build caches can make verification faster. The release artifact needs a stable identity that can be retrieved even if the original agent and its cache disappear.

## 10. Rollout, verification, and rollback

| Strategy | How traffic changes | Main decision |
| --- | --- | --- |
| Recreate | Stop the old deployment, then start the new one. | Can users tolerate the interruption? |
| Rolling | Replace instances in groups. Old and new versions can run together. | Can both versions use the same data and API contracts? |
| Blue-green | Run a second environment and switch traffic to it. | Can you afford both environments, and can they share the data safely? |
| Canary | Start with a small share of traffic, compare results, then expand. | Which signals tell you to stop or roll back? |

A **startup** check gives a slow app time to initialize. **Readiness** controls whether an instance should receive traffic. **Liveness** tells an orchestrator whether it should restart the process. For example, a temporary dependency outage can cause readiness or the site's smoke check to fail. Restarting every app instance during that outage may make recovery slower. Choose the health checks for the deployment platform. After release, check status, a real business request, latency, error rate, and logs. [Kubernetes probes](https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/) · [Spring Boot health](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html)

Keep the last healthy image digest and configuration so the deployment tool can restore them. A code rollback does not reverse database migrations or messages already published. For a schema change, one approach is **expand and contract**. First add the new schema alongside the old one, migrate traffic and data, then remove the old shape once nothing needs it. During the overlap, both app versions can use the database. After a failed release, decide whether a compatible rollback or a forward fix restores service safely.

For an interview, walk through one commit, the artifact it creates, the checks that allow promotion, and the evidence you use to decide whether to keep the release. [Practice questions](compact.md#practice-questions)
