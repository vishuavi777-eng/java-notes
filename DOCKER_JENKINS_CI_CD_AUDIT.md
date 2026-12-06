# Milestone 15 — Docker, Jenkins and CI/CD

## Source audit

Reviewed the original Docker Basics Roadmap and CI/CD Masterclass Roadmap (both available in the learning archive) by concept and compared existing deep, compact, diagrams and tutorial notes. Existing notes were useful but compressed, with no checked-in delivery lab; baseline tutorial used Java 21 rather than the project's Java 17 baseline. The detailed learning path now handles the missing operational and Jenkins-specific topics. Historical page URLs and headings are retained.

| Concept group | Baseline | Canonical target |
|---|---|---|
| Engine, image/container/VM, lifecycle, registry | Partial | containers |
| Colima/context, commands, diagnostics | Partial | docker-commands |
| Docker DNS, localhost, port binding, Eureka | Partial | networking |
| Volumes, bind mounts, args/env, credentials | Partial | storage-config |
| Build context, layers, stages, cache, signals | Partial | dockerfile-build |
| Compose stack, dependencies, health, cleanup | Partial | compose |
| CI/delivery/deployment, Git strategy and Actions | Partial | ci-cd-git |
| Maven lifecycle, wrapper, tool PATH, reactor | Partial | maven |
| Jobs, controller, agent, declarative/scripted | Partial | jenkins |
| Multi-service, parameters, approvals, webhooks | Missing/partial | jenkins-multiservice |
| Test reports, artifact retention, JaCoCo, Sonar, security | Partial | quality-security |
| Immutable promotion, smoke, probes, rollback | Partial | deployment |
| Checked-in repeatable Java 17 build and local pipeline | Missing | employee-delivery-lab |

## Official reference checks

Docker Compose startup-order semantics, Spring Boot 4.1 build-system starters and Java 17 tutorial, Jenkins Declarative syntax, SonarQube Jenkins gate webhook and GitHub Actions workflow/security documentation were checked. Other official Docker/Maven/Jenkins documentation links accompany the relevant lessons. Base image tags are examples; image availability and live compatibility have not been exercised.

## Validation

- 14 canonical pages (including index), 4 new SVG diagrams, existing pipeline diagram reused, 28 compact questions and progress tracker.
- Existing four interview pages updated, previous URLs and headings retained.
- Checked-in standalone Employee delivery example: Spring Boot 4.1.0, Java 17, Redis, Maven POM, MockMvc test, dual-target Dockerfile, Compose, Jenkinsfile, shell smoke test and deterministic Python regression harness.
- 13 mocked shell smoke tests passed: success, retry, missing image, config/start failure, bad port, health timeout, HTTP failure, invalid JSON, incorrect count, failed increment, cleanup failure and distinct project isolation. Shell syntax, XML/YAML, navigation, links, SVG and tracker JS checked.
- Maven, Docker, Redis, Jenkins and MkDocs unavailable in this environment; actual Spring test, image build, Docker Compose runtime, Jenkins syntax/plugin integration and strict MkDocs build are pending. No pipeline runs or deployment are enabled for this documentation repo.
- No registry credentials or production deployments; teaching pipeline stops after smoke check and removes candidate image. No change to existing examples, site theme, practice/question-bank scripts or deployment behavior.

All 15 planned refactoring milestones now have their own coverage/verification ledger. Completion means the planned documentation refactor is delivered, not that every runtime integration or strict MkDocs build was independently executed. Before merging/deploying, run the outstanding checks on a configured machine.
