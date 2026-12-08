\# Kanban Workflow Policies \& Definition of Done (DoD)



\## 1. Workflow Columns \& Explicit Policies

Our Kanban board (`Release Readiness Kanban`) visualizes the end-to-end delivery flow across five stages:



| Column | WIP Limit | Entry Policy (Pull Criteria) | Exit Policy (Completion Criteria) |

| :--- | :--- | :--- | :--- |

| \*\*Backlog\*\* | None | Derived from SRS requirements, client feedback, or defect logs. | Clarified with a unique Requirement/Task ID and clear Acceptance Criteria. |

| \*\*Ready\*\* | None | Prioritized by the team; dependencies resolved; ready to be pulled. | Pulled by an available team member with capacity under the WIP limit. |

| \*\*In Progress\*\* | \*\*3\*\* (Max 1 per member) | Assigned to a single owner; short-lived feature branch created from `main`. | Red–Green–Refactor unit tests implemented; local `mvn test` passes; PR opened. |

| \*\*Review\*\* | \*\*2\*\* | Pull Request opened with TDD commit hashes and description; GitHub Actions CI is green. | Reviewed with substantive feedback by at least 1 peer; all review comments resolved. |

| \*\*Done\*\* | None | PR merged into `main` (preserving commit history); Definition of Done fully satisfied. | Final state for the work item. |



\## 2. Work Item Definition

Each Kanban card represents an atomic, deliverable unit of work linked to a Requirement ID (`REQ-XX`), Setup task (`SETUP-XX`), Process task (`PROC-XX`), or Defect (`DEF-XX`). Every card must include an assignee, a brief description, and verifiable Acceptance Criteria before entering `In Progress`.



\## 3. Blocked Work Policy

\- If a work item cannot proceed due to a technical dependency, unclear requirement, or environment issue, it is immediately flagged with a \*\*`Blocked`\*\* label.

\- The owner documents the root cause in the card comments on the same day.

\- Blocked items take highest priority during daily team check-ins and must be resolved or escalated within 24 hours.

\- \*\*WIP Limit Breach Handling:\*\* If `In Progress` or `Review` exceeds its WIP limit, team members stop pulling new items from `Ready` and swarm on reviewing or unblocking active items first.



\## 4. Flow Metrics \& Cycle Time Measurement

\- \*\*Cycle Time:\*\* Measured from the exact timestamp a work item moves from `Ready` into \*\*`In Progress`\*\* until it enters \*\*`Done`\*\*.

\- \*\*Work Item Age:\*\* Tracked for all cards currently in `In Progress` and `Review` to detect bottlenecks early.

\- \*\*Throughput:\*\* Number of work items moved to `Done` per week.



\## 5. Definition of Done (DoD) vs. Release Readiness

\### Definition of Done (Work Item Level)

A work item is considered \*\*Done\*\* only when all of the following conditions are met:

1\. All Acceptance Criteria defined on the card are satisfied.

2\. Core business rules are implemented using TDD (Red–Green–Refactor commits preserved) with at least 80% line coverage in core logic.

3\. All unit, integration, and acceptance tests pass (`mvn test`).

4\. GitHub Actions CI pipeline passes on the Pull Request.

5\. At least one peer has completed a meaningful code/document review and approved the PR.

6\. Relevant documentation (`SRS`, `evidence-index.md`, etc.) is updated and the PR is merged into `main`.



\### Code Completion vs. Release Readiness

\- \*\*Code Completion\*\* means a single feature branch meets the item-level DoD and is merged into `main`.

\- \*\*Release Readiness\*\* means the integrated `main` branch passes full regression and smoke tests (`/actuator/health`), builds cleanly as a versioned Docker container, has updated setup/rollback documentation, and is tagged for deployment (e.g., `v1.0.0`).

