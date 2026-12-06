# Jenkins architecture and pipelines

Jenkins automates jobs. The controller stores configuration, job history, schedules builds and coordinates Pipeline execution. Agents run external commands in workspaces through executors. Labels select a suitable agent. The controller's operating system and JDK need not match the build agent. Avoid running untrusted builds on the controller.

![Jenkins pipeline architecture](../assets/diagrams/jenkins-controller-agents.svg)

## Job types and pipeline as code

Freestyle jobs have UI-configured steps. Pipeline jobs use a Jenkinsfile, either inline for learning or from SCM for reviewable automation. Multibranch Pipeline discovers branches and PRs containing Jenkinsfiles, creates jobs and exposes branch metadata. Declarative Pipeline structures stages using a defined grammar; Scripted Pipeline uses Groovy control flow. Use script blocks sparingly within declarative syntax.

```groovy
pipeline {
    agent { label 'java17' }
    options {
        skipDefaultCheckout()
        timeout(time: 15, unit: 'MINUTES')
    }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Verify') {
            steps { sh './mvnw -B clean verify' }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml',
                          allowEmptyResults: true
                }
            }
        }
    }
}
```

Checkout uses the SCM revision selected by the job; skipDefaultCheckout avoids duplicate checkout. sh runs on Unix agents; use bat or PowerShell on Windows. Nonzero sh status normally fails the step. post always collects available diagnostics; allowEmptyResults permits a compile failure before test XML exists, not a substitute for verifying tests ran. Use archiveArtifacts after success.

## Setup and environment

Install a supported Jenkins release using the Java version required by that release; configure authentication, authorization, plugin updates and backups. Set up Pipeline/Git/JUnit and required SCM plugins, configure a dedicated agent, then create Pipeline from SCM and select script path. Check agent tools with git --version, java -version, mvn -v and docker info. Jenkins tools directive can select preconfigured JDK/Maven names. Do not give an agent Docker socket access just to make the build convenient; that access is highly privileged.

## State and history

Each build has build number, status, logs, timestamps, commit and artifacts. SUCCESS, UNSTABLE, FAILURE and ABORTED convey different outcomes; explicitly prevent release on unstable checks. Keep retention appropriate to audit and rollback needs. Pipeline durability across restarts depends on step and configuration; external writes need idempotency.

**Interview answer:** Jenkins controller coordinates jobs; agents execute build steps in workspaces. I keep Jenkinsfile in Git, select labeled agents, collect reports in post, enforce timeouts and run deployment only in a trusted pipeline.

References: [Pipeline syntax](https://www.jenkins.io/doc/book/pipeline/syntax/), [Jenkinsfile](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/), [agents](https://www.jenkins.io/doc/book/using/using-agents/).
