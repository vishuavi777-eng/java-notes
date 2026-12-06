# Container architecture and lifecycle

A container packages an isolated process environment. An image is the read-only filesystem layers and startup metadata used to create containers. Docker standardizes building, distributing and running these images.

## Why Docker?

Without containers, each machine needs compatible Java, libraries and configuration. Containers make the runtime portable across compatible platforms. The app still needs configuration, storage, networking and operational controls; Docker is not a complete orchestration or security solution.

![Docker architecture](../assets/diagrams/docker-engine-lifecycle.svg)

The CLI invokes the Docker Engine API. The daemon coordinates image pulls/builds, creates networks and volumes, and uses container runtime components to start processes. Registries store image manifests and content-addressed layers. Multiple containers can share image layers while owning separate writable layers.

| Container | Virtual machine |
|---|---|
| Shares host (or Linux VM) kernel | Has guest OS kernel |
| Namespaces isolate process/network/mount views | Hypervisor isolates guest |
| cgroups account/limit CPU and memory | VM allocates virtual hardware |
| Usually smaller startup footprint | Stronger separate-kernel boundary in typical setups |

On macOS, Linux containers typically run in a Linux VM; Colima provides a local VM-based Docker environment. Docker context selects the engine. A local CLI may actually target a remote daemon, so verify the context before operating.

## Lifecycle

`docker run` creates and starts a new container. Its main process (PID 1 inside its namespace) determines running state. `docker stop` sends a configured stop signal, ordinarily SIGTERM, then forces termination after grace timeout. `docker start` restarts an existing stopped container; `docker rm` removes it and its writable layer. Restart policies govern process exits, not automatic restart on every failed health check.

An image tag such as `employee:1.2` is a mutable reference. Digest identifies an immutable manifest or index; architecture-specific manifests can differ. A registry and repository group images by name. Avoid relying on `latest` as a version; it is simply a tag.

## Production trade-offs

Read-only images make replacement easy, but data must live in persistent storage when required. Containers are not unconditionally secure sandboxes; avoid privileged mode and host mounts, run as non-root, enforce resource limits and patch base images. Use a compatible OS/CPU architecture or multi-platform builds; emulation can be slower.

**Interview answer:** Docker packages runtime dependencies into an image. The engine creates isolated processes using namespaces and resource controls, sharing the kernel. Unlike a VM, it does not need a separate guest kernel per container. I treat containers as replaceable and keep persistent data separately.

Reference: [Docker overview](https://docs.docker.com/get-started/docker-overview/).
