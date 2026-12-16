# SETUP Guide — Release Readiness and Deployment Approval Portal

Owner: Seda | Status: draft v0.1 (not yet independently verified — see Section 9)

## 1. Prerequisites

| Tool | Version | Needed for |
|---|---|---|
| Git | any recent | cloning the repository |
| Docker Desktop (with Compose v2) | 24+ | containerized run (recommended) |
| JDK | 21 | running without Docker |
| Maven | 3.9+ | running without Docker |

## 2. Quick Start with Docker Compose

```bash
git clone https://github.com/sedaozkaya/release-readiness-portal.git
cd release-readiness-portal
docker compose up --build -d
```

Compose starts two containers: `portal-db` (PostgreSQL 16) and `portal-app` (the Spring Boot service on port 8080). The app waits until the database healthcheck passes.

### Smoke test (health check)

```bash
curl http://localhost:8080/api/health
```

Expected response:

```json
{"status":"UP","service":"release-readiness-portal"}
```

The health endpoint is `/api/health` (implemented by `HealthController`). Spring Boot Actuator is not used in this project.

## 3. Configuration and Secrets

- Configuration is read from environment variables (`DB_URL`, `DB_USER`, `DB_PASS`). Defaults in `docker-compose.yml` are local-only placeholders.
- To override them, copy the template and edit your private copy:

```bash
cp .env.example .env
```

- `.env` is ignored by Git. **Never commit real passwords or tokens.** Only `.env.example` and `application-example.yml` (placeholders) belong in the repository.
- Do not paste the contents of `.env` into issues, PRs or chat.

## 4. Run Without Docker (H2, development only)

```bash
mvn spring-boot:run
```

With no `DB_URL` set, the application uses an in-memory H2 database (`jdbc:h2:mem:portaldb`). Data is lost when the process stops.

## 5. Run the Test Suite

```bash
mvn clean verify
```

- Surefire reports: `target/surefire-reports/`
- JaCoCo report: `target/site/jacoco/index.html`

## 6. One-Command Reset

Stops the containers, deletes the database volume and rebuilds everything from scratch:

```bash
docker compose down -v && docker compose up --build -d
```

> Warning: `-v` deletes all data stored in the PostgreSQL container. Synthetic seed data (planned together with `data.sql`) will be re-created on the next start once it exists in the repository.

## 7. Logs and Safe Error Handling

```bash
docker compose logs app          # application log
docker compose logs db           # database log
```

- API errors are returned as short JSON bodies (`status`, `error`, `message`) by `ApiExceptionHandler`. Stack traces and connection settings are not sent to the client.
- Do not share raw logs publicly without checking them for credentials first.

## 8. Rollback to a Previous Version

### 8.1 Tag every released image

`docker-compose.yml` names the app image `release-readiness-portal:${APP_VERSION:-dev}`. Build each release with an explicit version:

```bash
APP_VERSION=v1.0.0 docker compose build app
```

### 8.2 Roll back the application image

```bash
APP_VERSION=v0.9.0 docker compose up -d --no-build app
curl http://localhost:8080/api/health
```

`--no-build` makes Compose start the already existing image `release-readiness-portal:v0.9.0` instead of building a new one. If that image does not exist locally, the command fails; rebuild it from its Git tag first (`git checkout v0.9.0`, then `APP_VERSION=v0.9.0 docker compose build app`).

### 8.3 Database and schema compatibility (important)

**Rolling back the image does NOT roll back the database.** Hibernate runs with `ddl-auto: update`, which only adds tables and columns and never removes or reverts them. After going back to an older image:

- Columns added by the newer version stay in the database. An older version normally ignores them, so additive changes are backward compatible.
- Data written by the newer version (for example `PENDING_SECOND_APPROVAL` rows or approval records) remains. The older code may not understand it.

Our strategy:
1. **Additive-only schema changes** between releases: add columns/tables, never rename or drop in the same release.
2. **Back up before every upgrade:**

   ```bash
   docker exec portal-db pg_dump -U portal_user portaldb > backup_before_upgrade.sql
   ```

3. **If the older version cannot work with the current data**, restore the backup:

   ```bash
   docker compose stop app
   docker exec -i portal-db psql -U portal_user -d portaldb -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"
   docker exec -i portal-db psql -U portal_user -d portaldb < backup_before_upgrade.sql
   APP_VERSION=v0.9.0 docker compose up -d --no-build app
   ```

   Data created after the backup is lost; this is the cost of the restore.

## 9. Known Limitations

- No seed/`data.sql` file exists in the repository yet. Until it is added, a fresh database starts empty.
- `ddl-auto: update` is acceptable for this course project but is not a production migration strategy (a tool such as Flyway would replace it).
- The rollback commands in Section 8 have **not yet been rehearsed end-to-end**; the rehearsal result will be recorded in the final report (Section VII.D).
- Independent setup attempt: pending (Zeynep, `docs/independent-setup-log.md`). Issues she finds will be fixed in this guide.
