# Architecture — Release Readiness and Deployment Approval Portal

Owner: Seda | Status: v1.0 (synced with `main` after REQ-01..REQ-05 merges)

## 1. Overview

The portal is a single Spring Boot application (Java 21) that exposes a REST API, applies release-governance rules in a service layer and persists data through Spring Data JPA. It uses H2 (in-memory) for development and tests, and PostgreSQL 16 when started with Docker Compose.

```mermaid
flowchart TD
    Client["API client (curl / tests)<br/>X-User-Id header"] --> Controller
    subgraph App["Spring Boot application (com.portal)"]
        Controller["controller<br/>ApprovalController, DeploymentController,<br/>HealthController, ApiExceptionHandler"]
        Service["service<br/>ApprovalService, ChecklistService,<br/>DeploymentService"]
        Repository["repository<br/>ReleaseCandidateRepository, ProjectMembershipRepository,<br/>ApprovalRecordRepository, ChecklistItemRepository,<br/>RollbackRecordRepository"]
        Domain["domain<br/>ReleaseCandidate, ProjectMembership, ApprovalRecord,<br/>ChecklistItem, RollbackRecord, ReleaseStatus,<br/>ProjectRole, ChecklistStatus"]
        Controller --> Service --> Repository
        Service --> Domain
        Repository --> Domain
    end
    Repository --> DB[("H2 (dev/test)<br/>PostgreSQL 16 (Docker)")]
```

## 2. Layers and Responsibilities

| Layer | Package | Responsibility |
|---|---|---|
| Controller | `com.portal.controller` | HTTP mapping (`ApprovalController`, `DeploymentController`, `HealthController`), reading the `X-User-Id` header, translating domain exceptions into sanitized JSON responses (`ApiExceptionHandler`: HTTP 400, 403, 404, 409, 422). Contains no business rules. |
| Service | `com.portal.service` | Core governance rules and transaction boundaries: `ChecklistService` (SR-02 checklist gate), `ApprovalService` (SR-03 eligibility & self-approval ban, enforcing SRS FS-01 order `eligibility -> state -> checklist -> transitionTo(APPROVED)`), `DeploymentService` (SR-05 deploy gate & SR-06 rollback with mandatory reason and `RollbackRecord` audit persistence). |
| Repository | `com.portal.repository` | Persistence only (Spring Data JPA interfaces for all 5 domain entities). |
| Domain | `com.portal.domain` | Entities and enums matching the SRS: `ReleaseStatus` (`DRAFT`, `READY`, `PENDING_SECOND_APPROVAL`, `APPROVED`, `DEPLOYED`, `ROLLED_BACK`, `REJECTED`), `ProjectRole`, `ChecklistStatus`, `authorId`, `dataMigration`. Note: `PENDING_SECOND_APPROVAL` is defined in the enum and remains unused in the baseline lifecycle (SRS v0.3) until `CHG-01` (`REQ-06`, PR #28) activates two-person approval for data-migration releases. |
| DTO / Exception | `com.portal.dto`, `com.portal.exception` | Request/response records (`ApprovalRequest/Response`, `DeploymentResponse`, `RollbackRequest/Response`); `UnauthorizedApprovalException` & `UnauthorizedDeploymentException` (HTTP 403), `ReleaseNotFoundException` (HTTP 404), `InvalidStateTransitionException` (HTTP 409), `BusinessRuleException` (HTTP 422), and `IllegalArgumentException` (HTTP 400). |

## 3. Interfaces

- REST:
  - `GET /api/health` (operational smoke check)
  - `POST /api/releases/{id}/approve` (header `X-User-Id`, optional comment body)
  - `POST /api/releases/{id}/deploy` (header `X-User-Id`, requires `OPERATIONS` role in project & `APPROVED` state)
  - `POST /api/releases/{id}/rollback` (header `X-User-Id`, mandatory non-blank reason <= 500 chars, requires `OPERATIONS` role & `DEPLOYED` state)
- Database: JPA tables `release_candidates`, `project_memberships`, `approval_records`, `checklist_items`, `rollback_records`.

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

## 5. Current Status & Remaining Scope

- `REQ-01` through `REQ-05` (`ChecklistService`, `ApprovalService`, `ReleaseCandidate.transitionTo`, `DeploymentService` deploy & rollback, and sanitized HTTP 400/403/404/409/422 handling) are fully integrated and verified end-to-end on `main`.
- `REQ-06` (`CHG-01` two-person approval for data-migration releases) is implemented in open PR #28 (`feat/REQ-06-second-approval`) and activates `PENDING_SECOND_APPROVAL` once merged.
- Synthetic seed data (`data.sql`) and release-creation/checklist-entry REST endpoints remain outside the core governance endpoints already exercised via JPA seed data in integration/acceptance tests.
