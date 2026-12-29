# Defect Log — Release Readiness and Deployment Approval Portal

Owner: Ebru | Related task: QA-01 (#15)

Tracks significant defects discovered during development, PR review, and controlled verification, along with their root causes and preventive actions.

## Summary

| ID | Component / Area | Severity | Discovery Phase | Status |
|---|---|---|---|---|
| DEF-01 | `ApprovalController` (REQ-06 / CHG-01) | High | PR #28 Review | Resolved |
| DEF-02 | TDD Evidence Files (`REQ-06-red.txt`, `REQ-06-green.txt`) | Medium | PR #28 Review | Resolved |
| DEF-03 | `docs/ai-usage-log.md` (Schema & Merge Conflicts) | Low | PR #28 Review / PR #30 Merge | Resolved |

---

## DEF-01 — `ApprovalController` Hardcoded `"APPROVED"` Response Status

| Field | Detail |
|---|---|
| **Discovery** | Found during peer review of PR #28 (`feat/REQ-06-second-approval`) by Zeynep. |
| **Symptom** | For a `dataMigration = true` release, the first approval persisted `PENDING_SECOND_APPROVAL` in the database, but the REST endpoint `POST /api/releases/{id}/approve` always returned `"status": "APPROVED"` in the JSON response. |
| **Root Cause** | `ApprovalController.approveRelease` constructed `ApprovalResponse` using the hardcoded enum constant `ReleaseStatus.APPROVED` (valid in the single-step baseline before `CHG-01`) instead of reading the persisted release state. |
| **Fix** | Injected `ReleaseCandidateRepository` into `ApprovalController`, fetched the updated `ReleaseCandidate` after `approvalService.approveById(...)`, and returned `updatedRelease.getStatus()`. Added `ApprovalIntegrationTest.shouldRequireTwoDistinctApprovalsForDataMigrationRelease` covering the full `PENDING_SECOND_APPROVAL` → `403` (same approver) → `APPROVED` (different approver) flow. |
| **Preventive Action** | Avoid hardcoded state literals in controller DTOs; require end-to-end HTTP integration tests (`MockMvc`) for every new state transition introduced by a change request. |

## DEF-02 — PowerShell UTF-16 Encoding on TDD Evidence Files

| Field | Detail |
|---|---|
| **Discovery** | Found during peer review of PR #28 by Zeynep. |
| **Symptom** | `docs/tdd-evidence/REQ-06-red.txt` and `docs/tdd-evidence/REQ-06-green.txt` were displayed as binary files on GitHub and could not be read inline. |
| **Root Cause** | Windows PowerShell's default `>` redirection encodes redirected stdout as UTF-16 LE, which Git treats as binary. |
| **Fix** | Converted both files to UTF-8 (`Get-Content ... | Set-Content -Encoding UTF8 ...`). |
| **Preventive Action** | Standardize evidence capture commands on `| Out-File -Encoding utf8 <path>` (used in `QA-01-fault-injection.txt`) and verify text diffs in GitHub before requesting review. |

## DEF-03 — `docs/ai-usage-log.md` Column Mismatch & Member Labeling

| Field | Detail |
|---|---|
| **Discovery** | Found during PR #28 review by Seda and Zeynep (and resolved during PR #30 merge conflict). |
| **Symptom** | Two `2026-12-25` entries had 4 columns instead of the table's 6 columns, and listed `Gemini` under `Member` instead of the team member's name (`Ebru`). |
| **Root Cause** | Manual row appended without matching the Markdown header schema (`Date | Member | Purpose | Output adopted | Verification | Corrections made`), and conflating the AI tool name with the team member column. |
| **Fix** | Updated the `Member` field to `Ebru` and aligned entries to the 6-column format. Resolved the subsequent conflict with PR #30 using `Accept both changes` so no team records were lost. |
| **Preventive Action** | Pull/rebase against `main` before editing shared Markdown logs and verify column counts in the GitHub rendered preview. |

---

## Controlled Fault Injection Verification (`REQ-02`)

- **Target:** `ApprovalService.validateApproverEligibility` (`src/main/java/com/portal/service/ApprovalService.java`)
- **Injected Fault:** Temporarily commented out the author self-approval guard (`if (approverId.equals(release.getAuthorId()))`).
- **Execution:** `mvn test` in `maven:3.9-eclipse-temurin-21` Docker container (2026-12-29T09:05:49Z).
- **Evidence:** `docs/tdd-evidence/QA-01-fault-injection.txt` (UTF-8)
- **Result:** `Tests run: 74, Failures: 2, Errors: 0, Skipped: 0` (`BUILD FAILURE`)
  - `ApprovalServiceTest.shouldBlockSelfApproval:61` — `Expected com.portal.exception.UnauthorizedApprovalException to be thrown, but nothing was thrown.`
  - `ApprovalIntegrationTest.shouldBlockAuthorSelfApprovalWith403:86` — `Status expected:<403> but was:<200>`
- **Cleanup:** Restored original code via `git checkout -- src/main/java/com/portal/service/ApprovalService.java`.
