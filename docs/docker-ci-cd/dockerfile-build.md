# Dockerfile, BuildKit and images

A Dockerfile is a declarative build recipe. Build context is the set of available files; `COPY` cannot freely read outside it. BuildKit builds a dependency graph and reuses eligible cached steps.

| Instruction | Role |
|---|---|
| FROM | Base or named stage |
| WORKDIR | Current working directory |
| COPY | Files from context or another stage |
| RUN | Execute command during build |
| ARG | Build-time variable |
| ENV | Image/runtime environment defaults |
| EXPOSE | Document listening port |
| USER | User for subsequent instructions and runtime |
| ENTRYPOINT | Default executable |
| CMD | Default command or entrypoint arguments |

```dockerfile
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src/ src/
RUN mvn -B verify

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /src/target/employee-delivery-lab.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

This illustrative build assumes the project's finalName matches the JAR. Build stage needs Maven/JDK; runtime needs only the JRE and app. The lab also provides a target that copies a separately verified JAR so CI does not rebuild it. Base image tags here are examples; verify availability and pin approved digests for release.

## Layers and cache

Filesystem-changing instructions produce layers; configuration instructions may only affect image metadata. Copy POM before source files to preserve dependency cache when code changes. `dependency:go-offline` helps warm dependencies but may not guarantee every plugin's runtime needs are cached. Exclude `.git`, local secrets and irrelevant build outputs with `.dockerignore`. A build may still need an explicitly included verified JAR.

Exec-form ENTRYPOINT allows Java to receive stop signals directly. Shell form may introduce a shell as PID 1; signal forwarding is then dependent on the shell/script. CMD can supply default arguments that are overridden at run time. RUN is build-time, not startup.

## Build and publish

```sh
docker buildx build --load -t employee-delivery-lab:local .
docker image inspect employee-delivery-lab:local
```

Cross-platform builds select architecture-specific bases; image indexes can refer to multiple manifests. `--load` is commonly used for a local single-platform image, while `--push` publishes output to a registry. For production use non-root, minimize writable paths/capabilities, scan dependencies and images, generate SBOM/provenance, and pin/review base digests as part of a patch process.

**Interview answer:** A multi-stage build separates compilation and runtime. BuildKit caches independent steps, so I copy dependency descriptors before changing source, exclude unnecessary context, and run the verified artifact in a minimal non-root runtime.

References: [Dockerfile](https://docs.docker.com/reference/dockerfile/), [multi-stage builds](https://docs.docker.com/build/building/multi-stage/), [cache optimization](https://docs.docker.com/build/cache/optimize/).
