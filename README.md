# Release Readiness and Deployment Approval Portal (Topic 12)

Software Engineering Semester Project (Fall 2026) — Team: Seda Şengül Özkaya, Zeynep Sude Bayram, Ebru.

## Tech Stack
- Java 21, Spring Boot 3.4, Maven
- JUnit 5, Spring MockMvc, JaCoCo (>=80% core business logic coverage target)
- GitHub Actions CI/CD, Docker & Docker Compose

## Quick Local Run & Verification
```bash
mvn clean verify
```
- Surefire test reports: `target/surefire-reports/`
- JaCoCo coverage report: `target/site/jacoco/index.html`
- Health check endpoint (when running): `GET http://localhost:8080/api/health`
