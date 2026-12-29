# Final Evidence Index — Release Readiness and Deployment Approval Portal

Owner: Ebru | Related task: QA-01 (#15) | Release Tag: `v1.0.0`

Master index linking all project artifacts, specifications, TDD evidence, CI runs, and governance logs.

## 1. Repository & Project Management
- **Repository:** `https://github.com/sedaozkaya/release-readiness-portal`
- **Kanban Board:** `Release Readiness Kanban` (GitHub Projects)
- **Key Issues:**
  - `REQ-BASE-01` (#3) — Baseline SRS & elicitation
  - `REQ-06` (#12) — Change Challenge: two-person approval for data migration (`CHG-01`)
  - `VAL-01` (#14) — Change log, stakeholder validation (`INT-01`), independent setup log
  - `QA-01` (#15) — Fault injection, Kanban metrics, defect log, final evidence index
- **Release Tag:** `v1.0.0` (`[link to GitHub release v1.0.0 — add after merge & tag]`)

## 2. Requirements, Architecture & Design Docs
- **Proposal:** `docs/proposal.md`
- **SRS (v0.4):** `docs/srs.md` (`f6a20b4`, PR #30)
- **Architecture (v1.0):** `docs/architecture.md` (PR #29)
- **Setup Guide & Independent Setup Log:** `docs/SETUP.md`, `docs/independent-setup-log.md` (`fb0cae2`, PR #30)
- **Elicitation Record (`INT-01`):** `docs/elicitation/interview-01.md` (`93745d8`, PR #30)
- **Requirement Change Log (`CHG-01`, `CHG-02`):** `docs/change-log.md` (`6fba955`, PR #30)
- **AI Usage Log:** `docs/ai-usage-log.md`

## 3. TDD Evidence & Verification
| Requirement | Evidence Files | Key Commits / Tags / PRs |
|---|---|---|
| `REQ-01` (Checklist Gate) | `docs/tdd-evidence/REQ-01-red.txt` | `27d795c`, `09a16fc`, merge `c8f32a3` (PR #18) |
| `REQ-02` (Approval Eligibility) | `docs/tdd-evidence/REQ-02-red.txt` | PR #20 |
| `REQ-03` (State Transitions) | `docs/tdd-evidence/REQ-03-red.txt`, `REQ-03-red-2.txt` | PR #24 |
| `REQ-04` (Deploy Gate) | `docs/tdd-evidence/REQ-04-red.txt`, `REQ-04-green.txt` | RED `61e0ab5`, GREEN `ac7f399`, merge `15ef482` (PR #26) |
| `REQ-05` (Rollback) | `docs/tdd-evidence/REQ-05-red.txt`, `REQ-05-green.txt` | RED `48c0e96` (`tdd-red-05`), GREEN `bcdbf26` (PR #25), completion `8577e1e` / `26d8976`, merge `85077dc` (PR #27) |
| `REQ-06` (Two-Person Approval) | `docs/tdd-evidence/REQ-06-red.txt`, `REQ-06-green.txt` | RED `27f2b7a` (`tdd-red-06`), GREEN `7bb3e07`, fix `73ba297`, merge `9edb831` (PR #28) |
| `QA-01` (Fault Injection on `REQ-02`) | `docs/tdd-evidence/QA-01-fault-injection.txt` | 74 tests run, 2 expected failures (`BUILD FAILURE`) |

## 4. Quality & Process Records
- **Defect Log:** `docs/defect-log.md` (`DEF-01`, `DEF-02`, `DEF-03`)
- **Kanban Metrics & Improvements:** `docs/kanban-metrics.md`
- **CI Runs:** `[link to final green GitHub Actions run on main — add after merge]`
