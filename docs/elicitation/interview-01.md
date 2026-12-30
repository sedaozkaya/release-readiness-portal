# Elicitation Record INT-01 — Role-Player Interview (Release Approver)

**Technique:** Structured interview by phone (direct stakeholder interaction). The interviewer read each question with its answer options; the participant chose an option or answered in their own words. Two follow-up questions were asked the same day.
**Related task:** REQ-BASE-01 (#3), VAL-01 (#14)
**Status:** Done — answers recorded as given

| Field | Value |
|---|---|
| Date | 2026-12-28 |
| Participant | P1 — senior software engineer, acting as Release Approver / Tech Lead of the simulated client. Name withheld at the participant's request. |
| Interviewer | Zeynep |
| Channel | Phone |
| Recording | Written notes only (no audio) |
| Questions | 21 (19 multiple choice, 2 open) + 2 follow-ups |

> Rule: This record contains what the participant said. Questions not answered are marked "Unanswered". Our comparison with the SRS is kept separate, in the Findings section.

---

## 1. Answers

### A. Approval authority

| # | Question | Answer |
|---|---|---|
| 1 | Who may approve a release? | Only members with the approver role in that project |
| 2 | May the author approve their own release? | Only in an emergency, with a written justification |
| 3 | May an approver of another project approve this project's release? | Only if that project's team allows it |
| 4 | What happens to a rejected release? | It goes back to draft and can be resubmitted after fixes |

### B. Checklist

| # | Question | Answer |
|---|---|---|
| 5 | Which checks are required before approval? (multiple) | Tests (unit + integration), security scan, database change review |
| 6 | What if a required check has not passed (failed or still pending)? | The team gets a warning that states the urgency; a failed check writes an error log entry, a pending check writes a warning log entry. **Follow-up:** approval must be blocked. |
| 7 | Can a release with no checks be approved? | No, at least one check is required |
| 8 | What if a check result changes after approval (e.g. a test fails later)? | Both: the approval is cancelled and the release waits for approval again, **and** the approver is notified |

### C. Deployment and rollback

| # | Question | Answer |
|---|---|---|
| 9 | Who may deploy an approved release? | In small projects team members are not separated much; in large work, the Operations team |
| 10 | Can an unapproved release be deployed? | First answer: only in an emergency, with justification. **Follow-up (same day):** no — unapproved releases must never go live; the participant is very strict on this. |
| 11 | Is a rollback reason required? | Only in production |
| 12 | How should the rollback reason be written? | As a link to an incident record (ticket) |
| 13 | Can a rolled-back release be deployed again? | Yes, the same release once the problem is fixed |

### D. Data migration and history

| # | Question | Answer |
|---|---|---|
| 14 | How many approvals for releases with a data migration? | An approver plus a database owner |
| 15 | How long can an approved release wait before deployment? | The approval should expire after **7 days** |
| 16 | What should a release's history show? (multiple) | Who approved and when, with the check results; who deployed and when; who rolled back and why; all state changes |
| 17 | Who may view the history? | Only members of the project |

### E. Priorities and open questions

| # | Question | Answer |
|---|---|---|
| 18 | What matters most? (one) | Speed |
| 19 | What should happen on an unauthorized approval attempt? | It is recorded and a manager is notified |
| 20 | Any need or concern we did not ask about? | "The product should help me see errors in the release history without slowing down how fast I release. For security, unapproved releases must not go live; I am very sensitive about this. Speed and security are both very important to me." |
| 21 | Anything that can wait for a later version? | "Permission areas do not have to be very strict in the first version; we can narrow people's permissions and work areas later." |

---

## 2. Findings (comparison with SRS v0.3)

| ID | What was said | Q | SRS today | Result |
|---|---|---|---|---|
| F-01 | Only the project's approvers may approve | 1 | SR-03 | Confirmed |
| F-02 | Tests, security scan and DB change review are required checks | 5 | SR-02, SR-07 | Confirmed |
| F-03 | A failed or pending required check blocks approval | 6 | SR-02 (422) | Confirmed |
| F-04 | A release with an empty checklist cannot be approved | 7 | SR-02 (422) | Confirmed |
| F-05 | An unapproved release must never be deployed | 10, 20 | SR-05 (409) | Confirmed |
| F-06 | History shows approvals, checks, deployments, rollbacks and all state changes | 16 | SR-11, SR-14 | Confirmed |
| F-07 | Only project members may view history | 17 | SR-14 | Confirmed |
| F-08 | Approval expires after 7 days | 15 | Not covered | New → CHG-02 |
| F-09 | Approval is cancelled and the approver notified if a check fails after approval | 8 | Not covered (results frozen after approval) | New |
| F-10 | Author may self-approve in an emergency with justification | 2 | SR-03: never | Conflict |
| F-11 | Cross-project approval if that team allows it | 3 | SR-03: never | Conflict |
| F-12 | A rejected release goes back to draft | 4 | SR-09: REJECTED is final | Conflict |
| F-13 | In small projects anyone in the team may deploy | 9 | SR-05: OPERATIONS only | Conflict |
| F-14 | Rollback reason required only in production | 11 | SR-06: always required (D-05) | Conflict |
| F-15 | Rollback reason as a ticket link | 12 | SR-06: free text, max 500 chars | New |
| F-16 | A rolled-back release can be deployed again | 13 | SR-04: ROLLED_BACK is final | Conflict |
| F-17 | Data migration needs an approver plus a database owner | 14 | CHG-01: two different approvers | Conflict with CHG-01 |
| F-18 | Unauthorized approval attempts are recorded and a manager is notified | 19 | NFR-02 (recording only) | Partly new |
| F-19 | Speed is the top priority, together with security | 18, 20 | NFR (performance) | Note |
| F-20 | Permissions may be less strict in the first version and narrowed later | 21 | SR-03, SR-05 | New need → CHG-03 (see section 5) |

## 3. Open Questions and Working Assumptions

| ID | Open question | Working assumption | Status |
|---|---|---|---|
| OQ-01 | Emergency deployment without approval (Q10 vs Q20) | Never allowed | Closed — follow-up on 2026-12-28 |
| OQ-02 | Does a failed check only warn, or also block? (Q6) | Blocks approval | Closed — follow-up on 2026-12-28 |
| OQ-03 | Who is the "database owner" in Q14? The system has no such role. | CHG-01 rule (two different approvers) stays | Open |
| OQ-04 | "Production only" in Q11: the system has no environments. | Reason is always required (D-05) | Open |
| OQ-05 | Q1 ("only the project's approvers") vs review RV-01 ("other team members may approve in small projects") | Only approvers of the project (SR-03) | Open |

## 4. Proposed Decisions (to be confirmed by the team)

| Finding | Proposed decision | Reason | Affected |
|---|---|---|---|
| F-01 – F-07 | Mark the related requirements as confirmed | Participant agreed | SR-02, SR-03, SR-05, SR-07, SR-11, SR-14 |
| F-08 | Record as **CHG-02**; accepted, scheduled for the next version | Genuine new need from the client; not in the current scope | SR-05 (deploy gate) |
| F-09, F-15, F-18 | Add to backlog for a later version | Need notifications or links to outside tools that the baseline does not have | SR-02, SR-06, NFR-02 |
| F-10 | Keep SR-03 (no self-approval) | The Topic 12 brief does not allow the author to be the sole approver | SR-03 |
| F-11, F-13, F-20 | Keep the current rules in this version; record looser roles for small projects as CHG-03 (deferred) | Needs a project-level setting the model does not have; the strict rules are already built and tested. Note: in Q21 the participant said permissions may be less strict in the first version, so this is a deferral, not the client's preference | SR-03, SR-05 |
| F-12, F-16 | Keep REJECTED and ROLLED_BACK as final; a fix is a new version | Keeps the history of each version clear; already built and tested | SR-04, SR-09 |
| F-14 | Keep "reason always required" | No environment concept in the system (OQ-04) | SR-06 |
| F-17 | Keep CHG-01 as given by the instructor; note the client's view | Instructor's change request takes priority; no database-owner role exists (OQ-03) | REQ-06 |

---

## 5. Requirements Review RV (2026-12-29)

**Reviewer:** P1 (same role-player). **Method:** six plain-language rules summarizing SRS v0.4 were sent to P1, who marked each rule as correct or wrong/incomplete and was asked for any missing rule. **Criteria:** validity and completeness. **Scope:** the summary, not the full SRS text.

| # | Rule shown to P1 | SRS | P1's answer |
|---|---|---|---|
| 1 | A release cannot be approved if any check did not pass. | SR-02 | Correct |
| 2 | Only an approver of the project approves; the author never approves their own release. | SR-03 | Incomplete — in small projects other team members should also be able to approve (RV-01) |
| 3 | A release that changes the database needs approvals from two different people. | SR-15 | Correct |
| 4 | An unapproved release cannot go live; only the Operations team deploys. | SR-05 | First part correct; second part incomplete — in a small team other members also deploy (RV-02) |
| 5 | Rollback only for the live release, with a mandatory reason. | SR-06 | Correct |
| 6 | Who did what and when is recorded; only project members can see it. | SR-11, SR-14 | Correct |

No missing rule was reported.

**Analysis and decision:** RV-01 contradicts Q1 (OQ-05); RV-02 repeats Q9 (F-13). Both describe one need, looser roles in small projects (also Q21). Author self-approval stays forbidden. Recorded as change request CHG-03 and deferred to the next version; SRS v0.4 unchanged.
