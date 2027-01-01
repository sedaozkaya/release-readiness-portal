# Final Evidence Index — Release Readiness and Deployment Approval Portal

Owner: Ebru | Related task: QA-01 (#15) | Release Tag: `v1.0.0` (`9ac99e5`)

Master index linking all project artifacts, specifications, TDD evidence, CI runs, and governance logs.

## 1. Repository & Project Management
- **Repository:** https://github.com/sedaozkaya/release-readiness-portal (Public — Instructor read access verified 2026-12-30)
- **Kanban Board:** `Release Readiness Kanban` — https://github.com/users/sedaozkaya/projects/1 (Public, 13/13 Issues Done)
- **Key Issues:**
  - `PROC-01` (#2) — Kanban board setup, WIP limits & policy
  - `REQ-BASE-01` (#3) — Proposal, elicitation notes & SRS baseline
  - `SETUP-01` (#4) — Repository, Java 21 Spring Boot skeleton, Docker & CI pipeline
  - `DOC-UML-01` (#6) — UML diagrams, decision table & measurable NFRs
  - `REQ-01` (#7) – `REQ-05` (#11) — Core business rules (`SR-02`–`SR-06`)
  - `REQ-06` (#12) — Change Challenge: two-person approval for data migration (`CHG-01` / `SR-15`)
  - `OPS-CI-01` (#13) — Controlled CI failure exercise, Docker `SETUP.md` & architecture doc
  - `VAL-01` (#14) — Change log, stakeholder validation (`INT-01`, `RV`), independent setup log & UML
  - `QA-01` (#15) — Fault injection, Kanban metrics, defect log & final evidence index
- **Release Tag:** `v1.0.0` (commit `9ac99e5`) — https://github.com/sedaozkaya/release-readiness-portal/releases/tag/v1.0.0 (all tags: https://github.com/sedaozkaya/release-readiness-portal/tags)

## 2. Requirements, Architecture & Design Docs
- **Proposal:** `docs/proposal.md` (v0.5)
- **SRS (v0.4):** `docs/srs.md` (`f6a20b4`, PR `#30`; aligned in PR `#32`)
- **Architecture (v1.0):** `docs/architecture.md` (PR `#22`, synced in PR `#29`)
- **UML Diagrams:** `docs/diagrams/usecase.png`, `docs/diagrams/class-diagram.png`, `docs/diagrams/seq-approval-flow.png`, `docs/diagrams/seq-rejection-flow.png`, `docs/diagrams/state-release-lifecycle.png` (+ `.py` and `.puml` sources)
- **Setup Guide & Independent Setup Log:** `docs/SETUP.md`, `docs/independent-setup-log.md` (`fb0cae2`, PR `#30`)
- **Elicitation & Review Record (`INT-01`, `RV-01`/`RV-02`):** `docs/elicitation/scenario-analysis.md`, `docs/elicitation/interview-01.md` (`93745d8`, PR `#30`; updated in PR `#33`)
- **Requirement Change Log (`CHG-01`, `CHG-02`, `CHG-03`):** `docs/change-log.md` (`6fba955`, PR `#30`; updated in PR `#33`)
- **AI Usage Log:** `docs/ai-usage-log.md`

## 3. TDD Evidence & Verification
| Requirement | Evidence Files | Key Commits / Tags / PRs |
|---|---|---|
| `REQ-01` (`SR-02` Checklist Gate) | `docs/tdd-evidence/REQ-01-red.txt` | RED `a9f3640` (`tdd-red-01`), GREEN `f877303`, REFACTOR `8e51246`, wiring `544b6a6`, merge `c8f32a3` (PR `#18`) |
| `REQ-02` (`SR-03` Approval Eligibility) | `docs/tdd-evidence/REQ-02-red.txt` | RED `cc5f264` (`tdd-red-02`), GREEN `4b606d8`, REFACTOR `c1e5d0f`, API/H2 `c79bd51`, merge `3c55712` (PR `#20`) |
| `REQ-03` (`SR-04` State Transitions) | `docs/tdd-evidence/REQ-03-red.txt`, `REQ-03-red-2.txt` | RED `9080826` (`tdd-red-03`), GREEN `c89a62f`, RED-2 `ca3215a`, GREEN-2 `5992922`, REFACTOR `368f2e2`, merge `3241ffc` (PR `#24`) |
| `REQ-04` (`SR-05` Deploy Gate) | `docs/tdd-evidence/REQ-04-red.txt`, `REQ-04-green.txt` | RED `61e0ab5` (`tdd-red-04`), GREEN `ac7f399`, merge `15ef482` (PR `#26`) |
| `REQ-05` (`SR-06` Rollback) | `docs/tdd-evidence/REQ-05-red.txt`, `REQ-05-green.txt` | RED `48c0e96` (`tdd-red-05`), GREEN `bcdbf26`, merge `d488e7c` (PR `#25`); completion `8577e1e` / `26d8976`, merge `85077dc` (PR `#27`) |
| `REQ-06` (`SR-15` / `CHG-01` Two-Person Approval) | `docs/tdd-evidence/REQ-06-red.txt`, `REQ-06-green.txt` | RED `27f2b7a` (`tdd-red-06`), GREEN `7bb3e07`, fix `73ba297`, merge `9edb831` (PR `#28`) |
| `QA-01` (Fault Injection on `REQ-02`) | `docs/tdd-evidence/QA-01-fault-injection.txt` | 74 tests run, 2 expected failures (`BUILD FAILURE`) on disabled self-approval guard; restored to 74/74 green |

## 4. Quality, CI/CD & Process Records
- **Defect Log:** `docs/defect-log.md` (`DEF-01`, `DEF-02`, `DEF-03`)
- **Kanban Policy & Metrics:** `docs/kanban-policy.md`, `docs/kanban-metrics.md`
- **Controlled CI Failure Evidence:** `docs/ci-evidence.md` — Run `#25` (`f217329`, failed, `package-gate` skipped: https://github.com/sedaozkaya/release-readiness-portal/actions/runs/49587252225) → Run `#26` (`e424a6f`, passed: https://github.com/sedaozkaya/release-readiness-portal/actions/runs/49778236641)
- **CI Pipeline History (`main` 100% green, 74/74 tests, JaCoCo 97% instruction / 96% branch):** https://github.com/sedaozkaya/release-readiness-portal/actions
