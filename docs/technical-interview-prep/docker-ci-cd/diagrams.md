# Docker and CI/CD — Visual Revision

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Follow one change from commit to release

![Jenkins checks out one commit. Maven verifies the code and packages a JAR. Docker builds an image from that JAR, and a smoke test checks the running app. The release flow publishes the verified image and promotes its digest from staging to production.](../../assets/diagrams/docker-ci-cd-pipeline.svg)

The local lab ends at the smoke test. A release pipeline publishes the verified image, records its digest, verifies staging, and promotes that digest to production if the release checks pass. Runtime settings can change by environment. [Run the lab](tutorial.md) · [Review promotion and rollback](deep.md#9-build-once-and-promote-the-same-image)

**Recall check.** Which stages stop when Maven reports a test failure? Why would you deploy an image digest? What must you check before rolling back after a schema change?

## Additional visual revision

![Docker engine lifecycle](../../assets/diagrams/docker-engine-lifecycle.svg)

![Container networking](../../assets/diagrams/docker-network-path.svg)

![Jenkins architecture](../../assets/diagrams/jenkins-controller-agents.svg)

![Release decision](../../assets/diagrams/ci-cd-release.svg)
