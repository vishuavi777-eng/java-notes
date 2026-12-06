# Docker and CI/CD — Compact Interview Notes

[Expanded 28-question quick revision](../../quick-revision/docker-ci-cd.md) · [Full learning path](../../docker-ci-cd/index.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Pipeline diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Images, containers, and registries

An **image** packages the app, its runtime, and instructions for starting it. A **container** is an instance of that image with its own runtime settings and writable layer. A **registry** stores images so other machines can pull them. Docker's CLI asks the Docker engine to build images, run containers, and manage networks and volumes.

Containers on the same Linux host share its kernel. Namespaces give each container a separate view of things such as processes and networks. Control groups account for resources such as memory and CPU. A virtual machine usually runs a separate guest kernel.

## Dockerfile, build cache, and startup

A **Dockerfile** describes how to build an image. `FROM` chooses a base. `COPY` adds files. `RUN` executes a build step. `ENTRYPOINT` chooses the program to start, and `CMD` can supply its default arguments. Use the exec form for Java so the main process receives stop signals directly.

A **multi-stage build** can use a JDK and Maven to build the JAR, then copy only the JAR into a runtime image with a JRE. Copy the POM before copying source files to help Docker reuse the dependency step. Use `.dockerignore` to keep local files out of the build context. Run the application as a non-root user when it can do its work with those permissions. [Dockerfile reference](https://docs.docker.com/reference/dockerfile/)

## Ports, networking, and configuration

A port mapping such as `8085:8080` lets the host use port 8085 to reach the container's port 8080. `EXPOSE` documents the port. Publish it when the host needs access. On a Compose network, services use service names and container ports. The Employee API calls `redis:6379` because its own `localhost` points back to the app container.

Pass environment-specific settings into the container when it starts. In Compose, a `.env` file can supply values for substitutions in the YAML. `environment` and `env_file` pass values to the app process. Use the CI or deployment platform's secret store for credentials.

## Storage and Docker Compose

A container's writable layer goes away when you remove it. A Docker **named volume** lives separately and can survive container replacement. A **bind mount** maps a host path into the container and is useful for source files or local configuration.

Compose defines services and their dependencies together. A health check with `depends_on: condition: service_healthy` can wait for Redis to respond before Compose starts the app. The app still needs to handle Redis going down later. `docker compose stop` keeps the containers. `docker compose down` removes them and keeps named volumes by default. [Compose startup](https://docs.docker.com/compose/how-tos/startup-order/) · [Compose down](https://docs.docker.com/reference/cli/docker/compose/down/)

## Continuous integration, delivery, and deployment

**Continuous integration** means frequently merging small changes and checking them automatically. A Git push or pull request can trigger Jenkins through a webhook. The job checks out the revision, builds it, and reports test results. Teams can require passing PR checks before merge.

**Continuous delivery** keeps a verified change ready to release and can include production approval. **Continuous deployment** releases passing changes automatically. Both need a way to verify the running release and respond when a check fails.

## Maven, Jenkins, and quality gates

`mvn test` runs unit tests. `mvn package` also creates the JAR. `mvn verify` runs additional checks configured in the POM. `mvn install` puts the artifact in the local Maven repository, and `mvn deploy` publishes it to a remote Maven repository. Deploying the service is its own step. [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)

The Jenkins **controller** schedules work. An **agent** runs it in a workspace with the tools it needs. A **Jenkinsfile** puts the stages in version control. Publish the test report so a failure is easy to investigate, and archive the successful build artifact. Keep registry and deployment credentials on trusted jobs that need them.

A **quality gate** checks whether a change meets the team's release rules. JaCoCo measures which code ran in tests. SonarQube can evaluate coverage and code findings against a gate. Passing a coverage threshold still leaves the question of whether the tests checked the right behavior.

## Build once and release

Build and test the image once, then deploy the same image to staging and production with different runtime settings. A **tag** is a convenient name and can be reused. A **digest** identifies the image content. Record the tested digest with the commit and keep the previous healthy digest for rollback.

A **rolling** release replaces instances in steps. **Blue-green** runs a second environment and switches traffic to it. A **canary** sends a small share of traffic to the new version before expanding. Choose based on the downtime you can accept, resource cost, and compatibility between versions.

## Health checks and rollback

Readiness checks whether an instance can receive traffic. Liveness checks whether it needs a restart. A smoke test also checks a real request after deploy. If a release fails, inspect logs and metrics, and restore the earlier image if it still works with the current schema and configuration. Changes already made to the database or sent to other systems need their own recovery plan.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What is the difference between an image and a container?"

    The image holds the files and startup settings. A container is an instance with its own runtime settings and writable layer. Several containers can start from the same image.

    **Follow-up** — What is removed when you delete a container?

??? question "2. Why use a multi-stage Docker build for Spring Boot?"

    A Maven and JDK stage can compile, test, and package the app. The runtime stage can run the resulting JAR with a JRE. That reduces what the deployed image needs to contain.

    **Follow-up** — Why copy the POM before the Java files?

??? question "3. Why does the app fail to connect to Redis at localhost?"

    Each container has its own network view. The app's localhost reaches its own container. On the same Compose network I would use the Redis service name and container port, such as redis:6379.

    **Follow-up** — When does Redis need a published host port?

??? question "4. How can Redis keep its data if you recreate the container?"

    Mount a named volume at Redis's data path and configure Redis to write its data there. A normal Compose down keeps the volume. The application can reuse it when the stack comes back.

    **Follow-up** — What does down --volumes do?

??? question "5. How does continuous delivery differ from continuous deployment?"

    Continuous delivery keeps changes ready for release. A person can approve production promotion. With continuous deployment, a passing change reaches production automatically.

    **Follow-up** — Where would you verify the running version?

??? question "6. Why use mvn verify in Jenkins?"

    It runs compilation, unit tests, packaging, and any additional verification configured by the project. It can fail the pipeline before image creation. I would publish the test XML so the team can see which check failed.

    **Follow-up** — Where does mvn deploy send the JAR?

??? question "7. What happens when the quality gate fails?"

    The pipeline reports the failed rule and stops promotion. I would look at the failing test, coverage report, or analysis finding, fix the change, and run the same gate again.

    **Follow-up** — Why can a change have high coverage and still break behavior?

??? question "8. Why deploy the image digest produced by CI?"

    It identifies the exact image content that passed verification. Staging and production can use the same image with their own runtime settings. I would also record the previous digest for rollback.

    **Follow-up** — What can happen when the team deploys a reused tag?

??? question "9. What would you check if deployment succeeds but users see errors?"

    I would check readiness, request errors, recent logs, and a real business request. Then I'd inspect the app's runtime settings and dependencies. If the old app is compatible with the current data, I can restore its image digest.

    **Follow-up** — Why might a database migration prevent an app rollback?
