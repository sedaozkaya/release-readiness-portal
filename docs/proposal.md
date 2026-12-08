# Project Proposal — Release Readiness and Deployment Approval Portal

**Course:** Software Engineering Semester Project (Fall 2026) — Topic 12
**Primary method:** Kanban (with XP engineering practices: TDD, CI, peer review)
**Project window:** November 30 – December 30, 2026
**Document status:** Draft v0.4 — owner: Zeynep, reviewer: Seda

---

## 1. Team and Method

| Member | Main responsibilities |
|---|---|
| Seda Şengül Özkaya | Repository, CI pipeline, Docker packaging, architecture, risk register; core rules REQ-01, REQ-02 |
| Zeynep Sude Bayram | Proposal, requirements elicitation, SRS, use case and class models, change log; core rules REQ-03, REQ-04 |
| Ebru Köksal | Kanban board and policies, flow metrics, NFRs, sequence and state models, defect log; core rules REQ-05, REQ-06 |

Every member contributes requirements work, test-first implementation, automated tests and code review. Coordination roles do not replace technical participation.

**Why Kanban:** The team has three members, which matches the course rule for Kanban (3–5 students). The product itself models a flow: release candidates move through explicit states with entry and exit conditions. Working the same way on our own board (explicit policies, WIP limits, cycle-time measurement) fits the domain better than fixed-length Sprints. We do not produce Sprint Backlogs or velocity reports; we measure WIP, throughput, cycle time and work item age instead.

**Initial board:** Backlog → Ready → In Progress → Review → Done

- WIP limits: In Progress 3 (one item per member), Review 2.
- A work item is one requirement-level change (rule, test set or document section) that can be reviewed in a single pull request.
- An item may enter Ready only when it has a requirement ID and acceptance criteria.
- Cycle time is measured from entering In Progress to entering Done.
- Full policies and the Definition of Done are kept in `docs/kanban-policy.md`.

---

## 2. Client Profile

**Client type: Simulated client.** No real organization is involved. All client statements are collected from an agreed role-player and are recorded as such.

**Simulated client:** The engineering lead of a small software company. The company runs several products, each with its own team, and the client's team releases a web application several times a week.

**Operating context:** Release approval currently happens through chat messages and a shared spreadsheet. Checklist items (tests, code review, security scan, smoke test) are confirmed informally, and approvals are not recorded consistently.

**Client goals:**

- No release is approved while required checks are incomplete or failing.
- Only people responsible for a project may approve its releases, and nobody approves their own release.
- Every deployment and rollback leaves a traceable record.

---

## 3. Problem and Expected Value

### Problem

The client team releases several times a week, but the decision "is this release ready?" is spread across chat messages, a shared spreadsheet and individual memory. This causes four concrete problems:

1. **Unverified releases.** Checklist items (tests, code review, security scan, smoke test) are confirmed informally. Nothing blocks a release while one item is still pending or has failed, so such a release can reach production.
2. **Unclear approval authority.** Anyone in the company chat can write "approved". Approval rights are tied neither to the project nor to a role. A developer can approve their own change, and so can a person from another team who does not know the project.
3. **Uncontrolled lifecycle.** There is no agreed sequence of states. A release can be deployed without approval, or "rolled back" without anyone recording which version was restored.
4. **No reliable history.** After an incident, the team cannot reliably answer which version was deployed, who approved it, which checks it had passed and when it was rolled back. Reconstructing this from chat history is slow and error-prone.

**Root cause:** The release rules exist only as team habits. No system enforces them, and no system records their outcome.

**Who is affected:**

- **Approvers** carry responsibility without evidence.
- **Developers** lose time chasing approvals.
- **Operations** cannot roll back with confidence.
- **End users and customer support** experience the regressions.

### Expected value

A single portal in which:

- a release cannot be approved while any required check is not passed;
- only eligible approvers can approve a release: members of the release's project who hold the approver role and are not its author;
- releases follow one defined lifecycle, so deployment requires approval and rollback requires a prior deployment;
- every approval, deployment and rollback is recorded with who did it and when, and every rollback also records why.

The intended outcome is fewer unverified releases, clear accountability per project, and faster incident investigation.

---

## 4. System Boundary and Interfaces

**Inside the system:**

- Projects and project memberships (which user holds which role in which project)
- Release candidate records
- Checklist results
- Approval decisions
- Release lifecycle states
- Deployment and rollback records
- Audit history

**Outside the system (simulated):**

- The client's CI server: checklist results are entered through the API or seed data, not pulled from a real CI system.
- Deployment targets: deployment events are recorded, not executed.
- Identity provider: users are identified by a simulated request header (`X-User-Id`). Their permissions come from the project membership records.

**Interfaces:**

- A REST API (JSON over HTTP) for all operations.
- A relational database for persistence (H2 for development and tests).
- A health endpoint for operational smoke checks.

---

## 5. Core Capabilities (MVP)

Together these capabilities form one end-to-end workflow: register → verify → approve → deploy → roll back.

| ID | Capability |
|---|---|
| C1 | **Register a release candidate under a project:** version, source commit SHA, author, change summary, data-migration flag |
| C2 | **Record checklist results:** required items such as unit tests, code review, security scan and smoke test, each PASSED / FAILED / PENDING |
| C3 | **Approve or reject a release candidate:** only eligible approvers of that project may do so |
| C4 | **Record deployment status:** for approved release candidates (simulated deployment events) |
| C5 | **Record a rollback and view release history:** with an audit trail of who did what and when |

**Project roles:** Roles are assigned per project: DEVELOPER, APPROVER, OPERATIONS. The same user can be an APPROVER in one project and only a DEVELOPER, or not a member at all, in another. Every permission check uses the role the user holds in the release candidate's own project.

**Release lifecycle (stateful entity):**

```
DRAFT → READY_FOR_APPROVAL → APPROVED → DEPLOYED → ROLLED_BACK
                    ↘ REJECTED
```

---

## 6. Deferred Features (Out of Scope)

**What is real and what is simulated:** The portal itself is real, working software. We implement its domain model, business rules, REST API and database in Java, cover them with automated tests, build them in CI and deliver them as a Docker image. What we simulate is only the external systems around the portal, because real integrations would not fit the course window. Our own project still uses a real CI pipeline and a real Docker delivery.

Deferred features:

- Integration with a real CI server (Jenkins, GitHub Actions) as a data source for checklist results
- Real deployment execution and cloud or Kubernetes orchestration
- Real e-mail or Slack notifications
- Real authentication or SSO; users are simulated
- Managing projects and memberships through the portal; memberships are loaded from seed data

---

## 7. Stakeholders

| Role | Category | Goals | Possible conflict | Decision authority |
|---|---|---|---|---|
| Release Approver / Tech Lead | Client, operator | Enforce release gates, approve releases | Delivery speed vs. strict verification | Owns scope, approval policy and project role assignments |
| Developer (Author) | Direct user | Submit candidates, see status quickly | Cannot self-approve; extra steps slow delivery | Creates candidates in projects where they are a member |
| Operations Lead | Operator | Record deployments, roll back safely | Hotfix pressure vs. complete checklist | Can block a deployment or trigger a rollback in their projects |
| End Users / Customer Support | Affected, non-user | Stable service, no broken releases | Frequent releases increase regression risk | None in the portal; affected by its outcomes |

---

## 8. Requirements Elicitation Plan

We will use two complementary techniques. One of them involves direct stakeholder interaction.

**1. Role-player interview (direct interaction).**
A role-player acting as the Release Approver answers prepared questions on these topics:
- the current approval practice;
- required checks;
- who may approve and in which projects;
- what happens after a failed deployment.

We will record the questions, answers, open questions and assumptions in `docs/elicitation/interview-01.md`.

**2. Scenario analysis.**
We will walk through concrete release situations:
- a normal release;
- a release with a failed check;
- a self-approval attempt;
- an approval attempt by someone outside the project;
- a rollback after a failed deployment.

Each walkthrough is used to find missing rules, exceptions and ambiguous terms.

Findings become requirement candidates first. A candidate becomes an approved requirement only after it is reviewed with the client role-player. If a question cannot be answered, we log it as an open question with an explicit assumption instead of inventing an answer.

---

## 9. Candidate Requirements

- **REQ-01 (checklist gate):** The system shall reject approval of a release candidate when any required checklist item is not PASSED.
- **REQ-02 (approver eligibility):** The system shall accept an approval only from a user who holds the APPROVER role in the release candidate's project and who is not the author of the release candidate.
- **REQ-04 (deployment gate):** The system shall reject recording a deployment for a release candidate that is not in the APPROVED state.

The remaining baseline rules are:

- **REQ-03:** Only defined state transitions are allowed.
- **REQ-05:** Only a DEPLOYED release candidate can be rolled back, the rollback requires a non-blank reason, and it is recorded in the audit history.

All requirements will be specified in the SRS with ID, statement, classification, source, rationale, priority, dependencies, status, version and verification method.

---

## 10. Preliminary Scenario — Approval Blocked by a Failed Check

**Initial state:**

- Project "Payments App" has the following members:
  - `dev-01` (DEVELOPER)
  - `lead-01` (APPROVER)
  - `ops-01` (OPERATIONS)
- Release candidate `v2.3.0` of this project, authored by `dev-01`, is in READY_FOR_APPROVAL.
- Its checklist shows unit tests PASSED, code review PASSED and security scan FAILED.

**Normal flow:**

1. `lead-01` requests approval of `v2.3.0`.
2. The system confirms that `lead-01` is an eligible approver for this project.
3. The system checks the required checklist items.

**Exception:** Because the security scan is FAILED, the system rejects the approval and returns the name of the failing item. The candidate stays in READY_FOR_APPROVAL, and no approval record is created.

**Continuation:**

1. The developer fixes the issue.
2. The security scan result is updated to PASSED.
3. `lead-01` requests approval again.
4. The candidate moves to APPROVED, and the approval is recorded with approver and timestamp.

**Final state:** `v2.3.0` is APPROVED, with one approval record by `lead-01` and an audit entry for each change.

---

## 11. Example of a Testable Rule (REQ-02)

**Common precondition:** Release candidate `v2.3.0` belongs to project "Payments App", is authored by `dev-01`, has all required checklist items PASSED and is in READY_FOR_APPROVAL. User `lead-02` is an APPROVER in project "Mobile App" but is not a member of "Payments App".

| Case | When | Then |
|---|---|---|
| 1. Eligible approver | `lead-01` (APPROVER in Payments App) approves | Approval accepted; status becomes APPROVED; one approval record created |
| 2. Self-approval | `dev-01` (author) approves | Rejected with an authorization error; status stays READY_FOR_APPROVAL; no approval record |
| 3. Wrong role | `ops-01` (OPERATIONS in Payments App) approves | Rejected with an authorization error; nothing changes |
| 4. Other project | `lead-02` (APPROVER only in Mobile App) approves | Rejected with an authorization error; nothing changes |
| 5. No identity | Request without a user identity | Rejected; nothing changes |

Each case becomes one automated test. Cases 2–5 must leave the release candidate and the approval records exactly as they were.

---

## 12. Anticipated Change Challenge

**Topic 12 change challenge (CHG-01):** A release candidate that contains a data migration shall require approvals from two distinct eligible approvers before it can be deployed. Each approver must hold the APPROVER role in the release candidate's project and must not be its author; the same person approving twice counts once.

This change modifies an already implemented approval rule. It will therefore be handled through revised acceptance criteria, updated tests and regression results.

Any further change will be accepted only when it comes from client feedback or the instructor, and it will be recorded in the change log with its requester and reason. We do not plan changes in advance.

---

## 13. Initial Risk Register

The register is reviewed at every weekly checkpoint. Status changes are recorded in the final report's risk table.

| ID | Risk | Early warning sign | Owner | Likelihood / Impact | Mitigation |
|---|---|---|---|---|---|
| RSK-01 | The compressed schedule (about three weeks of implementation) leads to scope creep | New feature ideas enter the board; a card stays In Progress for more than 3 days | Seda | High / High | Freeze the 5-capability MVP; load memberships from seed data instead of building management screens; defer extras explicitly |
| RSK-02 | Repository setup is on the critical path and delays all coding | `main` has no build and CI by December 10 | Seda | Medium / High | Pair on the initial setup; other members continue with proposal, SRS and board work in parallel |
| RSK-03 | Tests are written after the code instead of test-first | A pull request without a Red commit or without failure output | Ebru | Medium / High | PR template requires Red and Green commit hashes; reviewers reject PRs without them |
| RSK-04 | TDD evidence is lost through squash merges or rebases | Red commits are missing from the `main` history | Seda | Medium / High | Merge commits only (no squash); tag each Red revision (`tdd-red-xx`) |
| RSK-05 | Requirements and code drift apart (IDs, state names, role names) | An enum or test name does not match the SRS | Zeynep | Medium / Medium | One ID scheme (REQ-xx) across branches, commits, tests and SRS; names fixed in the glossary; traceability matrix |
| RSK-06 | Concurrent approvals leave an inconsistent state (e.g., two approvals at the same moment, or the same approver counted twice after CHG-01) | Duplicate approval records in tests | Ebru | Medium / Medium | Unique constraint on (release, approver); optimistic locking on the release; a dedicated concurrency test |
| RSK-07 | The requirement change breaks existing approval behavior unexpectedly | Previously passing tests fail after CHG-01 | Ebru | High / Medium | Full regression in CI; list intentionally replaced tests; update acceptance criteria first |
| RSK-08 | Setup works only on the author's machine | The independent setup attempt fails | Seda | Medium / Medium | Docker Compose, synthetic seed data, one-command reset; independent setup by another member |
| RSK-09 | Client feedback is unavailable when needed | A question stays unanswered for more than 3 days | Zeynep | Medium / Medium | Fixed weekly feedback slot; log open questions with explicit assumptions |
| RSK-10 | A member is unavailable (exam period, illness) near the end of December | Cards of one member stop moving | Zeynep | Medium / High | Small cards; each item already reviewed by a second member who can continue it; evidence logged on the day of merge |
| RSK-11 | Branch protection cannot be enforced on a private repository with a free account | Protection settings are unavailable in GitHub | Seda | High / Low | Use GitHub Pro via the Student Developer Pack, or document and follow an explicit team policy as the course allows |

---

## 14. Technology Stack and Toolchain

| Capability | Choice | Purpose |
|---|---|---|
| Language and framework | Java 21, Spring Boot (Web, JPA, Actuator) | REST API and business rules |
| Build | Maven | Repeatable build and test command (`mvn verify`) |
| Unit and integration tests | JUnit 5, Spring Boot Test, MockMvc | TDD, integration and API-level acceptance tests |
| Coverage | JaCoCo | Core business logic line coverage (target ≥ 80%) |
| Database | H2 (dev/test) | Persistence with synthetic seed data |
| Version control | Git, GitHub | Short-lived branches, pull requests, peer review |
| CI | GitHub Actions (pipeline as code) | Build, test and publish results on every shared change |
| Packaging and test deployment | Docker, Docker Compose | Reproducible delivery, versioned image, rollback to previous version |
| Work management | GitHub Projects | Kanban board, WIP limits, history |
| Documentation | Versioned Markdown in the repository (`docs/`) | SRS, decisions, reviews, setup guide |

---

## 15. Feedback and Independent Review

- **Weekly feedback:** A role-player acting as the Release Approver will review progress once a week. Each session's date, participants, findings and decisions are logged in `docs/client-feedback-log.md`.
- **Independent requirements review:** At least one review of the SRS by someone outside the team (the instructor, another team, or an agreed role-player). Issues found and decisions taken will be recorded.
- **Use of AI assistance:** Any use of generative AI will be recorded in `docs/ai-usage-log.md` with its purpose, the adopted output, how it was verified and what was corrected.
