# AI Usage Log

| Date | Member | Purpose | Output adopted | Verification | Corrections made |
|---|---|---|---|---|---|
| 2026-12-08 | Zeynep | Draft the project proposal structure and text | docs/proposal.md v0.3 | Checked against course guide Section 14 and issue #3 acceptance criteria | Added project-scoped approver eligibility (REQ-02); expanded problem statement and risk register; renamed stakeholder to Release Approver |
| 2026-12-14 | Seda | Draft TDD-1 (REQ-01 / SR-02) RED stub, JUnit 5 tests, and refactored `ChecklistService` | `ChecklistStatus`, `ChecklistItem`, `BusinessRuleException`, `ChecklistService`, `ChecklistServiceTest`, `docs/tdd-evidence/REQ-01-red.txt` | Ran `mvn -B test` in RED (confirmed AssertionFailedError on `a9f3640` / `tdd-red-01`), GREEN (`f877303`, 2/2 pass), and `mvn -B clean verify` in REFACTOR (7/7 pass, 100% JaCoCo line & branch coverage in `com.portal.service`) | Enforced strict test-first empty stub before writing logic; extracted `validateChecklist()` helper to report all failing/pending required items and added zero-item, null, PENDING, and optional-item boundary tests |
