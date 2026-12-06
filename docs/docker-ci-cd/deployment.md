# Deployment, monitoring and rollback

Build once and promote the verified artifact. Maven produces a JAR; Docker packages it; smoke tests run the exact candidate image. Publish it to a trusted registry, capture the registry manifest digest and promote that content to staging and production. A local image ID and a registry manifest digest are different identifiers; obtain the digest from registry output/inspection. Runtime configs and credentials vary by environment, not binary content.

![Release and rollback decision](../assets/diagrams/ci-cd-release.svg)

## Deployment patterns

| Pattern | Mechanism | Consideration |
|---|---|---|
| Recreate | Stop old then start new | Downtime |
| Rolling | Replace replicas in groups | Old and new must coexist |
| Blue-green | Switch traffic to second environment | Twice capacity, data compatibility |
| Canary | Send limited traffic to new version | Metrics and routing required |

Deployment may use VM/SSH scripts, Compose for a small host or Kubernetes/deployment service for orchestration. Use authenticated host keys, least-privilege identities and explicit target configuration. No blind docker rm of existing production containers or deletion of data volumes. Serialize promotion per environment and verify current expected release to avoid older builds overwriting newer ones.

## Health and smoke checks

Startup probes allow warm-up, readiness controls traffic, liveness detects a stuck process and may trigger restart. Kubernetes uses these probes independently. External dependency failures often belong in readiness rather than liveness to avoid restarting all replicas. Actuator health can provide input; expose only necessary endpoints. Verify a real business call as well as health, observe p95/p99 latency, error rate, saturation and logs/traces. A green Jenkins stage is not an ongoing SLO.

## Rollback

Record previous healthy image digest, config and migration state before release. On failure, stop promotion, collect evidence and decide whether previous version can safely read/write current data. Redeploy previous digest if compatible; otherwise coordinate a forward fix or migration-specific recovery. Application rollback cannot undo published events or destructive DB changes. Use expand-contract migrations (add new shape, migrate traffic/storage, remove old only after compatibility window). Reconcile uncertain deploy outcomes instead of repeating blindly.

**Interview answer:** I retain the verified image digest, deploy it to staging, run health and business checks, then promote that same artifact after the required approval. On failures I inspect metrics and restore the previous compatible digest, accounting for migrations and irreversible side effects.

References: [Docker image digests](https://docs.docker.com/dhi/core-concepts/digests/), [Kubernetes health probes](https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/), [Spring Actuator](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html).
