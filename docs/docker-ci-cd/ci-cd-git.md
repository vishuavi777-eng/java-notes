# CI/CD and Git strategy

Continuous integration means integrating small changes frequently and verifying them automatically. Continuous delivery keeps validated changes ready for release, often with a production approval. Continuous deployment automatically promotes every qualifying change to production.

![Commit to release](../assets/diagrams/docker-ci-cd-pipeline.svg)

## Pipeline vocabulary and lifecycle

A trigger starts a run; jobs and stages group work; steps execute commands; artifacts are outputs worth retaining; environments are runtime targets. The controller schedules an agent, which checks out the exact commit, resolves dependencies, compiles, tests, runs policy checks and packages a JAR. Build an image from that JAR, smoke-test it, publish to a registry, capture digest, deploy staging, verify, optionally approve, promote the identical digest, monitor and notify.

An unsuccessful check blocks downstream promotion. A pipeline does not guarantee production correctness; it reduces risk with reproducible evidence.

## Branch strategy

| Branch/event | Typical checks | Release permission |
|---|---|---|
| Feature PR | Compile, unit/integration tests, analysis | None |
| Protected main | Full verification, immutable artifact/image | Trusted release job |
| Release/hotfix | Same quality gates, approved promotion | Scoped |
| Development (if used) | Integration checks | Nonproduction only |

Trunk-based development uses short-lived branches and frequent integration. GitFlow has development, release and hotfix branches and can help scheduled releases, at the cost of merge complexity. Choose the simplest appropriate strategy. Protect main with required checks and review; make hotfixes pass the same gates. Never trust a pipeline parameter alone as authorization to publish or deploy.

## Jenkins vs GitHub Actions

Jenkins offers self-managed controller/agents, plugins, and Jenkinsfile; GitHub Actions uses workflows and runners tied to repository events. Both support parallel stages, secrets, artifacts and approvals. For Actions, workflows live in .github/workflows in the actual repository; use pull_request for untrusted verification, read-only token permissions, pinned reviewed actions, isolated runners, and separate trusted release jobs. Avoid checking out untrusted PR code under pull_request_target with privileged credentials.

Illustrative workflow (in a standalone lab repo, not activated here):

```yaml
name: verify
on: [pull_request, push]
permissions:
  contents: read
jobs:
  verify:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - run: mvn -B clean verify
```

Version tags are illustrative; production pins reviewed commit SHAs. Check tool availability on runners.

**Interview answer:** CI validates every small integration; delivery keeps a verified artifact ready, and deployment automatically releases qualifying changes. I enforce branch checks, immutable artifacts and controlled promotion rather than letting every branch deploy.

References: [Jenkins multibranch](https://www.jenkins.io/doc/book/pipeline/multibranch/), [GitHub Actions workflow syntax](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax).
