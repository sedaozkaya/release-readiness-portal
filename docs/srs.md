# Software Requirements Specification (SRS)
## Release Readiness and Deployment Approval Portal

| | |
|---|---|
| Course | Software Engineering Semester Project (Fall 2026), Topic 12 |
| Version | 0.4 (baseline + CHG-01, confirmed with the client in INT-01) |
| Owner | Zeynep |
| Reviewers | Seda, Ebru |
| Kanban task | REQ-BASE-01 (#3) |
| Status | Baseline. Requirements confirmed in interview INT-01 (2026-12-28) are *Approved*; merged ones are *Implemented*. Change CHG-01 is applied (SR-15); CHG-02 is recorded but deferred (`docs/change-log.md`). |

---

## At a Glance

**What the system does:** A team uses the portal to decide whether a new version of their software (a *release candidate*) may go live. The portal checks the rules, records every decision and keeps the history.

**The life of a release candidate:**

```
DRAFT ──submit──▶ READY
READY ──approve──▶ APPROVED                       (no data migration)
READY ──approve──▶ PENDING_SECOND_APPROVAL ──approve (another approver)──▶ APPROVED   (data migration)
READY or PENDING_SECOND_APPROVAL ──reject──▶ REJECTED
APPROVED ──deploy──▶ DEPLOYED ──rollback──▶ ROLLED_BACK
```

**The seven main rules:**

1. Every release candidate belongs to one project and has a unique version number in that project.
2. A release candidate can be approved only if all required checks have passed.
3. Only an approver of that project can approve, and never the person who wrote the release.
4. A release candidate can only move along the arrows above. Any other move is refused.
5. Only an approved release candidate can be deployed.
6. Only a deployed release candidate can be rolled back, and only with a written reason.
7. A release candidate with a data migration needs approvals from two different approvers (change CHG-01).

---

## 1. About This Document

### 1.1 Purpose

This document lists what the portal must do. When code, tests, diagrams or reports disagree about a name or a rule, this document decides.

### 1.2 Scope

**Inside the system:**
- projects and their members' roles;
- release candidates and their checklists;
- approvals, deployments and rollbacks;
- the history of every action.

**Simulated (not real):**
- CI results are typed in through the API or loaded from sample data.
- Deployments are only recorded; nothing is really deployed.
- Users are identified by a request header, not by a real login.

See `docs/proposal.md` (sections 4–6) for the full system boundary and the features we postponed.

### 1.3 How to Read the Requirements

- **"shall"** means the requirement is mandatory.
- **ID prefixes:**
  - **UR** = user requirement (what a person can do);
  - **SR** = system requirement (exactly what the system does);
  - **ORG** = how the team works;
  - **NFR** = quality target (speed, reliability, usability, setup).
- **REQ-xx** are the task names on the Kanban board. Section 13 shows which SR belongs to which REQ.
- Every UR and SR has a **details line** with the fields the course requires: type, source, reason, priority, depends on, status, version, how it is tested.
- **Priority:**
  - *Must* — the system is useless without it;
  - *Should* — important;
  - *Could* — nice to have.
- **Status:**
  - *Proposed* — written, not yet confirmed by the client;
  - *Approved* — confirmed;
  - *Implemented* — merged with passing tests;
  - *Revised* — changed through the change log.

### 1.4 Sources

- `docs/proposal.md` (v0.5)
- `docs/elicitation/scenario-analysis.md` (scenario walkthroughs SA-01…SA-05)
- `docs/elicitation/interview-01.md` (client interview INT-01, done 2026-12-28)
- `docs/change-log.md` (requirement changes CHG-01, CHG-02)
- `docs/kanban-policy.md`
- Course project guide, Topic 12 description ("Topic 12 brief")
- I. Sommerville, *Software Engineering*, Chapter 4

---

## 2. Words We Use

| Word | Meaning |
|---|---|
| Project | A product with its own team. Every release candidate belongs to exactly one project. |
| Role | What a user may do in one project: `DEVELOPER`, `APPROVER` or `OPERATIONS`. A user can have different roles in different projects, or no role at all. |
| Release candidate | A new version of a project that is waiting to be approved, deployed or rolled back. |
| Author | The person who created the release candidate. |
| Eligible approver | A user who is an `APPROVER` in the release candidate's project and is not its author. |
| Checklist item | One check for a release candidate (for example "security scan"). Its result is `PASSED`, `FAILED` or `PENDING`. |
| Required item | A checklist item marked `required`. It must be `PASSED` before approval. Sample data gives every release candidate four required items: "unit tests", "code review", "security scan", "smoke test". |
| Audit entry | A permanent record of one successful action: who did it, what, the state before and after, when, and any comment or reason. |
| Data migration flag | Marks a release candidate that changes the database. Since v0.4 (CHG-01) such a release needs approvals from two different approvers (SR-15). |

---

## 3. Who Uses the System

| Role | Uses the portal? | What they care about |
|---|---|---|
| Developer (author) | Yes | Create release candidates, record check results, send them for approval |
| Release Approver / Tech Lead | Yes | Approve or reject release candidates of their projects |
| Operations Lead | Yes | Record deployments and rollbacks |
| End users / customer support | No (affected) | No broken version reaches them |

More detail on goals and conflicts: `docs/proposal.md`, section 7.

---

## 4. What Users Can Do (User Requirements)

**UR-01 — Create a release candidate**
A developer shall be able to create a release candidate in a project they belong to, with its version, source commit, change summary and data migration flag.
> User / Functional · Source: Topic 12 brief, SA-01 · Reason: every release must start as a tracked record · Must · Depends on: — · Proposed · v0.1 · Tested by: acceptance test

**UR-02 — Record check results**
A project member shall be able to record the result of each check of a release candidate.
> User / Functional · Source: Topic 12 brief, SA-02 · Reason: readiness must be based on recorded results, not on a chat message · Must · Depends on: UR-01 · Approved (INT-01) · v0.1 · Tested by: integration test

**UR-03 — Approve or reject**
An approver of a project shall be able to approve or reject a release candidate of that project after it has been sent for approval.
> User / Functional · Source: Topic 12 brief, SA-02, SA-03 · Reason: approval is the main gate · Must · Depends on: UR-02 · Approved (INT-01) · v0.1 · Tested by: TDD unit tests, acceptance test

**UR-04 — Record a deployment**
An operations member of a project shall be able to record that an approved release candidate was deployed.
> User / Functional · Source: Topic 12 brief, SA-01 · Reason: deployments must be traceable and must follow approval · Must · Depends on: UR-03 · Approved (INT-01) · v0.1 · Tested by: TDD unit tests, integration test

**UR-05 — Record a rollback**
An operations member of a project shall be able to record that a deployed release candidate was rolled back, and why.
> User / Functional · Source: Topic 12 brief, SA-05 · Reason: after an incident the team must know what was rolled back, by whom and why · Must · Depends on: UR-04 · Approved (INT-01) · v0.1 · Tested by: TDD unit tests, acceptance test

**UR-06 — See the history**
A project member shall be able to see all release candidates of the project and everything that happened to each one.
> User / Functional · Source: proposal section 3 (problem 4), SA-01 · Reason: the team must answer "what went live, who approved it, when was it rolled back" without searching chat logs · Should · Depends on: UR-01…UR-05 · Approved (INT-01) · v0.1 · Tested by: acceptance test

---

## 5. What the System Must Do (System Requirements)

**Common rules for all SRs:**
- A refused request never changes any stored data.
- Error codes have the same meaning everywhere (section 12.2):
  - **400** — wrong input
  - **403** — not allowed
  - **404** — not found
  - **409** — not possible in the current state
  - **422** — checks not passed

### SR-01 — Create a release candidate *(UR-01)*

The system shall create a release candidate with project, version, source commit, change summary, data migration flag and author. The new release candidate starts in `DRAFT`.

**Rules:**
- The version must look like `MAJOR.MINOR.PATCH` (for example `2.3.0`), otherwise **400**.
- The same version cannot exist twice in one project → **409**. Another project may use the same version.
- The author must be a `DEVELOPER` in the project, otherwise **403**.

**Example:** `dev-01` (DEVELOPER in Payments App) creates `v2.3.0` → it exists in `DRAFT`. Creating `v2.3.0` again in Payments App → 409.

> System / Functional · Source: UR-01, SA-01 · Reason: starts the tracked record · Must · Depends on: SR-13 · Proposed · v0.1 · Tested by: unit test, integration test

### SR-02 — No approval without passed checks *(REQ-01)*

The system shall refuse to approve a release candidate if any required checklist item is not `PASSED`.

**Rules:**
- `FAILED` and `PENDING` both block approval → **422**.
- The answer names every required item that is not `PASSED`.
- An empty or missing checklist also blocks approval → **422**.
- Optional (not required) items never block approval.

**Example:** `v2.3.0` is `READY`; "security scan" is `FAILED`, everything else `PASSED`. `lead-01` approves → 422 naming "security scan". The state stays `READY`; no approval is recorded.

> System / Functional · Source: Topic 12 brief ("required checks must pass before approval"), SA-02 · Reason: stops unverified releases · Must · Depends on: SR-07 · Implemented (PR #18), confirmed in INT-01 · v0.2 · Tested by: TDD unit tests (TDD-1), integration test

### SR-03 — Only eligible approvers can approve *(REQ-02)*

The system shall accept an approval only from a user who is an `APPROVER` in the release candidate's project and is not its author.

**Rules:** each of these is refused with **403**:
- the author tries to approve, even if they also have the `APPROVER` role;
- a `DEVELOPER` or `OPERATIONS` member tries to approve;
- an `APPROVER` of a different project tries to approve;
- the request has no user identity.

**Example:** see proposal section 11, cases 1–5.

> System / Functional · Source: Topic 12 brief ("the author may not be the sole approver"), proposal section 9, SA-03 · Reason: stops self-approval and approvals from outside the project · Must · Depends on: SR-13 · Implemented (PR #20) · v0.1 · Tested by: TDD unit tests (TDD-2), integration test, acceptance test

### SR-04 — Only allowed state changes *(REQ-03)*

The system shall change the state of a release candidate only along the arrows in section 8. Any other change is refused.

**Rules:**
- A move that is not allowed from the current state → **409**. The answer includes the current state, and nothing changes.
- `REJECTED` and `ROLLED_BACK` are final. Nothing can be done after them.

**Example:** `v2.3.0` is already `DEPLOYED`. `lead-01` tries to approve it → 409 with current state `DEPLOYED`; nothing changes.

> System / Functional · Source: Topic 12 brief ("state transitions are controlled"), SA-01, SA-05 · Reason: one predictable path for every release · Must · Depends on: — · Implemented (PR #24), revised by CHG-01 (PR #28) · v0.4 · Tested by: TDD unit tests (TDD-3), state-transition test matrix

### SR-05 — No deployment without approval *(REQ-04)*

The system shall record a deployment only for an `APPROVED` release candidate and only by an `OPERATIONS` member of its project. The state then becomes `DEPLOYED`.

**Rules:**
- Any state other than `APPROVED` → **409**.
- A user who is not `OPERATIONS` in the project → **403**.

**Example:** `v2.4.0` is `READY`. `ops-01` tries to deploy it → 409; the state stays `READY`; no deployment is recorded.

> System / Functional · Source: Topic 12 brief, SA-01 · Reason: nothing goes live without approval · Must · Depends on: SR-04 · Implemented (PR #26), confirmed in INT-01 · v0.1 · Tested by: TDD unit tests (TDD-4), integration test, acceptance test

### SR-06 — Rollback only after deployment, with a reason *(REQ-05)*

The system shall record a rollback only for a `DEPLOYED` release candidate, only by an `OPERATIONS` member of its project, and only with a reason. The state then becomes `ROLLED_BACK`.

**Rules:**
- A missing, empty or spaces-only reason → **400**. A reason longer than 500 characters → **400**.
- Any state other than `DEPLOYED` → **409**. This includes rolling back the same release twice.
- A user who is not `OPERATIONS` in the project → **403**.

**Example:** `v2.6.0` is `DEPLOYED`. `ops-01` rolls it back with the reason "Payment errors after release" → state `ROLLED_BACK`, with a rollback record (who, when, why). A second rollback → 409.

> System / Functional · Source: Topic 12 brief ("rollback records"), SA-05, decision D-05 · Reason: rollbacks must be controlled and explained · Must · Depends on: SR-04, SR-05 · Implemented (PR #25, #27) · v0.1 · Tested by: TDD unit tests (TDD-5), acceptance test

### SR-07 — Checklist items *(UR-02)*

The system shall keep a list of checklist items for each release candidate. Each item has a name, a result (`PASSED`, `FAILED` or `PENDING`) and a `required` flag. New items start as `PENDING`. Any project member may update a result while the release candidate is `DRAFT` or `READY`.

**Rules:**
- An unknown item or an invalid result → **400**.
- A user who is not a project member → **403**.
- Any state other than `DRAFT` or `READY` → **409**. Results are frozen after a decision.

> System / Functional · Source: UR-02, SA-02 · Reason: the evidence must be complete and editable until a decision is made · Must · Depends on: SR-01 · Approved (INT-01) · v0.1 · Tested by: unit test, integration test

### SR-08 — Send for approval *(UR-03)*

The system shall let the author move a release candidate from `DRAFT` to `READY`.

**Rules:**
- Anyone other than the author → **403**.
- Any state other than `DRAFT` → **409**.
- Checklist results are **not** checked here; they are checked at approval (decision D-03).

> System / Functional · Source: UR-03, SA-01 · Reason: approvers only see what the author says is ready · Must · Depends on: SR-01, SR-04 · Proposed · v0.1 · Tested by: unit test

### SR-09 — Reject *(UR-03)*

The system shall let an eligible approver (SR-03) move a release candidate from `READY` to `REJECTED`, with a reason.

**Rules:**
- An empty reason → **400**.
- A user who is not an eligible approver → **403**.
- Any state other than `READY` → **409**.
- A rejected release candidate cannot be sent again; the team creates a new version instead (to be confirmed in INT-01, question 10).

> System / Functional · Source: UR-03, INT-01 Q10 (to be confirmed) · Reason: a clear, recorded "no" · Should · Depends on: SR-03, SR-04 · Proposed · v0.1 · Tested by: unit test, integration test

### SR-10 — Remember which version is live again *(UR-05)*

When a release candidate is rolled back, the system shall record which earlier version of the same project is live again (the one deployed most recently before it), or "none" if there was none.

> System / Functional · Source: SA-05, proposal section 3 (problem 3) · Reason: after a rollback the team must know what is live · Could · Depends on: SR-06 · Proposed · v0.1 · Tested by: unit test

### SR-11 — Keep a history *(UR-06)*

The system shall write a permanent audit entry for every successful action: creating a release candidate, changing its state, and recording a check result, approval, deployment or rollback.

**Rules:**
- Each entry stores who, what, state before, state after, when (UTC) and the comment or reason.
- Refused requests create no entry.
- Entries can never be edited or deleted.

> System / Functional · Source: proposal section 3 (problem 4), SA-01 · Reason: the reliable history the client is missing today · Should · Depends on: SR-01…SR-09 · Approved (INT-01) · v0.1 · Tested by: integration test

### SR-12 — Two requests at the same time *(REQ-03)*

If two requests try to change the same release candidate at the same moment, the system shall let at most one of them succeed. The others get **409**. There must never be duplicate approvals, deployments or rollbacks.

> System / Functional · Source: SA-04, proposal risk RSK-06 · Reason: no double approvals, no deployment racing a rejection · Should · Depends on: SR-04 · Proposed · v0.1 · Tested by: concurrency integration test

### SR-13 — Know who is calling *(all URs)*

The system shall read the caller's identity from the `X-User-Id` header and check permissions using the caller's role in the release candidate's project.

**Rules:**
- A missing or empty header → **403** (decision D-04).
- An unknown release candidate → **404**.

> System / Functional · Source: proposal section 4, SA-03 · Reason: every rule depends on who is calling and in which project · Must · Depends on: — · Implemented for approval (PR #20) · v0.1 · Tested by: integration test

### SR-14 — Show the history *(UR-06)*

The system shall return all release candidates of a project, newest first, each with its state, checklist, approval, deployment, rollback and audit entries. A user who is not a member of the project → **403**.

> System / Functional · Source: UR-06 · Reason: supports incident investigation · Should · Depends on: SR-11 · Approved (INT-01) · v0.1 · Tested by: acceptance test

### SR-15 — Second approval for data-migration releases *(REQ-06, CHG-01)*

The system shall require two approvals from two different eligible approvers for a release candidate whose data migration flag is set. After the first approval the state becomes `PENDING_SECOND_APPROVAL`; after the second it becomes `APPROVED`.

**Rules:**
- Both approvers must pass SR-03 (approver of the project, not the author) and the checklist gate SR-02.
- The first approver cannot also give the second approval → **403**; the state stays `PENDING_SECOND_APPROVAL`.
- A release candidate without a data migration still needs only one approval.
- The API answer shows the real state after each approval.

**Example:** `v3.0.0` has a data migration and is `READY`. `lead-01` approves → `PENDING_SECOND_APPROVAL`. `lead-01` approves again → 403. `lead-02` approves → `APPROVED`.

> System / Functional · Source: instructor Change Challenge (issue #12), CHG-01 · Reason: a data migration is hard to undo, so one person must not push it alone · Must · Depends on: SR-02, SR-03, SR-04 · Implemented (PR #28) · v0.4 · Tested by: TDD unit tests (TDD-6, `SecondApprovalServiceTest`), integration test (`ApprovalIntegrationTest`)

---

## 6. How the Team Works (Organizational Requirements)

These are rules for the team, not features of the product.

| ID | Rule | Source | Checked by |
|---|---|---|---|
| ORG-01 | Every change reaches `main` through a pull request reviewed and approved by another team member. | Course guide section 6 | Branch protection, PR history |
| ORG-02 | A pull request is merged only when CI (build, tests, coverage report) is green. | Course guide section 8 | `.github/workflows/ci.yml`, run history |
| ORG-03 | Business rules are written test-first (Red → Green → Refactor). Red commits are kept: no squash merge, and failure output is saved in `docs/tdd-evidence/`. | Course guide section 7 | Commit history, evidence files |
| ORG-04 | Only sample (synthetic) data is used. No passwords or keys are committed. | Course guide section 6 | Repository review, `.env.example` |
| ORG-05 | At least 80% line coverage for the core business logic. Excluded code is listed. | Course guide section 7 | JaCoCo report |

---

## 7. Quality Targets (Non-Functional Requirements)

Written by Ebru (task DOC-UML-01). Each target says what is measured, the limit, and under which conditions.

| ID | Quality | Requirement | Checked by |
|---|---|---|---|
| NFR-01 | Speed | With 50 sample release candidates and 100 approval/status requests in a row on a local Docker Compose setup, 95% of `/api/releases/**` responses shall take ≤ 300 ms. | Scripted load run |
| NFR-02 | Reliability | 100% of invalid state changes and unauthorized approvals shall be refused with the defined error codes (403, 409, 422), leaving no half-saved or broken data. | Automated boundary and integration tests |
| NFR-03 | Ease of use | A new user, using only the Quick-Start Guide, shall create a release candidate, complete its checklist and approve it on a local setup in ≤ 3 minutes with at most 1 correctable mistake. | Timed session with one independent tester |
| NFR-04 | Easy setup | A teammate following `SETUP.md` in an empty folder shall build the containers, load the sample data and get `UP` from `/api/health` with `docker compose up` in ≤ 10 minutes. | Independent setup log |

---

## 8. Release Candidate Lifecycle

```
DRAFT ──submit──▶ READY
READY ──approve──▶ APPROVED                       (no data migration)
READY ──approve──▶ PENDING_SECOND_APPROVAL ──approve (another approver)──▶ APPROVED   (data migration)
READY or PENDING_SECOND_APPROVAL ──reject──▶ REJECTED
APPROVED ──deploy──▶ DEPLOYED ──rollback──▶ ROLLED_BACK
```

| # | From | Action | To | Who | Condition | Rule |
|---|---|---|---|---|---|---|
| T1 | — | create | `DRAFT` | DEVELOPER of the project | valid, unique version | SR-01 |
| T2 | `DRAFT` | submit | `READY` | the author | — | SR-08 |
| T3 | `READY` | approve | `APPROVED` | eligible approver | release without data migration; all required items `PASSED` | SR-02, SR-03 |
| T3a | `READY` | approve | `PENDING_SECOND_APPROVAL` | eligible approver | data migration release; all required items `PASSED` | SR-15 |
| T3b | `PENDING_SECOND_APPROVAL` | approve | `APPROVED` | eligible approver who is not the first approver | all required items `PASSED` | SR-15 |
| T4 | `READY` | reject | `REJECTED` | eligible approver | a reason is given | SR-09 |
| T4b | `PENDING_SECOND_APPROVAL` | reject | `REJECTED` | eligible approver | a reason is given | SR-09, SR-15 |
| T5 | `APPROVED` | deploy | `DEPLOYED` | OPERATIONS of the project | — | SR-05 |
| T6 | `DEPLOYED` | rollback | `ROLLED_BACK` | OPERATIONS of the project | a reason is given | SR-06 |

- **Final states:** `REJECTED` and `ROLLED_BACK`.
- **Every other move is refused with 409** (SR-04).
- **About `PENDING_SECOND_APPROVAL`:** added by change CHG-01 in v0.4 (T3a, T3b, T4b). Before v0.4 the state existed in the code but no arrow led to it.

---

## 9. Detailed Specifications

### FS-01 — Approve a Release Candidate

| Field | Details |
|---|---|
| Function | `approve(releaseId, approverId, comment)` |
| What it does | Checks who is approving, the state and the checklist. If all are fine, records the approval and moves the release candidate to `APPROVED`, or to `PENDING_SECOND_APPROVAL` after the first approval of a data-migration release (SR-15). |
| Inputs | `releaseId` (in the URL) · `approverId` (header `X-User-Id`) · `comment` (optional, in the body) |
| Called by | `POST /api/releases/{id}/approve` |
| Outputs | Approval record (id, release, approver, time) and the new state `APPROVED` |
| Stored in | Database; one new audit entry; JSON answer with HTTP 200 |
| Before | State is `READY`, or `PENDING_SECOND_APPROVAL` and the caller is not the first approver |
| After | State is `APPROVED` (or `PENDING_SECOND_APPROVAL` after a first approval of a data-migration release); exactly one new approval record; one new audit entry (SR-11, not yet implemented) |
| Order of checks | 1) release exists → 2) caller is an eligible approver → 3) not the first approver giving the second approval → 4) state allows the move → 5) checklist passed |
| Errors | 404 unknown release · 403 not an eligible approver, no identity, or the first approver approving again · 409 not `READY` / `PENDING_SECOND_APPROVAL`, or another request won the race · 422 checklist not passed (lists the items) |
| On error | Nothing changes |

### FS-02 — Roll Back a Release Candidate

| Field | Details |
|---|---|
| Function | `rollback(releaseId, operatorId, reason)` |
| What it does | Records that a deployed release candidate was rolled back and moves it to `ROLLED_BACK`. |
| Inputs | `releaseId` (in the URL) · `operatorId` (header `X-User-Id`) · `reason` (in the body, 1–500 characters after removing spaces at both ends) |
| Called by | `POST /api/releases/{id}/rollback` |
| Outputs | Rollback record (who, when, why) and the new state `ROLLED_BACK`. Recording which version is live again (SR-10) is not implemented yet. |
| Stored in | Database; one new audit entry; JSON answer with HTTP 200 |
| Before | State is `DEPLOYED` |
| After | State is `ROLLED_BACK` (final); exactly one rollback record; the earlier deployment record is kept |
| Errors | 404 unknown release · 403 not `OPERATIONS` in the project or no identity · 400 reason missing, empty or too long · 409 not `DEPLOYED` (also a second rollback) |
| On error | Nothing changes |

---

## 10. Approval Decision Table

Based on Ebru's table (DOC-UML-01). Conditions are checked from top to bottom, in the same order as the code (FS-01). The first condition that fails decides the answer.

| Condition / Result | R1 | R2 | R3 | R4 |
|---|:---:|:---:|:---:|:---:|
| **C1:** Caller is an eligible approver (APPROVER in this project, not the author, identity present) | No | Yes | Yes | Yes |
| **C2:** State is `READY` | – | No | Yes | Yes |
| **C3:** Checklist is not empty and all required items are `PASSED` | – | – | No | Yes |
| **Refuse with 403** | **X** | | | |
| **Refuse with 409** (nothing changes) | | **X** | | |
| **Refuse with 422** (names the items not passed) | | | **X** | |
| **Approve:** state becomes `APPROVED`, one approval record | | | | **X** |

After CHG-01, a data-migration release follows the same checks, plus one more: in `PENDING_SECOND_APPROVAL` the first approver is refused with 403 (FS-01, SR-15). The first approval then gives `PENDING_SECOND_APPROVAL` instead of `APPROVED`.

---

## 11. Scenarios

**Same setup for all three scenarios:**
- Project **Payments App** has these members:
  - `dev-01`, `dev-02` — DEVELOPER
  - `lead-01`, `lead-03` — APPROVER
  - `ops-01` — OPERATIONS
- Project **Mobile App** has `lead-02` — APPROVER.
- Every release candidate has four required items: "unit tests", "code review", "security scan", "smoke test".

### SC-01 — A failed check blocks approval, then the fix gets it approved

**Start:** `v2.3.0` of Payments App, written by `dev-01`, is `DRAFT`. All checks are `PENDING`.

**Normal flow:**
1. The check results come in: "unit tests", "code review" and "smoke test" are `PASSED`; "security scan" is `FAILED`.
2. `dev-01` sends `v2.3.0` for approval. The state becomes `READY`.
3. `lead-01` tries to approve.

**Exception:** the system answers 422 and names "security scan". The state stays `READY`; no approval is recorded.

**Continued:**
1. The problem is fixed and "security scan" becomes `PASSED`.
2. `lead-01` approves again. The state becomes `APPROVED`.

**At the same time:** `dev-02` creates `v2.4.0` in the same project. The two release candidates do not affect each other.

**End:**
- `v2.3.0` is `APPROVED`, with one approval by `lead-01`.
- The history shows: created, four check updates, sent for approval, approved. The refused attempt is not in the history.

### SC-02 — Wrong people try to approve; two approvers click at once

**Start:** `v2.5.0` of Payments App, written by `dev-01`, is `READY`. All required checks are `PASSED`. `dev-01` is also an APPROVER in Payments App.

**Exceptions:** each of these is refused with 403 and changes nothing:
- `dev-01` approves (the author, even though also an APPROVER);
- `ops-01` approves (wrong role);
- `lead-02` approves (APPROVER only in Mobile App);
- a request without a user identity.

**At the same time:** `lead-01` and `lead-03` press "approve" at the same moment. One succeeds; the other gets 409, because the state is no longer `READY` (SR-12).

**End:** `v2.5.0` is `APPROVED` with exactly one approval record.

### SC-03 — Deploy, then roll back after a problem

**Start:** Payments App has these release candidates:
- `v2.5.1` — `DEPLOYED` (yesterday)
- `v2.6.0` — `APPROVED`
- `v2.7.0` — `READY`

**Normal flow:**
1. `ops-01` deploys `v2.6.0`. The state becomes `DEPLOYED`.
2. Customer support reports payment errors.
3. `ops-01` rolls back `v2.6.0` with the reason "Payment errors after release". The state becomes `ROLLED_BACK`.
4. The rollback record says `v2.5.1` is live again.

**Exceptions:**
- `ops-01` tries to deploy `v2.7.0` (not `APPROVED`) → 409.
- `ops-01` sends the rollback with an empty reason → 400; the state stays `DEPLOYED`.
- `dev-01` tries to roll back (not OPERATIONS) → 403.
- `ops-01` rolls back `v2.6.0` a second time → 409.

**At the same time:** while the rollback is processed, `lead-01` tries to approve `v2.6.0` → 409, because it is not `READY`.

**End:**
- `v2.6.0` is `ROLLED_BACK`, with one deployment record and one rollback record (who, when, why, live version `v2.5.1`).
- `v2.7.0` is still `READY`.

---

## 12. Interfaces, Errors, Data and Assumptions

### 12.1 API (JSON over HTTP)

| Method | Address | What it does | Rule |
|---|---|---|---|
| POST | `/api/releases` | Create a release candidate | SR-01 |
| PUT | `/api/releases/{id}/checklist/{item}` | Record a check result | SR-07 |
| POST | `/api/releases/{id}/submit` | Send for approval | SR-08 |
| POST | `/api/releases/{id}/approve` | Approve | SR-02, SR-03, SR-15 |
| POST | `/api/releases/{id}/reject` | Reject with a reason | SR-09 |
| POST | `/api/releases/{id}/deploy` | Record a deployment | SR-05 |
| POST | `/api/releases/{id}/rollback` | Record a rollback with a reason | SR-06, SR-10 |
| GET | `/api/projects/{projectId}/releases` | Show a project's history | SR-14 |
| GET | `/api/health` | Health check | — |

Every request that changes data sends the header `X-User-Id`. Implemented on `main`: approve, deploy, rollback and health. The other endpoints are specified but not built yet.

### 12.2 Error Codes

| Code | Meaning |
|---|---|
| 400 | Wrong input (bad format, missing or empty field) |
| 403 | Not allowed (no identity, or wrong role or project) |
| 404 | Release candidate not found |
| 409 | Not possible in the current state, duplicate version, or another request was faster |
| 422 | Required checks not passed |

Error answers contain `status`, `error` and `message`. Messages never contain passwords or personal data.

### 12.3 Stored Data

A relational database stores the data: H2 (in memory) for development and tests, PostgreSQL 16 when the system runs with Docker Compose (see `docs/SETUP.md`). It stores:
- projects and members;
- release candidates;
- checklist items;
- approvals, deployments and rollbacks;
- audit entries.

### 12.4 Assumptions

| ID | Assumption | To be confirmed by |
|---|---|---|
| A-01 | Projects and members come from sample data; there is no admin screen for them. | Proposal section 6 |
| A-02 | There is one target environment (production). | INT-01 Q11 |
| A-03 | All times are stored in UTC. | — |
| A-04 | There is no emergency way to deploy without approval. | INT-01 Q11 |
| A-05 | A rejected release candidate cannot be sent again. | INT-01 Q10 |
| A-06 | Check results are frozen once the release candidate leaves `READY`. | INT-01 Q6 |

---

## 13. Who Builds What (Traceability)

| Board task | System requirements | User requirement | Card | Owner | Tests |
|---|---|---|---|---|---|
| REQ-01 | SR-02 | UR-03 | #7 | Seda | TDD-1, `ChecklistServiceTest` |
| REQ-02 | SR-03, SR-13 | UR-03 | #8 | Seda | TDD-2, `ApprovalServiceTest`, `ApprovalIntegrationTest`, `ApprovalEligibilityAcceptanceTest` |
| REQ-03 | SR-04, SR-12 | UR-03…UR-05 | #9 | Zeynep | TDD-3, `ReleaseCandidateTransitionTest`, `ApprovalIntegrationTest` |
| REQ-04 | SR-05 | UR-04 | #10 | Zeynep | TDD-4, `DeploymentServiceTest`, `DeploymentIntegrationTest`, `DeploymentGateAcceptanceTest` |
| REQ-05 | SR-06, SR-10 | UR-05 | #11 | Ebru | TDD-5, `RollbackServiceTest`, `RollbackIntegrationTest` |
| REQ-06 | SR-15 (CHG-01), changes SR-04 | UR-03 | #12 | Ebru | TDD-6, `SecondApprovalServiceTest`, `ApprovalIntegrationTest` |
| — | SR-01, SR-07, SR-08, SR-09, SR-11, SR-14 | UR-01, UR-02, UR-03, UR-06 | **no card yet** | **to be assigned** | — |

The full chain (requirement → diagram → code → test → PR → release) is in the final report.

---

## 14. Open Questions

All four were asked in interview INT-01 on 2026-12-28 (`docs/elicitation/interview-01.md`).

| ID | Question | Client's answer | Result |
|---|---|---|---|
| OQ-01 | Can a rejected release be sent again? | Yes, back to draft (Q4) | Kept "final" for this version (INT-01 F-12); proposed for team confirmation |
| OQ-02 | Is there an emergency way to deploy without approval? | No, never (Q10 follow-up) | Closed — confirms SR-05 |
| OQ-03 | What if a check fails after approval? | Cancel the approval and notify the approver (Q8) | Backlog (INT-01 F-09) |
| OQ-04 | Which checks are required? | Tests, security scan, database change review (Q5) | Closed — checklist items stay configurable (D-07) |

---

## 15. Decisions We Made

| ID | Decision | Why |
|---|---|---|
| D-01 | The state "waiting for approval" is called `READY`. The proposal used `READY_FOR_APPROVAL` until v0.4 and was aligned in v0.5. | Same name as the existing code and the decision table. |
| D-02 | `PENDING_SECOND_APPROVAL` was not used up to v0.3; it is used from v0.4 by change CHG-01 (SR-15). | The course wants the change shown as before → after. |
| D-03 | Checks are verified when approving, not when sending for approval. | REQ-01 is an approval rule, and results can still change while waiting. |
| D-04 | A request without a user identity gets 403. | Same as the existing REQ-02 code. |
| D-05 | A rollback reason is required from the start (REQ-05). | Team decision of 2026-12-08; it is not a later change. |
| D-06 | SR-01…SR-06 use the same numbers as the report template and the TDD evidence files (SR-02 checklist, SR-03 approver). New requirements from CHG-01 get new numbers (SR-15 onwards). | One numbering everywhere. |
| D-07 | Checklist items have a free-text name, a result and a `required` flag. | Same as the REQ-01 code (`ChecklistItem`, `ChecklistStatus`). |

---

## 16. Change History

| Version | Date | By | What changed |
|---|---|---|---|
| 0.1 | 2026-12-15 | Zeynep | First baseline draft: 6 UR, 14 SR, 5 ORG, lifecycle, 2 detailed specifications, 3 scenarios, API, traceability. |
| 0.2 | 2026-12-16 | Zeynep, Ebru | Added NFR-01…NFR-04 and the decision table from DOC-UML-01. Decision table follows the code's order of checks; C1 includes the project role. SR-02: an empty checklist also blocks approval (same as REQ-01 code). |
| 0.3 | 2026-12-16 | Zeynep | Rewritten in plain language for easier reading; added "At a Glance". No requirement changed. |
| 0.4 | 2026-12-28 | Zeynep | Applied CHG-01: new SR-15, lifecycle arrows T3a, T3b, T4b, FS-01, decision table note, glossary and API table updated, decision D-02 updated. Statuses updated after INT-01 and merged PRs (#18, #24–#28). Open questions answered from INT-01. CHG-02 recorded in the change log but deferred. |

Requirement changes after this baseline are recorded in `docs/change-log.md` (CHG-xx) and appear here as a new version.
