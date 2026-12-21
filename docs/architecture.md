# Architecture — Release Readiness and Deployment Approval Portal

Owner: Seda | Status: draft v0.1 | Describes the code on `main` plus work in open pull requests (marked as such).

## 1. Overview

The portal is a single Spring Boot application (Java 21) that exposes a REST API, applies release-governance rules in a service layer and persists data through Spring Data JPA. It uses H2 (in-memory) for development and tests, and PostgreSQL 16 when started with Docker Compose.

```mermaid
flowchart TD
    Client["API client (curl / tests)<br/>X-User-Id header"] --> Controller
    subgraph App["Spring Boot application (com.portal)"]
        Controller["controller<br/>ApprovalController, HealthController,<br/>ApiExceptionHandler"]
        Service["service<br/>ApprovalService, ChecklistService*"]
        Repository["repository<br/>ReleaseCandidateRepository,<br/>ProjectMembershipRepository,<br/>ApprovalRecordRepository"]
        Domain["domain<br/>ReleaseCandidate, ProjectMembership,<br/>ApprovalRecord, ReleaseStatus,<br/>ProjectRole, ChecklistItem*, ChecklistStatus*"]
        Controller --> Service --> Repository
        Service --> Domain
        Repository --> Domain
    end
    Repository --> DB[("H2 (dev/test)<br/>PostgreSQL 16 (Docker)")]
```

\* `ChecklistService`, `ChecklistItem` and `ChecklistStatus` come from REQ-01 (PR #18) and are not on `main` until that PR is merged.

## 2. Layers and Responsibilities

| Layer | Package | Responsibility |
|---|---|---|
| Controller | `com.portal.controller` | HTTP mapping, reading the `X-User-Id` header, translating exceptions to HTTP status codes. Contains no business rules. |
| Service | `com.portal.service` | Business rules (author separation, project-scoped approver eligibility, checklist gate) and transaction boundaries. |
| Repository | `com.portal.repository` | Persistence only (Spring Data JPA interfaces). |
| Domain | `com.portal.domain` | Entities and enums. Names match the SRS: `ReleaseStatus` (`DRAFT`, `READY`, `PENDING_SECOND_APPROVAL`, `APPROVED`, `DEPLOYED`, `ROLLED_BACK`, `REJECTED`), `authorId`, `dataMigration`. |
| DTO / Exception | `com.portal.dto`, `com.portal.exception` | Request/response records; `UnauthorizedApprovalException` (HTTP 403), `ReleaseNotFoundException` (HTTP 404), `BusinessRuleException`. |

## 3. Interfaces

- REST: `POST /api/releases/{id}/approve` (header `X-User-Id`), `GET /api/health`. Further endpoints (create, checklist, deploy, rollback) are planned for the other requirements.
- Database: JPA entities `release_candidates`, `project_memberships`, `approval_records`.

## 4. Architectural Decisions and Trade-offs

### AD-1: Layered monolith instead of microservices
- **Decision:** One deployable Spring Boot application with controller / service / repository layers.
- **Why:** The team has three members and about three weeks. Release candidates, approvals and memberships share one transactional model, so a single database transaction keeps an approval and its record consistent. One Docker image is also easy to roll back.
- **Trade-off:** We give up independent scaling and independent deployment of parts. This is acceptable because the expected load is small.

### AD-2: Simulated identity and deployment instead of real SSO and a real deployment executor
- **Decision:** The caller identity comes from the `X-User-Id` header, and roles come from `project_memberships` records. Deployments are recorded, not executed.
- **Why:** Real SSO, CI integration or Kubernetes would not fit the course window and are listed as deferred in the proposal.
- **Trade-off:** The header can be forged, so this is **not secure for production**. The authorization logic itself is real and tested, so replacing the header with a real identity provider would not change the service layer.

### AD-3: Pure rule method plus a thin transactional wrapper
- **Decision:** `ApprovalService.approve(release, approverId, memberships, comment)` contains the rules and has no repository access. `approveById(...)` loads the data, calls `approve`, and saves the result in one transaction.
- **Why:** The rules can be unit-tested without a database or Spring context, which is what the TDD cycles need (`ApprovalServiceTest`). `ApprovalIntegrationTest` and `ApprovalEligibilityAcceptanceTest` cover the database and HTTP path separately.
- **Trade-off:** There are two entry points to keep consistent. Controllers must call `approveById`, never `approve`, or nothing would be persisted.

### AD-4: H2 for development and tests, PostgreSQL in Docker; schema via `ddl-auto: update`
- **Decision:** Tests run fast on in-memory H2. The Docker Compose stack runs PostgreSQL 16. Hibernate creates and extends the schema automatically.
- **Why:** Fast, repeatable test runs in CI without extra services, while the delivered stack uses the database named in the project requirements.
- **Trade-off:** H2 and PostgreSQL behave slightly differently (dialect, SQL ordering), so some defects could appear only in Docker. `ddl-auto: update` never removes columns and is not a real migration tool, which affects rollback (see `docs/SETUP.md`, Section 8.3). A migration tool such as Flyway would be the production choice.

## 5. Current Gaps (honest status)

- The checklist gate (`ChecklistService`, REQ-01) and the approval rules (`ApprovalService`, REQ-02) are implemented and tested separately. **`ApprovalService.approve` does not yet call `ChecklistService.validateAllPassed`**, so the API does not block approval of a release with failed checklist items yet. Wiring them together (and adding the state checks of REQ-03) is still to be done.
- Endpoints for creating releases, recording checklists, deployment and rollback do not exist yet (REQ-03 to REQ-06).
