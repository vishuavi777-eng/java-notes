# Quality gates, artifacts and credentials

## Test reports and artifact identity

JUnit reports are structured XML (for example Maven Surefire); Jenkins junit records results and trends. Archive successful JARs, optionally fingerprint them and keep checksums, commit, build ID, reports, SBOM and image digest together. stash/unstash transfers files within a pipeline; artifact repositories provide durable independently retrievable releases. Never confuse Jenkins workspace with artifact storage.

## JaCoCo and SonarQube

JaCoCo instruments bytecode for line/branch coverage. A report visualizes execution; check goal can fail verify if configured thresholds fail. Coverage does not judge assertion quality.

```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <version>0.8.14</version>
  <executions>
    <execution><goals><goal>prepare-agent</goal></goals></execution>
    <execution><id>report</id><phase>verify</phase><goals><goal>report</goal></goals></execution>
    <execution><id>check</id><phase>verify</phase><goals><goal>check</goal></goals>
      <configuration><rules><rule><element>BUNDLE</element><limits><limit>
        <counter>LINE</counter><value>COVEREDRATIO</value><minimum>0.60</minimum>
      </limit></limits></rule></rules></configuration>
    </execution>
  </executions>
</plugin>
```

Example threshold, not a universal best practice. Ensure the test JVM loads the agent (do not overwrite argLine or disable forking without understanding plugin behavior). SonarQube analyzes code findings and imports coverage; configure analyzer, token and server. A successful scanner invocation is not the gate result. With Jenkins SonarQube plugin, submit analysis in withSonarQubeEnv, then waitForQualityGate with timeout and configured authenticated webhook to Jenkins. Abort promotion on failed gate.

## Credentials and supply chain

Use Jenkins credential IDs, environment bindings only inside required scope, and single-quoted Groovy shell scripts to avoid Groovy interpolation of secrets. Masking reduces accidental output, not malicious exfiltration; never run untrusted PR code on the same privileged agent or with credentials. Restrict registry publishing identity to required repository. Disable shell trace around secrets; docker login --password-stdin avoids placing password in CLI argument. Prefer short-lived scoped tokens, isolated Docker config and cleanup.

Other checks include dependency and image vulnerability scanning, license policy, lint/static analysis, SBOM/signature verification and provenance. Base image pinning enables reproducibility but requires regular updates. A quality gate's threshold and exception policy must reflect actual risk.

**Interview answer:** I use test reports, JaCoCo coverage checks and Sonar quality gates to stop bad builds. I archive the tested JAR and record the image digest. Secrets are scoped to trusted release jobs, and PR pipelines do not get production access.

References: [JaCoCo check](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html), [SonarQube pipeline pause](https://docs.sonarsource.com/sonarqube-server/2026.1/analyzing-source-code/ci-integration/jenkins-integration/pipeline-pause), [Jenkins credentials binding](https://www.jenkins.io/doc/pipeline/steps/credentials-binding/).
