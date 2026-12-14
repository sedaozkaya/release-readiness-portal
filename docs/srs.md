### Release Approval Decision Table (REQ-01, REQ-02, REQ-06)

| Condition / Action | R1 | R2 | R3 | R4 | R5 | R6 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **C1:** Current state is `READY_FOR_APPROVAL` | F | T | T | T | T | T |
| **C2:** All mandatory checklist items are `PASSED` | - | F | T | T | T | T |
| **C3:** `approverId != release.authorId` | - | - | F | T | T | T |
| **C4:** `hasDataMigration == true` | - | - | - | F | T | T |
| **C5:** Distinct second approver (`approver2 != author && approver2 != approver1`) recorded | - | - | - | - | F | T |
| **A1:** Transition state to `APPROVED` | | | | **X** | | **X** |
| **A2:** Keep state `READY_FOR_APPROVAL` (Pending 2nd Approval) | | | | | **X** | |
| **A3:** Reject request (`409 Conflict` — Invalid State) | **X** | | | | | |
| **A4:** Reject request (`422 Unprocessable Entity` — Incomplete Checklist) | | **X** | | | | |
| **A5:** Reject request (`403 Forbidden` — Self-Approval / Duplicate Approver) | | | **X** | | | |

### Measurable Non-Functional Requirements (NFRs)

* **NFR-01 (Performance — API Latency):** Under a local Docker Compose workload with 50 seeded release candidates and 100 sequential approval/status HTTP requests, the 95th-percentile (`p95`) response time of `/api/releases/**` endpoints shall be `<= 300 ms`.
* **NFR-02 (Reliability — State & Data Integrity):** `100%` of invalid state transitions, self-approval attempts, and duplicate migration approvals shall be rejected with deterministic HTTP error codes (`403`, `409`, `422`) without leaving partial or corrupted records in the relational database, verified via automated boundary and integration test suites.
* **NFR-03 (Usability — Onboarding & Task Completion):** Using only the repository `Quick-Start Guide`, a new user (independent tester) shall be able to create a release candidate, complete its checklist, and execute a valid approval flow on a local instance in `<= 3 minutes` with `<= 1` recoverable user error.
* **NFR-04 (Reproducibility — Clean Environment Build):** An independent teammate following `SETUP.md` in a clean directory shall be able to build the container images, seed the database, and receive an `UP` response from `/actuator/health` via `docker compose up` in `<= 10 minutes`.

