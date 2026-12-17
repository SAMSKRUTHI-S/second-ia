# secondia

A Java 17 Maven application demonstrating a Jenkins CI/CD pipeline with automated tests, SonarQube analysis/Quality Gate, Docker image build, and Docker Hub publishing.

## Project structure

```text
secondia/
├── src/
│   ├── main/java/com/secondia/App.java
│   └── test/java/com/secondia/AppTest.java
├── .dockerignore
├── .gitignore
├── Dockerfile
├── Jenkinsfile
├── pom.xml
└── README.md
```

## Run locally

Prerequisites: JDK 17+, Maven 3.8+, and (for the container steps) Docker Desktop.

```bash
mvn clean verify
java -jar target/secondia.jar
docker build -t secondia:local .
docker run --rm secondia:local
```

## Jenkins pipeline prerequisites

The Jenkinsfile uses Windows `bat` steps, matching a Windows Jenkins agent. Configure the Jenkins-managed JDK tool named `JDK 25` and Maven tool named `Maven3` under Manage Jenkins → Tools (the names must match the Jenkinsfile). Maven can be installed automatically by Jenkins; you do not need a separate system-wide Maven install. Git and Docker CLI must be available to the Jenkins service, and Docker Desktop/Engine must be running.

Install Jenkins plugins:
- Pipeline
- Git
- SonarQube Scanner for Jenkins
- Credentials Binding
- JUnit

Configure Jenkins:
1. **Manage Jenkins → Tools**: add a JDK installation named exactly `JDK 25` pointing to your installed JDK 25 home, and a Maven installation named exactly `Maven3`; enable automatic installation for Maven and choose a stable Maven 3 release. The project compiles with Java release 17.
2. **Manage Jenkins → System → SonarQube servers**: add a server named `secondia-sonarqube`, URL `http://localhost:9000` (or the URL reachable by the agent), and select credential `secondia-sonar-token`.
3. **Manage Jenkins → Credentials → System → Global credentials**:
   - Secret text, ID `secondia-sonar-token`: a SonarQube user token.
   - Username with password, ID `secondia-dockerhub`: Docker Hub username and Docker Hub access token.
4. In `Jenkinsfile`, replace `DOCKERHUB_USERNAME` with your Docker Hub username. Keep the Docker Hub repository name `secondia`.
5. Configure SonarQube project key and name as `secondia`. Create a webhook in SonarQube pointing to `http://JENKINS_URL/sonarqube-webhook/` (required by `waitForQualityGate`).
6. Create a Jenkins **Pipeline** job named `secondia`, choose **Pipeline script from SCM**, Git, repository `https://github.com/v1b0dh/secondia.git`, branch `*/main`, script path `Jenkinsfile`.

The pipeline order is: checkout → Maven clean verify/tests → SonarQube analysis → Quality Gate → Docker build → Docker Hub push. Docker publishing is intentionally blocked if tests or the Quality Gate fail.

## Important networking note

If Jenkins and SonarQube run on the same Windows host, `http://localhost:9000` may work. If Jenkins is inside a container, `localhost` refers to that container, not the Windows host; configure a reachable host/network URL instead.

## Image names

The pipeline publishes:
- `DOCKERHUB_USERNAME/secondia:latest`
- `DOCKERHUB_USERNAME/secondia:<Jenkins build number>`

Do not commit tokens or passwords. Store them only in Jenkins Credentials.
