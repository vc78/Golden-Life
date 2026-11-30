# Golden Life — Runbook

> **Last Updated:** 2026-11-29  
> **Phase:** 0 (Backend Boots and Is Safe)

This runbook covers how to run, test, and operate the Golden Life system locally.

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java | JDK 26.0.2.1 | `C:\Program Files\Java\jdk-26.0.2.1` |
| Maven | 3.x (wrapper) | Use `.\mvnw.cmd` in `golden-life-backend/` |
| Node.js | 24.18.1 | |
| pnpm | Latest | Use for frontend |
| MySQL | 8.0 | Local on `localhost:3306` |

---

## Environment Variables

### Backend (required for all runs)

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2.1"
$env:PATH = "C:\Program Files\Java\jdk-26.0.2.1\bin;$env:PATH"
$env:DB_URL = "jdbc:mysql://localhost:3306/golden_life_dev_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "root"
$env:JWT_SECRET = "dev-only-jwt-secret-key-at-least-32-bytes-long-12345"
```

### Backend (optional dev vars)

```powershell
# Seeds a dev admin user (required for admin login in dev)
$env:DEV_ADMIN_PASSWORD = "Admin@Golden2024"

# Razorpay sandbox keys (required for payment flows)
$env:RAZORPAY_KEY_ID = "rzp_test_xxxx"
$env:RAZORPAY_KEY_SECRET = "your_test_secret"
$env:RAZORPAY_WEBHOOK_SECRET = "your_webhook_secret"
```

### Frontend

```
# golden-life-frontend/.env.local
VITE_API_BASE_URL=http://localhost:8080
VITE_USE_SAMPLE_DATA=false
```

---

## Running the Backend

### Start (dev profile, port 8080)

```powershell
cd c:\Training\golden-life\golden-life-backend

# Set env vars (above)

.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev -o "-Daether.syncContext.named.factory=noop"
```

### Verify startup

```powershell
# Health check
Invoke-RestMethod http://localhost:8080/actuator/health

# Should return: {"status":"UP","groups":["liveness","readiness"]}

# OpenAPI (dev only)
Invoke-RestMethod http://localhost:8080/v3/api-docs | ConvertTo-Json -Depth 1
```

### Run Tests

```powershell
cd c:\Training\golden-life\golden-life-backend

# All tests
.\mvnw.cmd test -o "-Daether.syncContext.named.factory=noop"

# Phase 0 security matrix only
.\mvnw.cmd test -Dtest=Phase0SecurityMatrixTest -o "-Daether.syncContext.named.factory=noop"

# Full verify (compile + test + package)
.\mvnw.cmd clean verify -o "-Daether.syncContext.named.factory=noop"
```

> **Note:** All Maven commands require `-Daether.syncContext.named.factory=noop` to avoid file lock contention on Windows.

---

## Running the Frontend

```powershell
cd c:\Training\golden-life\golden-life-frontend
pnpm install
pnpm dev
# Vite starts on http://localhost:5173
```

### Type-check and lint

```powershell
pnpm exec tsc -b   # Must pass clean (0 errors)
pnpm exec oxlint   # Must pass clean
pnpm build         # Production build check
```

---

## Database

### Development DB

- **Name:** `golden_life_dev_db`  
- **Managed by:** Flyway (runs migrations on startup automatically)  
- **Safe to drop/recreate** at any time — Flyway re-creates from `V1__baseline.sql`

### Create dev DB from scratch

```sql
-- Connect as root
CREATE DATABASE IF NOT EXISTS golden_life_dev_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Then start the backend: Flyway migrates automatically
```

### Production DB

- **Name:** `golden_life_db`  
- **DO NOT TOUCH** — this is production data  
- Never point `DB_URL` at `golden_life_db` during development

---

## Key File Locations

| File | Purpose |
|------|---------|
| `golden-life-backend/src/main/resources/application.yml` | Base config |
| `golden-life-backend/src/main/resources/application-dev.yml` | Dev profile (show-sql, CORS 5173, OpenAPI) |
| `golden-life-backend/src/main/resources/application-prod.yml` | Prod profile (strict, no OpenAPI, secrets from env) |
| `golden-life-backend/src/main/resources/db/migration/V1__baseline.sql` | Flyway baseline (294 tables) |
| `golden-life-backend/src/main/java/com/goldenlife/backend/config/SecurityConfig.java` | Spring Security configuration |
| `golden-life-backend/src/main/java/com/goldenlife/backend/config/DevDataSeeder.java` | Seeds roles, permissions, payment methods, optional dev admin |
| `golden-life-backend/src/main/java/com/goldenlife/backend/config/ProdEnvironmentValidator.java` | Fail-fast on missing prod env vars |
| `docs/openapi.json` | Generated OpenAPI spec (243 KB) |
| `docs/integration/GAP_REGISTER.md` | All known gaps |
| `docs/integration/CONTRACT_MAP.md` | Frontend API call → backend route mapping |
| `docs/integration/SECURITY_MATRIX.md` | Endpoint × role authorization table |
| `docs/integration/RUNBOOK.md` | This file |
| `docs/integration/RELEASE_REPORT.md` | Phase-by-phase gate evidence |

---

## Troubleshooting

### Maven lock contention
```
Could not open file channel for '...spring-boot-starter-parent~pom~4.2.0.lock'
```
**Fix:** Always add `-Daether.syncContext.named.factory=noop` to every `.\mvnw.cmd` invocation.

### Hibernate validation failure on startup
```
Schema-validation: wrong column type ...
```
**Fix:** Check entity field type vs MySQL column type. `tinyint unsigned` → Java `Byte`. `smallint` → Java `Short`.

### JWT_SECRET not set
```
IllegalArgumentException: JWT secret cannot be null or empty
```
**Fix:** Set `$env:JWT_SECRET = "dev-only-jwt-secret-key-at-least-32-bytes-long-12345"` before starting.

### Mockito hangs on Java 26
Symptom: Test hangs after `Mockito is currently self-attaching...` warning.
**Fix:** `maven-surefire-plugin` now configured with `-Djdk.attach.allowAttachSelf=true` in pom.xml.

### CORS blocked on frontend
Symptom: Browser console shows CORS error on `http://localhost:5173`.
**Fix:** Verify `application-dev.yml` has `app.cors.allowed-origins: http://localhost:5173` and backend is running on `dev` profile.
