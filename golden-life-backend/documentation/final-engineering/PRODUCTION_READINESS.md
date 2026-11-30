# Golden Life Backend — Production Readiness

- **Health Checks:** Spring Boot Actuator `/actuator/health` (liveness & readiness probes enabled).
- **Environment Fail-Fast:** `ProdEnvironmentValidator` (`@Profile("prod")`) validates `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET` at startup.
- **Schema Safety:** `spring.jpa.hibernate.ddl-auto=validate` + `open-in-view=false`. Flyway baseline `V1__baseline.sql` matches `golden_life_db`.
- **Swagger Lock-Down:** Disabled in `application-prod.yml` and restricted to `SUPER_ADMIN` in `SecurityConfig`.
- **Structured Logging & Tracing:** `CorrelationIdFilter` propagates `X-Correlation-Id` across requests and error responses.
- **Secret Hygiene:** `.env.example` uses empty placeholders; no credentials or secrets are committed in source or frontend bundles.
- **Known Architectural Limitation:** Internal domain events (`SpringIntegrationEventPublisher`) are in-process only; a durable transactional outbox table (`V2__outbox.sql`) is recommended if guaranteed cross-restart event delivery is required.
