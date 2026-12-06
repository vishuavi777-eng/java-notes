# Docker, Jenkins and CI/CD

Learn the complete delivery lifecycle for a Java 17 / Spring Boot 4.1.0 service: from source code to a verified, immutable release.

| Component | Responsibility |
|---|---|
| Git | Versioned source and review |
| Maven | Compile, test, package, verify |
| Docker | Package and isolate runtime |
| Registry | Distribute image by tag/digest |
| Compose | Run a local multi-service stack |
| Jenkins | Coordinate automated verification and delivery |
| Quality gates | Block unsafe promotion |
| Deployment platform | Run and monitor releases |

## Learning path

1. [Container architecture and lifecycle](containers.md)
2. [Docker commands and troubleshooting](docker-commands.md)
3. [Ports, networking and DNS](networking.md)
4. [Storage, configuration and secrets](storage-config.md)
5. [Dockerfile, BuildKit and images](dockerfile-build.md)
6. [Compose and microservices](compose.md)
7. [CI/CD and Git strategy](ci-cd-git.md)
8. [Maven build and test lifecycle](maven.md)
9. [Jenkins architecture and pipelines](jenkins.md)
10. [Multi-service pipelines and triggers](jenkins-multiservice.md)
11. [Quality gates, artifacts and credentials](quality-security.md)
12. [Deployment, monitoring and rollback](deployment.md)
13. [Employee delivery lab](employee-delivery-lab.md)

Use [quick revision](../quick-revision/docker-ci-cd.md) before an interview and [progress tracker](../study-tracker/docker-ci-cd-progress.md) while studying.

The previous [interview preparation guide](../technical-interview-prep/docker-ci-cd/deep.md) remains available. All deploy examples are teaching examples; the checked-in pipeline runs only disposable smoke environments.
