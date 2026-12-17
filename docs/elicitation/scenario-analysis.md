# Elicitation Record SA — Scenario Analysis

**Technique:** Scenario analysis (team walkthrough of concrete release situations)
**Related task:** REQ-BASE-01 (#3)
**Prepared by:** Zeynep (AI-assisted draft, recorded in `docs/ai-usage-log.md`)
**Date:** 2026-12-15
**Status:** Draft — to be reviewed by the team and confirmed with the role-player in INT-01

Each scenario is walked through step by step to find missing rules, exceptions and unclear terms. Findings are requirement candidates. They become approved requirements only after client review.

Common setting for all scenarios:
- Project **Payments App** has members `dev-01` and `dev-02` (DEVELOPER), `lead-01` and `lead-03` (APPROVER), and `ops-01` (OPERATIONS).
- Project **Mobile App** has `lead-02` (APPROVER).

---

## SA-01 — Normal Release

**Steps:**
1. `dev-01` registers `v2.3.0` in Payments App.
2. Checklist results arrive: all four items are PASSED.
3. `dev-01` submits the release for approval.
4. `lead-01` approves it.
5. `ops-01` records the deployment.

**Questions raised:**
- What identifies a release uniquely?
- Can two releases in the same project have the same version?
- Which states does a release pass through?

**Findings:**
- A version must be unique within a project, but the same version string may exist in another project.
- A release needs a defined lifecycle: DRAFT → READY → APPROVED → DEPLOYED.
- Every step must record who did it and when.

**Candidates:** SR-01, SR-04, SR-08, SR-11

---

## SA-02 — Release With a Failed Check

**Steps:**
1. `v2.4.0` has its security scan FAILED and all other items PASSED.
2. `lead-01` tries to approve it.

**Questions raised:**
- Should the approver be told which item failed?
- What about an item that is still PENDING?
- Can the result be corrected later?

**Findings:**
- A PENDING item must block approval exactly like a FAILED item. Only PASSED counts.
- The error must name the item or items that are not PASSED.
- Results may be updated while the release is not yet approved.
- A rejected approval attempt must not change the release or create an approval record.

**Candidates:** SR-02, SR-07

---

## SA-03 — Self-Approval and Out-of-Project Approval

**Steps:**
1. `dev-01` is also given the APPROVER role in Payments App and tries to approve their own `v2.5.0`.
2. `lead-02`, an APPROVER only in Mobile App, tries to approve `v2.5.0`.
3. `ops-01` tries to approve it.

**Questions raised:**
- Does holding the APPROVER role in any project give the right to approve here?
- Does an author with the APPROVER role count?

**Findings:**
- Approval rights must be checked against the release's own project.
- The author can never approve their own release, even when they hold the APPROVER role.
- OPERATIONS and DEVELOPER roles cannot approve.
- All three attempts must fail with an authorization error and change nothing.

**Candidates:** SR-03, SR-13

---

## SA-04 — Two Approvers at the Same Time

**Steps:** `lead-01` and `lead-03` both press "approve" for `v2.6.0` within the same second.

**Questions raised:**
- Can the release end up with two approval records, or be approved twice?

**Findings:**
- Concurrent decisions on the same release must be serialized.
- Exactly one approval succeeds. The other request receives a conflict error because the release is no longer READY.
- No duplicate approval records may exist.

**Candidates:** SR-12

---

## SA-05 — Rollback After a Production Problem

**Steps:**
1. `v2.6.0` is deployed while `v2.5.1` was the previous deployed version.
2. Customer support reports errors.
3. `ops-01` records a rollback of `v2.6.0`.
4. `ops-01` accidentally tries to roll back `v2.6.0` again.
5. `ops-01` tries to roll back `v2.7.0`, which was never deployed.

**Questions raised:**
- What must be known after a rollback?
- What if there is no earlier version?

**Findings:**
- The rollback record must state which earlier version became current again, or that none existed.
- Only a DEPLOYED release can be rolled back, and only once. Steps 4 and 5 must fail with a conflict error.
- Only OPERATIONS members of the project can record deployments and rollbacks.

**Candidates:** SR-05, SR-06, SR-10

---

## Terms Clarified

Release candidate, eligible approver, required checklist item, deployed version, rolled back. All of these are defined in the SRS glossary.

## Open Questions Passed to INT-01

- Is a rejected release final, or can it be resubmitted? → INT-01 Q10
- Is there any emergency path to deploy without approval? → INT-01 Q11
- Should results be frozen after approval? → INT-01 Q6
