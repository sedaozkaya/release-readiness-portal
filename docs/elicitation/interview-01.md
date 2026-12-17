# Elicitation Record INT-01 — Role-Player Interview (Release Approver)

**Technique:** Semi-structured interview (direct stakeholder interaction)
**Related task:** REQ-BASE-01 (#3)
**Status:** Planned — answers are filled in only during or right after the real session

| Field | Value |
|---|---|
| Date | [YYYY-MM-DD — fill in on the day of the session] |
| Role-player | [Name], acting as Release Approver / Tech Lead of the simulated client |
| Interviewers | Zeynep (lead), [other members present] |
| Duration | [minutes] |
| Recording | Written notes only (no audio) |

> Rule: Write down what the role-player actually said. If a question is not answered, mark it "Unanswered" and move it to the open questions section with our working assumption. Do not fill in answers after the fact from our own design.

---

## 1. Current Practice

**Q1.** How is a release approved today, step by step?
- Answer:

**Q2.** Where are approvals and checklist results recorded today?
- Answer:

**Q3.** Can you describe a recent problem caused by a release that should not have gone out?
- Answer:

## 2. Checklist and Readiness

**Q4.** Which checks must pass before a release can be approved? Are all of them required for every release?
- Answer:
- Assumption being checked: four required items — unit tests, code review, security scan, staging smoke test — all required for every release.

**Q5.** Who enters or updates a checklist result? Can a result change after it was recorded?
- Answer:
- Assumption being checked: any member of the project may record or update results while the release is in DRAFT or READY.

**Q6.** What should happen if a check result changes from PASSED to FAILED after a release was approved?
- Answer:
- Assumption being checked: out of baseline scope; results are frozen after approval.

## 3. Approval Authority

**Q7.** Who may approve a release? Is this decided per project or company-wide?
- Answer:
- Assumption being checked: per project; only members with the APPROVER role in that project.

**Q8.** May a person approve their own release if they also hold the approver role?
- Answer:
- Assumption being checked: no.

**Q9.** How many approvals does a normal release need? Are there releases that need more?
- Answer:
- Assumption being checked: one eligible approval in the baseline.

**Q10.** When an approver rejects a release, must they give a reason? Can a rejected release be resubmitted?
- Answer:
- Assumption being checked: reason required; a rejected release is final and a new version must be registered.

## 4. Deployment and Rollback

**Q11.** Who records that a release was deployed? Can an unapproved release ever be deployed, for example in an emergency?
- Answer:
- Assumption being checked: only OPERATIONS members; no emergency exception in the baseline.

**Q12.** When you roll back, what do you need to know afterwards?
- Answer:
- Assumption being checked: who rolled back, when, and which earlier version became current again.

**Q13.** Can a release be rolled back if it was never deployed, or rolled back twice?
- Answer:
- Assumption being checked: no.

## 5. History and Reporting

**Q14.** After an incident, which questions do you need the history to answer?
- Answer:

**Q15.** Who should be able to view the history of a project's releases?
- Answer:
- Assumption being checked: project members only.

---

## Findings

| ID | Finding (what was said) | Source question | Resulting requirement candidate |
|---|---|---|---|
| F-01 | | | |
| F-02 | | | |

## Open Questions and Working Assumptions

| ID | Open question | Working assumption until answered | Owner | Status |
|---|---|---|---|---|
| OQ-01 | | | | |

## Decisions Taken After the Session

| Date | Decision | Affected requirements |
|---|---|---|
| | | |
