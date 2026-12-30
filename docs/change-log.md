# Requirement Change Log

Owner: Zeynep | Related task: VAL-01 (#14)

Every change to the SRS baseline (v0.3) is recorded here with its source, impact and decision. Only changes that came from the instructor or the client are listed; we do not plan changes in advance (proposal, section 13).

## Summary

| ID | Title | Source | Decision | Status |
|---|---|---|---|---|
| CHG-01 | Second independent approval for releases with a data migration | Instructor (Change Challenge, issue #12) | Accepted | Implemented in PR #28 (REQ-06), under review |
| CHG-02 | Approval expires after 7 days | Client role-player, interview INT-01 (Q15) | Accepted, deferred to the next version | Not implemented in this release |
| CHG-03 | Looser roles for small projects | Client role-player, requirements review 2026-12-29 (RV-01, RV-02), INT-01 Q9, Q21 | Deferred to the next version | Not implemented in this release |

---

## CHG-01 — Second independent approval for data-migration releases

| Field | Value |
|---|---|
| Source | Instructor, Change Challenge (issue #12) |
| Request | A release candidate that contains a data migration needs a second approval from a different eligible approver before it can be deployed. |
| Reason | A data migration is hard to undo; one person should not be able to push it to production alone. |
| Affected requirements | SR-03 (approver eligibility), SR-04 (lifecycle), new SR-15 (second approval) |
| Affected code | `ReleaseStatus` (`READY → PENDING_SECOND_APPROVAL → APPROVED`), `ReleaseCandidate.firstApproverId`, `ApprovalService` |
| Affected tests | `SecondApprovalServiceTest` (new), `ReleaseCandidateTransitionTest` |
| Impact on existing behaviour | Releases without a data migration are unchanged. A data-migration release now stops in `PENDING_SECOND_APPROVAL` after the first approval; the same approver cannot give the second approval (403). |
| Client view | In INT-01 (Q14) the client preferred "an approver plus a database owner". The system has no database-owner role (INT-01 OQ-03), so the instructor's version (two different approvers) is kept. |
| Decision | Accepted |
| Implementation | PR #28 by Ebru, TDD: RED `27f2b7a` (tag `tdd-red-06`), GREEN `7bb3e07` |
| Follow-up | After merge: SRS v0.4 adds SR-15, the new lifecycle arrows and updates decision D-02 |

## CHG-02 — Approval expires after 7 days

| Field | Value |
|---|---|
| Source | Client role-player (P1, senior software engineer), interview INT-01, 2026-12-28, question 15 |
| Request | An approved release that has not been deployed within 7 days loses its approval and must be approved again. |
| Reason | An old approval may no longer match the current state of the system (client's answer). |
| Affected requirements | SR-05 (deployment gate), SR-04 (lifecycle: a way back from `APPROVED`) |
| Affected code (if implemented) | `DeploymentService.deployRelease` would check the age of the latest `ApprovalRecord.approvedAt`; the lifecycle would need `APPROVED → READY` |
| Affected tests (if implemented) | `DeploymentServiceTest`, `DeploymentIntegrationTest`, `ReleaseCandidateTransitionTest` |
| Impact | Medium: changes an implemented rule (REQ-04) and the lifecycle; needs a clock that tests can control. |
| Decision | Accepted, deferred to the next version |
| Reason for deferring | The course release is frozen for the final demo; the change touches the lifecycle and the deployment gate, which are already tested and merged. |
| Status | Not implemented. Recorded so the next version can pick it up. |

## CHG-03 — Looser roles for small projects

| Field | Value |
|---|---|
| Source | Client role-player P1, requirements review 2026-12-29 (RV-01, RV-02); also INT-01 Q9 and Q21 |
| Request | In small projects, team members other than APPROVER may approve, and members other than OPERATIONS may deploy. |
| Reason | Small teams do not separate roles; strict roles slow them down. |
| Affected requirements | SR-03, SR-05, SR-13 |
| Affected code (if implemented) | A project-level setting; `ApprovalService.validateApproverEligibility`, `DeploymentService.requireOperationsRole` |
| Affected tests (if implemented) | `ApprovalServiceTest`, `ApprovalEligibilityAcceptanceTest`, `DeploymentServiceTest`, `DeploymentGateAcceptanceTest` |
| Impact | High: changes two implemented authorization rules. The author may still never approve their own release (Topic 12 brief). |
| Open question | RV-01 contradicts the interview answer Q1 (only the project's approvers); see interview-01.md OQ-05. |
| Decision | Deferred to the next version |
| Status | Not implemented. |

---

## Rejected or Deferred Client Requests (from INT-01)

These were raised in the interview but do not change the baseline. Details and reasons: `docs/elicitation/interview-01.md`, section 4.

| Finding | Request | Decision |
|---|---|---|
| F-09 | Cancel approval and notify the approver when a check fails after approval | Backlog (needs notifications) |
| F-10 | Author may self-approve in an emergency | Rejected — Topic 12 brief; keep SR-03 |
| F-11 | Cross-project approval if that team allows it | Deferred with CHG-03 |
| F-12 | Rejected release goes back to draft | Rejected — keep SR-09 |
| F-13 | Anyone in a small team may deploy | Deferred — CHG-03 |
| F-14 | Rollback reason only in production | Rejected — no environments; keep SR-06 |
| F-15 | Rollback reason as a ticket link | Backlog |
| F-16 | Redeploy a rolled-back release | Rejected — keep SR-04 |
| F-18 | Notify a manager on unauthorized attempts | Backlog (needs notifications) |
