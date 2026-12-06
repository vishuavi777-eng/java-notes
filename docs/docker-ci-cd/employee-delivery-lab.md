# Employee delivery lab — Maven, Docker, Compose and Jenkins

Use the checked-in `examples/employee-delivery-lab` files. The service uses Java 17 and Spring Boot 4.1.0; it counts profile views in Redis, exposes Actuator health and has a MockMvc test with a mock Redis template.

## Local verification

```sh
cd examples/employee-delivery-lab
java -version
mvn -B clean verify
docker buildx build --load --target runtime -t employee-delivery-lab:local .
APP_IMAGE=employee-delivery-lab:local sh ci/smoke.sh
```

The runtime target copies the verified Maven JAR; alternate from-source target runs Maven inside Docker. The Compose file injects Redis host and timeouts, binds host port to loopback and makes Redis health a startup dependency. The smoke script uses a unique project name and a dynamically allocated host port, waits with a bounded retry, checks two real POST responses (counter 1 then 2) and prints diagnostics on error. Its cleanup removes only the disposable project's resources.

For manual debugging run `docker compose up -d`, use curl against localhost:8085, stop Redis and check health, start it again and confirm counter continuity. Normal down retains named volume. Do not erase persistent volumes unless intentionally resetting lab data.

## Jenkins

Configure Pipeline from SCM using script path `examples/employee-delivery-lab/Jenkinsfile` on a trusted dedicated agent labeled docker-java17. Agent needs Java 17 build JDK, Maven (or checked-in wrapper), Git, Docker Buildx/Compose, Python 3 and curl. Jenkins controller/remoting can require a different Java version. Install Pipeline, SCM/Git and JUnit plugins.

| Stage | Evidence |
|---|---|
| Checkout | Exact revision and unique image tag |
| Verify | JUnit XML and successful archived JAR |
| Build | Runtime target copies the tested JAR |
| Smoke | Health plus two validated business responses |
| Post | Remove only candidate image; no broad prune |

Change the expected test assertion in a disposable branch to practice build failure and restore it after seeing the report. Run two local smoke scripts to practice project isolation. Stop Redis manually to practice diagnosing dependency failure. These are exercises, not actions already performed here.

## Verification scope

The shell script syntax and 13 simulated scenarios were tested, including success, retry, health timeout, malformed JSON, incorrect counters, HTTP failure, bad port, startup failure, cleanup failure and isolation. Maven/Jenkins/Docker/Redis runtime was unavailable in the editing environment, so the actual Spring test, image build, Compose stack and pipeline remain integration checks for a configured machine. No registry publish or deployment is configured.
