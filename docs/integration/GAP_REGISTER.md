# Golden Life — Gap Register

> **Last Updated:** 2026-11-29  
> **Phase:** 0 (Backend Boots and Is Safe)  
> **Owner:** Integration Team

Gaps are classified by scope, severity, and descope decision. All gaps without backend support are **deferred to a later phase or descoped from launch scope** per the master prompt rules.

---

## Legend

| Severity | Meaning |
|----------|---------|
| 🔴 P0 | Blocks launch; must fix before Gate |
| 🟡 P1 | Degrades UX significantly; fix before GA |
| 🟢 P2 | Low impact; document and defer |

| Status | Meaning |
|--------|---------|
| FIXED | Resolved in Phase 0 |
| PENDING | Scheduled for a specific phase |
| DEFERRED | Agreed to defer past launch |
| DESCOPED | Removed from launch scope entirely |

---

## Phase 0 Gaps

### GAP-001 — RetentionPolicyStatus.java declared wrong enum type
- **Severity:** 🔴 P0
- **Description:** `RetentionPolicyStatus.java` declared `public enum DisposalMethod` (wrong class name).
  Caused `test-compile` failure — no test could run.
- **Fix:** Created `DisposalMethod.java`; rewrote `RetentionPolicyStatus.java` with correct enum values (`DRAFT`, `ACTIVE`, `INACTIVE`, `ARCHIVED`).
- **Status:** FIXED (Phase 0.1)

---

### GAP-002 — Hibernate column type mismatch: tinyint unsigned vs smallint
- **Severity:** 🔴 P0
- **Description:** `SupportSatisfactionSurvey` rating fields (`agent_satisfaction_rating`, etc.) are `tinyint unsigned` in MySQL but mapped to `Short` in Java (expects `smallint`). Hibernate `ddl-auto=validate` rejected startup.
- **Additional columns identified** (did not block startup after fix, but are at risk):
  - `delivery_feedback`: 4 rating columns
  - `product_reviews.rating`
  - `scheduled_reports`: `day_of_month`, `day_of_week`
  - `security_compliance_training_*`: multiple rating columns
  - `security_risk_mitigation_logs.progress_percentage`
  - `support_escalations.escalation_level`
  - `support_priorities.priority_level`
- **Fix:** Changed `SupportSatisfactionSurvey` rating fields from `Short` to `Byte`; updated `SupportServiceImpl.mapSurvey()` conversions.
- **Status:** FIXED (Phase 0.3)

---

### GAP-003 — No Flyway/Liquibase; no migration scripts
- **Severity:** 🔴 P0
- **Description:** Schema managed entirely by `ddl-auto=validate` against an existing DB. No reproducible migrations; impossible to boot against an empty DB.
- **Fix:** Added `spring-boot-starter-flyway`, created `V1__baseline.sql` (567 KB) from `mysqldump --no-data golden_life_db`. Empty `golden_life_dev_db` migrated to 294 tables successfully.
- **Status:** FIXED (Phase 0.4)

---

### GAP-004 — @EnableMethodSecurity absent; @PreAuthorize annotations inert
- **Severity:** 🔴 P0
- **Description:** 36 `@PreAuthorize` annotations existed across controllers but `@EnableMethodSecurity` was absent. All method-level security annotations were silently ignored.
- **Fix:** Added `@EnableMethodSecurity` to `SecurityConfig`; wired `MethodSecurityExpressionHandler` with `GoldenLifePermissionEvaluator`; added class-level `@PreAuthorize` to 7 controllers that had none.
- **Status:** FIXED (Phase 0.5)

---

### GAP-005 — SecurityConfig public matchers too narrow / CORS wrong origin
- **Severity:** 🔴 P0
- **Description:** `SecurityConfig` only permitted `/api/v1/auth/**` and `/api/v1/customers/register`. Public catalog, memberships/plans, payment methods, Razorpay webhooks were blocked (401 for anonymous). CORS defaulted to `http://localhost:3000`; Vite runs on 5173.
- **Fix:** Rewrote `SecurityConfig` with exact public matchers. Updated `application-dev.yml` CORS to `http://localhost:5173`.
- **Status:** FIXED (Phase 0.5)

---

### GAP-006 — JWT_SECRET missing from application.properties; startup threw
- **Severity:** 🔴 P0
- **Description:** `JWT_SECRET` env var required by `JwtTokenService` but not defined. Startup threw `IllegalArgumentException` if unset.
- **Fix:** Migrated to `application.yml` profiles; `ProdEnvironmentValidator` fails fast with clear message if unset in `prod` profile.
- **Status:** FIXED (Phase 0.6)

---

### GAP-007 — Test compilation failure
- **Severity:** 🔴 P0
- **Description:** `RetentionPolicyStatus.java` had wrong enum class name, blocking test-compile.
- **Status:** FIXED (Phase 0.1 — resolved by GAP-001 fix)

---

### GAP-008 — InMemoryIdempotencyRegistry on internal event paths
- **Severity:** 🟢 P2
- **Description:** `IntegrationEventConsumer` and `SpringIntegrationEventPublisher` use in-memory `IdempotencyRegistry` for internal event deduplication. Resets on restart.
- **Impact:** Internal domain events only. Payment webhook idempotency is DB-backed.
- **Decision:** DEFERRED. Replace with DB-backed registry in a post-launch hardening sprint.
- **Status:** DEFERRED

---

### GAP-009 — Mockito inline byte-buddy hangs on Java 26
- **Severity:** 🔴 P0
- **Description:** `Phase0SecurityMatrixTest` hung indefinitely after Mockito self-attachment warning. Java 26 blocks dynamic agent attach by default.
- **Fix:** Added `maven-surefire-plugin` with `argLine: -Djdk.attach.allowAttachSelf=true --add-opens ...`
- **Status:** FIXED (Phase 0.9)

---

## Frontend Gaps (Phase 1–5)

### GAP-010 — Frontend API base URL mismatch
- **Severity:** 🔴 P0
- **Description:** Frontend `client.ts` uses `${VITE_API_BASE_URL}` as baseURL then appends `/api/...` paths. Backend routes are `/api/v1/...`. No frontend call reaches a real backend route.
- **Status:** PENDING (Phase 1)

### GAP-011 — Frontend has no auth: login/register/admin-login are stubs; no token handling; no route guards
- **Severity:** 🔴 P0
- **Status:** PENDING (Phase 1)

### GAP-012 — Silent fallbacks to sample data / localStorage cart in production
- **Severity:** 🔴 P0
- **Description:** Catalogue services return sample data on ANY error; cart uses localStorage. Unacceptable in production.
- **Status:** PENDING (Phase 1)

### GAP-013 — Only 2 of 57 frontend API calls map to backend routes (payload shapes also differ)
- **Severity:** 🔴 P0
- **Status:** PENDING (Phase 1–5) — tracked in CONTRACT_MAP.md

### GAP-014 — Frontend-only features with zero backend: domains, banners CMS, cart endpoints, serviceability, benefits, referrals, rewards, Assistance Hub, admin domains/homepage
- **Severity:** 🟡 P1
- **Decision:** DESCOPED from Phase 0–5 launch. Leave as VITE_USE_SAMPLE_DATA-gated stubs or hide behind feature flags.
- **Status:** DESCOPED

### GAP-015 — Static shell pages: OrdersPage, AccountPage, 8 of 10 admin pages
- **Severity:** 🟡 P1
- **Status:** PENDING (Phase 3 orders/account; Phase 5 admin)
