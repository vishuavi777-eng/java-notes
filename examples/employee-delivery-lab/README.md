# Employee delivery lab

Java 17, Spring Boot 4.1.0, Maven, Docker with Buildx and Compose, Python 3 and curl. This is a **local training** service that increments an employee view counter in Redis. It has no production auth; bind host ports to loopback and never expose the lab to the internet.

From this directory:

```sh
mvn -B clean verify
docker buildx build --load --target runtime -t employee-delivery-lab:local .
APP_IMAGE=employee-delivery-lab:local sh ci/smoke.sh
```

If you do not have Maven but have Docker, use `docker buildx build --load --target from-source -t employee-delivery-lab:local .` instead. CI uses the verified JAR runtime target. Base image tags are illustrative; confirm availability and pin reviewed digests for releases.

For a persistent manual lab, run `docker compose up -d`, wait for `curl -fsS http://127.0.0.1:8085/actuator/health`, then POST twice to `/employees/42/views`. Stop Redis and wait for health to report failure; restart Redis and verify counter continuity. `docker compose down` retains the volume. Only if you deliberately want to erase this lab's data, use `docker compose down --volumes`. The smoke script instead uses a randomly named disposable project and its own volume and port; it cleans only those resources.

For Jenkins use a trusted dedicated Unix agent labeled docker-java17 with the build tools above, a reachable Docker engine, Git and the required Jenkins plugins. Use Pipeline from SCM with script path `examples/employee-delivery-lab/Jenkinsfile`. It checks out the selected commit, verifies Maven, archives the JAR and JUnit results, builds the exact JAR image and smoke-tests it. No registry push or production deploy. Docker access is privileged; do not use this agent for untrusted PR jobs.

```sh
sh -n ci/smoke.sh
python3 ci/test_smoke.py
```

The 13 tests replace Docker, curl and sleep with controlled fake commands. They validate script flow, error propagation, unique project scope, cleanup and response checks; they do not test Docker/Redis/Spring/Jenkins runtime. Run the real commands above on a configured machine.
