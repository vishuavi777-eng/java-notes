# Multi-service pipelines and triggers

## Building several microservices

In a repository with discovery, gateway, Employee and Task Service directories, use dir blocks so each Maven command executes against its own POM. Parallelize independent builds; serialize shared deployment changes. If services are in different repos, resolve each checked-out commit, record them in the release manifest and avoid silently building latest.

```groovy
parameters {
    choice(name: 'SERVICE', choices: ['ALL', 'employee', 'task'],
           description: 'Service to verify')
}
stages {
    stage('Employee') {
        when { expression { params.SERVICE in ['ALL','employee'] } }
        steps { dir('employee-service') { sh './mvnw -B clean verify' } }
        post {
            always {
                junit testResults: 'employee-service/target/surefire-reports/TEST-*.xml',
                      allowEmptyResults: true
            }
        }
    }
    stage('Task') {
        when { expression { params.SERVICE in ['ALL','task'] } }
        steps { dir('task-service') { sh './mvnw -B clean verify' } }
        post {
            always {
                junit testResults: 'task-service/target/surefire-reports/TEST-*.xml',
                      allowEmptyResults: true
            }
        }
    }
}
```

Fragment belongs inside pipeline and assumes service paths/wrappers exist. A parallel block or matrix can run independent stages. Artifact paths should include service and commit; same artifact name across workspaces can accidentally overwrite release evidence. Do not allow an optional skip-tests flag on release builds. Parameters let users choose supported services, not arbitrary shell commands.

## Triggers

| Trigger | Behavior |
|---|---|
| Manual | User starts a run with configured/default parameters |
| Push/PR webhook | SCM sends event to reachable Jenkins integration |
| pollSCM | Jenkins periodically checks SCM changes |
| cron | Schedule builds at specified times |
| Multibranch indexing | Discover branch/PR jobs, subject to plugin configuration |

Configure the required GitHub integration/plugin and the repository hook URL provided by Jenkins (often /github-webhook/ for GitHub plugin). Set appropriate events and shared secret verification where supported. GitHub cannot reach localhost on your laptop. For learning, polling can work if Jenkins has outbound access; a properly secured tunnel can expose an intended webhook endpoint, but avoid exposing the entire controller or disabling authentication. Do not publish personal tunnel addresses or secrets.

Test a push on a lab branch; inspect GitHub recent delivery status, Jenkins logs and exact commit in build. HTTP success confirms delivery, not necessarily job execution. A webhook build generally uses job defaults rather than interactive choice; keep automatic CI safe by default. Configure deduplication/concurrency so superseded builds cannot race production promotion.

## Conditional approval

For a separate trusted multibranch release pipeline, check branch and params before approval so excluded stages do not unnecessarily prompt:

```groovy
stage('Approve production') {
    when {
        beforeInput true
        allOf {
            branch 'main'
            expression { params.PROMOTE }
        }
    }
    input {
        message 'Approve the recorded staging image digest?'
        submitter 'release-managers'
    }
    steps { echo 'Approved; trusted deployment stage may proceed' }
}
```

Illustrative fragment; branch condition assumes Multibranch, group must exist in Jenkins realm, and a stage timeout should limit waiting. Bind approval to recorded digest and deploy only after policy/authorization checks. For independent approvals, use agent none and a separate stage if appropriate to avoid reserving a build executor while waiting.

**Interview answer:** Jenkins multibranch pipelines discover branches and PRs. I use webhook-triggered builds of exact commits, service-specific stages, explicit parameters and scoped release conditions. Approval and release credentials stay separate from untrusted verification.

Reference: [Pipeline syntax](https://www.jenkins.io/doc/book/pipeline/syntax/), [Multibranch](https://www.jenkins.io/doc/book/pipeline/multibranch/).
