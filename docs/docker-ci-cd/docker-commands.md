# Docker commands and troubleshooting

## Verify the environment

```sh
docker context show
docker version
docker info
docker compose version
docker buildx version
```

On a machine with Colima installed, `colima start` starts its VM. Verify the intended Docker context instead of assuming it is selected. Docker client/server versions can differ; check engine connectivity.

## Lifecycle commands

| Command | Meaning |
|---|---|
| `docker pull nginx:alpine` | Fetch image |
| `docker image ls` | List local images |
| `docker run --name demo -d -p 127.0.0.1:8085:80 nginx:alpine` | Create and start, detached |
| `docker ps -a` | Include stopped containers |
| `docker logs -f demo` | Follow process output |
| `docker exec -it demo sh` | Run a shell if installed |
| `docker inspect demo` | Inspect config/state/network/mounts |
| `docker stats demo` | Observe resource usage |
| `docker stop demo` | Graceful stop, then forced stop if timeout |
| `docker start demo` | Start same container |
| `docker rm demo` | Remove stopped container |
| `docker image rm nginx:alpine` | Remove local image reference if possible |

Try `curl http://127.0.0.1:8085` after starting demo, and then stop/remove only demo. Use `--rm` for disposable runs, not long-lived state. `-i` keeps stdin open, `-t` allocates terminal.

## Debug from evidence

| Symptom | Checks |
|---|---|
| Cannot connect to daemon | Context, daemon/VM status, socket permissions |
| Exit immediately | `ps -a`, logs, inspect exit code and command |
| Port already allocated | Published host port; choose another |
| Remote dependency refused | DNS/address, internal port, listener, readiness |
| Exit 137 | Inspect OOMKilled; SIGKILL can have other causes |
| Image not found | Repository/tag, platform, registry auth |
| Permission denied | Container user, bind mount ownership, permissions |

Use `docker system df` to inspect space. Remove named test resources deliberately; broad prune commands can remove other unused resources, especially volumes. Do not use `docker system prune --volumes` as routine cleanup on shared agents.

**Interview answer:** I first check container state and logs, then configuration, network and resource limits. I verify the actual error before restarting; restarting may hide the cause and remove ephemeral evidence.

Reference: [Docker CLI](https://docs.docker.com/reference/cli/docker/).
