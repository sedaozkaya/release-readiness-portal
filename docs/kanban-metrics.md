# Kanban Flow Metrics & Process Improvements

Owner: Ebru | Related task: QA-01 (#15)
Board: `Release Readiness Kanban` (Team: Ebru, Seda, Zeynep)

## 1. Flow Metrics Summary

Measured across the 3-week delivery period (Dec 2026) using merged Pull Requests on `main` (15 merged PRs total, 1 open PR remaining at measurement time).

| Metric | Definition | Recorded Value |
|---|---|---|
| **WIP Limit (`In Progress`)** | Maximum concurrent active tasks across 3 members | 3 (1 per member) |
| **Throughput** | Completed (merged) PRs per week | Week 1: **3** (`#5`, `#16`, `#17`) · Week 2: **5** (`#19`, `#20`, `#21`, `#22`, `#23`) · Week 3: **7** (`#18`, `#24`, `#25`, `#26`, `#27`, `#28`, `#30`) — **Total: 15 PRs** |
| **Weekly Average Throughput** | Mean merged PRs per week | **5.0 PRs/week** |
| **Longest-Running Tasks** | Tasks with highest review/rework cycles | `REQ-01` (PR `#18`, opened early and merged 4 days ago), `REQ-06` (PR `#28`), and `VAL-01` (`#14`, completed via PR `#30`) |

## 2. Bottleneck Analysis

- **Observed Bottleneck:** The **PR Review & Rework (`In Review` → `Done`)** stage became the main bottleneck during the final week.
- **Evidence:**
  - `REQ-06` (PR #28) required multiple follow-up fixes after review (`ApprovalController` hardcoded `"APPROVED"` response, UTF-16 encoded evidence files, and `docs/ai-usage-log.md` column alignment).
  - `REQ-01` (PR #18) remained open longer than subsequent feature PRs before merging in week 3.
  - `docs/ai-usage-log.md` experienced merge conflicts between concurrent documentation PRs (PR #28 and PR #30).
- **Root Cause:** Tasks entered review without a standardized local pre-PR check (UTF-8 encoding, controller status mapping, and syncing with `main` before editing shared Markdown logs).

## 3. Process Improvements (Before / After)

| # | Area | Before | After | Measured Impact |
|---|---|---|---|---|
| **1** | **Evidence File Capture (Encoding)** | PowerShell default `>` redirection saved TDD logs as UTF-16 LE, showing as unreadable binary diffs on GitHub and triggering rework in PR #28. | Standardized on `\| Out-File -Encoding utf8 <path>` (applied in `QA-01-fault-injection.txt`). | Eliminated binary diff review rejections; evidence files are readable inline immediately on push. |
| **2** | **End-to-End PR Readiness Check** | Service unit tests passed while REST controller behavior (`ApprovalController`) returned a hardcoded status, caught only during peer review. | Added HTTP-level `MockMvc` integration tests for new state transitions (`ApprovalIntegrationTest.shouldRequireTwoDistinctApprovalsForDataMigrationRelease`). | Caught contract regressions automatically in CI before review, reducing review rework loops. |
