# Independent Setup Log

Owner: Zeynep | Related: VAL-01 (#14), NFR-04, RSK-08 | Guide tested: `docs/SETUP.md` v0.1 (author: Seda)

## Attempt 1 — 2026-12-28

| Field | Value |
|---|---|
| Tester | Zeynep (not the author of `SETUP.md`) |
| Machine | macOS 27.3.1, Apple Silicon (aarch64) |
| Tools found | Temurin JDK 21.0.13.1, Apache Maven 3.10.3, Git; **no Docker Desktop** |
| Folder | Fresh clone into an empty folder (`~/setup-test`) |
| Path tested | Section 4 (run without Docker, H2) and Section 5 (test suite) |
| Path not tested | Section 2 (Docker Compose) — Docker Desktop is not installed on this machine |

### Steps and results

| # | Step (from SETUP.md) | Result |
|---|---|---|
| 1 | `git clone` into an empty folder (19:38:42) | OK |
| 2 | `java -version`, `mvn -version` | OK — JDK 21 and Maven 3.9+ as required in Section 1 |
| 3 | `mvn -B clean verify` (Section 5) | OK — BUILD SUCCESS in 10.0 s (finished 19:38:55) |
| 4 | `mvn spring-boot:run` (Section 4) | **Failed** — "Web server failed to start. Port 8080 was already in use." |
| 5 | `lsof -nP -iTCP:8080 -sTCP:LISTEN` | Port 8080 was used by a local Apache (`httpd`) already running on the machine |
| 6 | `SERVER_PORT=8081 mvn spring-boot:run` | OK — application started |
| 7 | `curl http://localhost:8081/api/health` | OK — returned `UP` |

Total time from clone to `UP`: 2 min 41 s (19:38:42 → 19:41:23), including finding the port problem. NFR-04's 10-minute target is met for the path without Docker.

### Findings

| ID | Finding | Severity | Action |
|---|---|---|---|
| IS-01 | `SETUP.md` does not say what to do when port 8080 is already in use. | Low | Added a note to `SETUP.md` Sections 2 and 4: use `SERVER_PORT=8081` (or another free port). |
| IS-02 | The tester had no Docker Desktop, so the Docker Compose path (Section 2) could not be checked. NFR-04 names this path. | Medium | Ask a second teammate who has Docker (Ebru) to repeat Section 2 and add "Attempt 2" below. Until then NFR-04 is verified only for the path without Docker. |

### Result

- Path without Docker (Sections 4 and 5): **verified independently**.
- Docker Compose path (Section 2) / NFR-04: **not yet verified independently** (IS-02).
