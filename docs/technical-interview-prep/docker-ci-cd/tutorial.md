# Docker and CI/CD — Hands-on Tutorial

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Pipeline diagram](diagrams.md)

Build a small Spring Boot service that counts views of an employee profile in Redis. Use Maven to test and package it, Docker to build its image, Compose to run it with Redis, and Jenkins to run the same checks after checkout. The pipeline deploys to a temporary Compose project on its agent so you can practice without a registry or a remote server.

The Docker roadmap supplies the image and Compose workflow. The CI/CD roadmap supplies the Maven stages, Jenkins test reports, deployment check, and rollback discussion. [Docker roadmap](https://chatgpt.com/share/6b105d49-56b4-83ee-9b94-59f0fa61cc7f) · [CI/CD roadmap](https://chatgpt.com/share/6b105d6c-1b64-83ec-96a4-101ddf18c164)

## 1. Create the application and a test

Use Java 17, Maven, Python 3, curl and Docker Engine or Docker Desktop with Buildx and Compose. Check them with `docker info`, `docker buildx version`, and `docker compose version`. The complete lab is checked in at `examples/employee-delivery-lab`; start there.

### `pom.xml`

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/>
    </parent>
    <groupId>com.vishwambhar.microservices</groupId>
    <artifactId>employee-delivery-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <finalName>employee-delivery-lab</finalName>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
~~~

### `src/main/java/example/delivery/EmployeeDeliveryApplication.java`

The checked-in example now uses the package com.vishwambhar.microservices.employee_service.

~~~java
package com.vishwambhar.microservices.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class EmployeeDeliveryApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeDeliveryApplication.class, args);
    }
}

@RestController
class EmployeeViewsController {
    private final StringRedisTemplate redis;

    EmployeeViewsController(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @PostMapping("/employees/{id}/views")
    ViewCount addView(@PathVariable("id") long id) {
        long views = redis.opsForValue().increment("employee-delivery-lab:views:" + id);
        return new ViewCount(id, views);
    }

    record ViewCount(long employeeId, long views) {}
}
~~~

### `src/test/java/example/delivery/EmployeeViewsControllerTest.java`

Use the matching com.vishwambhar.microservices.employee_service test directory.

~~~java
package com.vishwambhar.microservices.employee_service;

import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmployeeViewsControllerTest {
    @Test
    void returnsTheUpdatedViewCount() throws Exception {
        var redis = mock(StringRedisTemplate.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.opsForValue().increment("employee-delivery-lab:views:42")).thenReturn(3L);

        var mvc = MockMvcBuilders.standaloneSetup(new EmployeeViewsController(redis)).build();
        mvc.perform(post("/employees/42/views"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(42))
                .andExpect(jsonPath("$.views").value(3));
    }
}
~~~

~~~bash
mvn -B clean verify
~~~

Expect one passing test and `target/employee-delivery-lab.jar`. Surefire writes the XML report under `target/surefire-reports/`. This test uses a mock for Redis. The Compose smoke test will make a real HTTP request and a real Redis write. [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) · [Spring testing](../spring-testing/deep.md)

## 2. Build the Docker image

### `.dockerignore`

~~~text
.git
.env
target/*
!target/employee-delivery-lab.jar
.env.*
**/*.pem
**/*.key
ci/
Jenkinsfile
README.md
~~~

### `Dockerfile`

~~~dockerfile
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src/ ./src/
RUN mvn -B verify

FROM eclipse-temurin:17-jre-jammy AS runtime-base
WORKDIR /app
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM runtime-base AS from-source
COPY --from=build /src/target/employee-delivery-lab.jar /app/app.jar

FROM runtime-base AS runtime
COPY target/employee-delivery-lab.jar /app/app.jar
~~~

~~~bash
docker buildx build --load --target runtime --tag employee-delivery-lab:local .
~~~

This target copies the JAR that Maven already tested and packaged. With BuildKit, Docker skips the independent `build` stage for this target. `--target from-source` runs Maven inside a build stage and copies its JAR into the same runtime base. Both runtime targets use a JRE and a non-root user. Exec-form `ENTRYPOINT` starts Java directly so it receives the container's stop signal. `EXPOSE` documents the app port. Compose will publish it to the host. [Multi-stage builds](https://docs.docker.com/build/building/multi-stage/) · [Dockerfile reference](https://docs.docker.com/reference/dockerfile/)

## 3. Start the app and Redis with Compose

### `compose.yaml`

~~~yaml
services:
  app:
    image: "${APP_IMAGE:-employee-delivery-lab:local}"
    pull_policy: never
    environment:
      SERVER_SHUTDOWN: graceful
      SPRING_DATA_REDIS_HOST: redis
      SPRING_DATA_REDIS_CONNECT_TIMEOUT: 2s
      SPRING_DATA_REDIS_TIMEOUT: 2s
    ports:
      - "127.0.0.1:${APP_PORT:-8085}:8080"
    depends_on:
      redis:
        condition: service_healthy

  redis:
    image: redis:8.0-alpine
    command: ["redis-server", "--appendonly", "yes"]
    healthcheck:
      test: ["CMD", "redis-cli", "PING"]
      interval: 2s
      timeout: 1s
      retries: 10
    volumes:
      - redis-data:/data

volumes:
  redis-data:
~~~

~~~bash
docker compose config --quiet
docker compose up -d
docker compose ps
docker compose logs --tail=50 app
curl -fsS http://127.0.0.1:8085/actuator/health
curl -fsS -X POST http://127.0.0.1:8085/employees/42/views
~~~

Wait for Spring Boot to start before making the requests. The health response should include `"status":"UP"`. The first view in a fresh lab project returns `{"employeeId":42,"views":1}`. Inside the Compose network, Spring resolves `redis` to the Redis service. `127.0.0.1` inside the app container points back to the app container. The host uses port 8085, while Spring still listens on 8080 inside the container. [Compose networking](https://docs.docker.com/compose/how-tos/networking/) · [Actuator endpoints](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html)

Run `docker compose stop redis` and query `/actuator/health` again with `curl -i`. Expect a down status and HTTP 503 while Redis is unavailable. Start Redis with `docker compose up -d redis`. Wait for the health endpoint to recover, then repeat the POST. The counter should move from 1 to 2. To practice persistence across container recreation, run `docker compose down`, start the stack again, and expect the next view to return 3. The named volume survives `down`. Redis stores its append-only files there. Run `docker compose down` when finished with this manual stack. [Compose startup order](https://docs.docker.com/compose/how-tos/startup-order/) · [Docker volumes](https://docs.docker.com/engine/storage/volumes/)

## 4. Automate a smoke test

A **smoke test** checks enough of the running system to detect a broken deployment. Here it waits for the app and Redis, then calls the profile-view endpoint. Save this as `ci/smoke.sh` and run it with `sh`. It creates a fresh Compose project with a free published port. It prints logs on failure and removes the temporary resources for that project.

~~~sh
#!/bin/sh
# Run from the example directory with a locally built APP_IMAGE.
set -eu
: "${APP_IMAGE:?Set APP_IMAGE to the tested local image}"
export APP_IMAGE
run_dir=$(mktemp -d)
run_id=$(basename "$run_dir" | tr '[:upper:]' '[:lower:]' | tr -cd 'a-z0-9')
export COMPOSE_PROJECT_NAME="employee-smoke-$run_id"
export APP_PORT=0

finish() {
    status=$?
    trap - EXIT
    if [ "$status" -ne 0 ]; then
        docker compose ps -a || true
        docker compose logs --no-color || true
    fi
    docker compose down --volumes || status=1
    rmdir "$run_dir" || status=1
    exit "$status"
}
trap finish EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

docker compose config --quiet
docker compose up -d --no-build
address=$(docker compose port app 8080)
case "$address" in
    127.0.0.1:*) ;;
    *) echo "Unexpected published address: $address" >&2; exit 1 ;;
esac
base_url="http://$address"
attempt=0
until curl -fsS --max-time 3 "$base_url/actuator/health" >/dev/null 2>&1; do
    attempt=$((attempt + 1))
    if [ "$attempt" -ge 30 ]; then
        echo "App did not become healthy at $base_url" >&2
        exit 1
    fi
    sleep 1
done

body=$(curl -fsS --max-time 5 -X POST "$base_url/employees/42/views")
printf '%s\n' "$body" | python3 -c 'import json,sys; x=json.load(sys.stdin); assert x == {"employeeId":42,"views":1}, x'
body2=$(curl -fsS --max-time 5 -X POST "$base_url/employees/42/views")
printf '%s\n' "$body2" | python3 -c 'import json,sys; x=json.load(sys.stdin); assert x == {"employeeId":42,"views":2}, x'
printf 'Smoke test passed: %s; %s\n' "$body" "$body2"
~~~

~~~bash
APP_IMAGE=employee-delivery-lab:local sh ci/smoke.sh
~~~

Expect two validated responses, with views 1 and 2. The temporary Redis volume starts empty. The script deletes that volume in cleanup, leaving the manual stack's volume separate.

## 5. Put the same steps in Jenkins

Use a **Pipeline script from SCM** job that checks out this lab repository. The controller needs Pipeline, Git, and JUnit support. Set up a trusted agent with the label `docker-java17` and Java 17 build JDK, Maven, Git, Docker with Buildx and Compose, Python 3 and curl on its path. The agent runs the shell commands and has access to its Docker engine. [Using a Jenkinsfile](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/)

### `Jenkinsfile`

~~~groovy
pipeline {
    // Trusted disposable agent only. Never grant Docker access to untrusted PR code.
    agent { label 'docker-java17' }
    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        skipStagesAfterUnstable()
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }
    environment {
        LAB_DIR = 'examples/employee-delivery-lab'
    }
    stages {
        stage('Checkout') {
            steps {
                // Dedicated workspace: remove stale test results before checkout.
                deleteDir()
                script {
                    def revision = checkout scm
                    env.APP_IMAGE = "employee-delivery-lab:${revision.GIT_COMMIT}-${env.BUILD_NUMBER}"
                }
            }
        }
        stage('Verify and package') {
            steps {
                dir(env.LAB_DIR) {
                    sh '''
                        set -eu
                        java -version
                        if [ -f mvnw ]; then
                            ./mvnw -B clean verify
                        else
                            mvn -B clean verify
                        fi
                        test -s target/employee-delivery-lab.jar
                        ls target/surefire-reports/TEST-*.xml >/dev/null
                    '''
                }
                archiveArtifacts artifacts: 'examples/employee-delivery-lab/target/employee-delivery-lab.jar', fingerprint: true
            }
            post {
                always {
                    junit testResults: 'examples/employee-delivery-lab/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }
        stage('Build exact JAR image') {
            steps {
                dir(env.LAB_DIR) {
                    sh 'docker buildx build --load --target runtime --tag "$APP_IMAGE" .'
                }
            }
        }
        stage('Smoke test') {
            steps {
                dir(env.LAB_DIR) {
                    sh 'sh ci/smoke.sh'
                }
            }
        }
    }
    post {
        always {
            // Remove only this build's tagged image; never prune shared resources.
            sh 'if [ -n "${APP_IMAGE:-}" ]; then docker image rm "$APP_IMAGE" || true; fi'
        }
    }
}
~~~

Use the checked-in lab files in this repository. Keep `target/` out of Git. Add the repository URL and branch to the job's SCM settings and set the script path to `examples/employee-delivery-lab/Jenkinsfile`. Run **Build Now** and check the console, the archived JAR, and **Test Result**. [Declarative Pipeline syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)

In a lab branch, change the expected test value from 3 to 4 and run again. Maven fails the verify stage, Jenkins can still publish the test report in `post`, and the image build and smoke test do not run. Restore the assertion after the exercise.

## 6. Explain how you would release and roll back

For a release, push the tested image to your team's registry and record the digest returned by the registry. Deploy that digest to staging and check health and a business request. With continuous delivery, an authorized person can approve promoting the same digest to production. Keep the previous healthy digest so the deployment system can redeploy it if the new version fails. Check database compatibility before rolling back app code. [Image digests](https://docs.docker.com/dhi/core-concepts/digests/) · [Deployment strategies](deep.md#10-rollout-verification-and-rollback)

The local Jenkins lab is designed to end with a successful smoke test. Its Compose project is disposable, and it does not push images or require production credentials.


**Verification boundary:** the shell script passed 13 mocked control-flow tests. Docker, Redis, Maven and Jenkins were unavailable here; the runtime integration is not claimed tested. See [lab guide](../../docker-ci-cd/employee-delivery-lab.md).
