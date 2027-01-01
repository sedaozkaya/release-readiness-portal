# Kanban Flow Metrics & Process Improvements

Owner: Ebru | Related task: QA-01 (#15)
Board: `Release Readiness Kanban` (`https://github.com/users/sedaozkaya/projects/1`, Team: Ebru, Seda, Zeynep)

## 1. Flow Metrics Summary

Measured across the project delivery window (Nov 30 – Dec 30, 2026) using the `Release Readiness Kanban` board (**13/13 Issues Done**) and merged Pull Requests on `main` (**19 merged PRs total** through `v1.0.0` / `9ac99e5`).

| Metric | Definition | Recorded Value |
|---|---|---|
| **WIP Limit (`In Progress` / `Review`)** | Maximum concurrent active tasks across 3 members | `In Progress`: **3** (1 per member) · `Review`: **2** |
| **Weekly Throughput (PRs Merged / Issues Done)** | Completed PRs merged to `main` and Kanban Issues moved to `Done` per week | Week 1 (Nov 30–Dec 6): **0 PRs / 0 Issues** (Planning & scoping) · Week 2 (Dec 7–Dec 13): **3 PRs** (`#5`, `#16`, `#17`) / **2 Issues** (`#2`, `#4`) · Week 3 (Dec 14–Dec 20): **5 PRs** (`#19`, `#20`, `#21`, `#22`, `#23`) / **4 Issues** (`#3`, `#6`, `#8`, `#13`) · Week 4–5 (Dec 21–Dec 30): **11 PRs** (`#18`, `#24`–`#33`) / **7 Issues** (`#7`, `#9`–`#12`, `#14`, `#15`) — **Total: 19 PRs / 13 Issues** |
| **Average Active-Week Throughput** | Mean throughput across the 3 active delivery weeks (Weeks 2–5) | **6.3 PRs/week** (**4.3 Issues/week**) |
| **Longest-Running Tasks** | Items with highest review/rework wait times | `REQ-01` (`#7` / PR `#18`, opened Dec 14 → merged Dec 25: 11 days, awaiting end-to-end wiring & conflict sync), `DOC-UML-01` (`#6` / PR `#19`, ~3 days naming rework), and `REQ-06` (`#12` / PR `#28`, review rework for controller status & UTF-8 logs) |

## 2. Bottleneck Analysis

- **Observed Bottleneck:** The **PR Review & Rework (`Review` → `Done`)** stage became the primary bottleneck during Weeks 3–5.
- **Evidence:**
  - `REQ-01` (PR `#18`) passed unit tests but lacked `ApprovalService` wiring and HTTP 422 mapping, remaining in review across multiple rebases/merges until Dec 25.
  - `REQ-06` (PR `#28`) required follow-up fixes after peer review (`ApprovalController` hardcoded `"APPROVED"` response, UTF-16 LE encoded evidence files, and `docs/ai-usage-log.md` column alignment).
  - `docs/ai-usage-log.md` experienced merge conflicts across concurrent documentation PRs (PR `#28` and PR `#30`).
- **Root Cause:** Tasks entered review without a standardized local pre-PR check covering UTF-8 evidence encoding, HTTP-level `MockMvc` integration verification, and syncing with `main` before editing shared Markdown logs.

## 3. Process Improvements (Before / After)

| # | Area | Before | Policy Change Applied | After / Measured Impact |
|---|---|---|---|---|
| **1** | **Standardized UTF-8 Evidence Capture & Shared-Log Syncing (`DEF-02`, `DEF-03`)** | PowerShell default `>` redirection saved `REQ-06-red.txt` and `REQ-06-green.txt` as UTF-16 LE binary diffs on GitHub, and un-synced edits to `docs/ai-usage-log.md` caused column mismatches and merge conflicts (`PR #28`, `PR #30`). | Standardized terminal capture on `\| Out-File -Encoding utf8 <path>` and required pulling `main` before editing shared Markdown logs. | Converted `REQ-06` logs (`73ba297`) and captured `QA-01-fault-injection.txt` natively in UTF-8; **0 binary-diff or log-schema rejections** across the final 4 PRs (`#29`, `#31`, `#32`, `#33`). |
| **2** | **Mandatory HTTP-Level `MockMvc` Integration Gate (`DEF-01`)** | Service unit tests passed while controller wiring or HTTP contracts had gaps (`PR #18` missing 422 mapping/wiring, open 11 days; `PR #28` hardcoded `"APPROVED"` status in `ApprovalController`), caught only during peer review. | Added a mandatory pre-PR check requiring HTTP-level `MockMvc` integration tests verifying persisted states and status codes (`400/403/409/422/200`) before moving a feature PR to `Review`. | Added `ApprovalIntegrationTest` (`shouldReturn422WhenRequiredChecklistItemFailed`, `shouldRequireTwoDistinctApprovalsForDataMigrationRelease`), `DeploymentIntegrationTest`, and `RollbackIntegrationTest` — **74/74 automated tests passing in CI** with zero controller-contract rework thereafter. |
