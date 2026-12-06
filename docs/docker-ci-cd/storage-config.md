# Storage, configuration and secrets

## Storage choices

| Type | Lifecycle | Example |
|---|---|---|
| Writable layer | Removed with container | Temporary scratch |
| Named volume | Independent of container | Redis AOF / MySQL data |
| Bind mount | Host path | Read-only config or development source |
| tmpfs | Memory-backed on supported hosts | Temporary sensitive data |

```sh
docker volume create employee-lab-data
docker run --rm -v employee-lab-data:/data alpine sh -c 'echo hello > /data/message'
docker run --rm -v employee-lab-data:/data:ro alpine cat /data/message
docker volume rm employee-lab-data
```

A bind mount overlays the destination, hiding existing image files there; use `:ro` where possible. Host permissions and paths are evaluated relative to the engine host. Named volumes are local unless using appropriate external storage; they do not replace backups.

## Config at build and runtime

`ARG` is a build argument. `ENV` sets environment variables available in later build steps and container runtime. Neither is a safe mechanism for build secrets. Use BuildKit secret mounts for build-time credentials; use platform secrets at runtime. Environment variables may be visible to privileged inspectors and logs.

Compose `.env` helps interpolate variables in the Compose file; it does not automatically inject all variables into containers. Use `environment` or `env_file` for runtime values. For Spring use `SPRING_PROFILES_ACTIVE=docker`, `SPRING_DATA_REDIS_HOST=redis` and explicitly configured timeouts.

```yaml
environment:
  SPRING_PROFILES_ACTIVE: docker
  SPRING_DATA_REDIS_HOST: redis
  SPRING_DATA_REDIS_TIMEOUT: 2s
```

Keep credentials out of Git, images, build logs, cache keys and shell tracing. Use scoped Jenkins credentials only on trusted build agents. Configuration profiles should not be a way to disable production authentication.

**Interview answer:** Containers are disposable; volumes preserve data across recreation. I inject environment-specific settings at runtime and use a proper secret manager rather than embedding secrets in a Dockerfile.

References: [volumes](https://docs.docker.com/engine/storage/volumes/), [Compose interpolation](https://docs.docker.com/compose/how-tos/environment-variables/variable-interpolation/), [build secrets](https://docs.docker.com/build/building/secrets/).
