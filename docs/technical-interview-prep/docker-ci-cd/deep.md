# Docker and CI/CD — Deep Preparation Notes

[Full learning path](../../docker-ci-cd/index.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Pipeline diagram](diagrams.md)

This guide preserves the original topic anchors. The dedicated lessons now contain the authoritative explanations.

## 1. Images, containers, and registries

Images are runtime packages; containers are their independently configured process instances. Registries distribute image content. Namespaces and cgroups provide isolation/resource control.

[Detailed lesson](../../docker-ci-cd/containers.md)

## 2. Dockerfiles, layers, and build speed

Dockerfile instructions define build stages; context, layer caching, multi-stage builds and exec-form entrypoint determine reproducibility and shutdown behavior.

[Detailed lesson](../../docker-ci-cd/dockerfile-build.md)

## 3. Ports, service names, and configuration

Host port mapping and internal service DNS serve different clients. Use Redis service name and container port; inject configuration at runtime.

[Detailed lesson](../../docker-ci-cd/networking.md)

## 4. Volumes, Compose, and startup

Use named volumes for persistent data. Compose health-dependent startup waits for configured readiness; later outages need app resilience. See also [storage and configuration](../../docker-ci-cd/storage-config.md).

[Detailed lesson](../../docker-ci-cd/compose.md)

## 5. Continuous integration, delivery, and deployment

CI verifies small integrations. Delivery keeps a release ready; deployment automatically promotes qualifying changes. Protect branches and build exact revisions.

[Detailed lesson](../../docker-ci-cd/ci-cd-git.md)

## 6. Maven verification and artifacts

Maven verify runs configured checks, including Failsafe results when applicable. Archive the JAR and XML reports; Maven deploy is artifact publishing.

[Detailed lesson](../../docker-ci-cd/maven.md)

## 7. Jenkins controller, agents, and credentials

Controller schedules, agents run commands. Pipeline as code supports checkout, staged verification, labels and post actions. See [multi-service and webhook pipelines](../../docker-ci-cd/jenkins-multiservice.md).

[Detailed lesson](../../docker-ci-cd/jenkins.md)

## 8. Quality gates and failure feedback

Coverage plus meaningful assertions, static analysis and policy gates control promotion. Credentials are scoped to trusted jobs; inspect the first failing stage.

[Detailed lesson](../../docker-ci-cd/quality-security.md)

## 9. Build once and promote the same image

Build once, smoke-test, publish, record registry digest and promote immutable content with runtime settings.

[Detailed lesson](../../docker-ci-cd/deployment.md)

## 10. Rollout, verification, and rollback

Use readiness, business smoke checks and monitoring. Rolling, blue-green and canary require different compatibility and capacity decisions. Keep previous digest and check schema compatibility before rollback.

[Detailed lesson](../../docker-ci-cd/deployment.md)

