# CI Evidence — Controlled Pipeline Failure Exercise (OPS-CI-01)

**Owner:** Seda | **Branch:** `chore/ci-failure-exercise` | **Workflow:** `.github/workflows/ci.yml` ("CI Pipeline")

> This is a **Controlled Pipeline Failure Exercise**, not a genuine defect. The failure was injected on purpose on an isolated branch. `main` was never broken.

## 1. Pipeline Design (release gate)

- Job `build-and-test` runs `mvn -B clean verify` (unit, integration and acceptance tests plus JaCoCo).
- Job `package-gate` declares `needs: build-and-test`. If the test job fails, GitHub Actions skips the packaging gate, so a failing commit can never be packaged.
- The Surefire and JaCoCo report artifact step uses `if: always()`, so reports are published even when tests fail.
- Trigger rules: push to `main`, `feat/**`, `fix/**`, `chore/**`, and pull requests targeting `main`. (`chore/**` was added in commit `f217329` so this exercise branch triggers CI.)

## 2. Exercise Timeline

| Step | Commit | CI Run | Result |
|---|---|---|---|
| 1. Inject fault | `f217329` `test(OPS-CI-01): [CONTROLLED-CI-FAIL] intentionally fail health assertion to verify release gate` | [Run #25](https://github.com/sedaozkaya/release-readiness-portal/actions/runs/49587252225) | **failed** |
| 2. Corrective fix | `e424a6f` `fix(OPS-CI-01): [CONTROLLED-CI-FIX] restore health assertion to UP after controlled failure` | [Run #26](https://github.com/sedaozkaya/release-readiness-portal/actions/runs/49778236641) | **completed successfully** |

## 3. Injected Fault and Root Cause

- File: `src/test/java/com/portal/controller/HealthControllerTest.java`
- Change: the expected JSON value of `$.status` was changed from `"UP"` to `"DOWN"`.
- Local reproduction (`mvn -B test`):

```text
[ERROR] HealthControllerTest.shouldReturnUpStatusOnHealthEndpoint:23 JSON path "$.status" expected:<DOWN> but was:<UP>
[ERROR] Tests run: 11, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

- Root cause: a deliberately wrong assertion. Only one of the 11 tests failed, which shows the failure was isolated and the rest of the suite was healthy.

## 4. Evidence That Packaging Was Halted

- Run #25 shows `build-and-test` as failed. Because `package-gate` depends on it through `needs:`, the packaging gate does not run for `f217329`.
- Verify on the run page: `package-gate` shows as skipped, and the `test-and-coverage-reports-<sha>` artifact is still uploaded (`if: always()`).

## 5. Recovery

- Commit `e424a6f` restored the original assertion. Local `mvn -B clean verify` gave 11/11 tests passing and `BUILD SUCCESS`.
- Run #26 completed successfully, so the exercise branch is green again.

## 6. Run History Summary (as of 2026-12-16)

- 26 workflow runs in total.
- Intentional or expected failures:
  - Run #9: TDD-1 RED (`a9f3640`).
  - Run #16: TDD-2 RED (`cc5f264`).
  - Run #25: Controlled CI failure (`f217329`).
- All runs on `main` completed successfully (#1, #6, #7, #8, #21, #23).
