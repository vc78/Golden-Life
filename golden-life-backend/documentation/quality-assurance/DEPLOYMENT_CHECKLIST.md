# Deployment Checklist

## Before Deployment
- [ ] Correct `product_discounts.minimum_quantity` entity/database mismatch.
- [ ] Complete missing business modules and integration implementations.
- [ ] Register JWT authentication filter.
- [ ] Enable method security and verify permissions.
- [ ] Configure environment variables for database, JWT, payment, email/SMS and storage providers.
- [ ] Move credentials out of local defaults and committed files.
- [ ] Validate against an isolated staging database.
- [ ] Run complete unit, integration and API suites.
- [ ] Verify payment and webhook idempotency with a controlled provider sandbox.
- [ ] Verify inventory concurrency and overselling prevention.
- [ ] Verify financial debit-credit and duplicate-posting behavior.
- [ ] Configure durable notification/event delivery or explicitly accept process-local limitation.
- [ ] Configure HTTPS and CORS origins.
- [ ] Configure connection pool limits and external provider timeouts.
- [ ] Configure backup and restore procedures.
- [ ] Configure application health and readiness endpoints.
- [ ] Configure centralized logging and monitoring.

## Proposed GCP Deployment
- Managed MySQL for `golden_life_db`-compatible schema.
- Cloud Run or GKE for the Spring Boot application.
- Secret Manager for database and provider secrets.
- Cloud Storage for support and delivery objects if implemented.
- Cloud Logging and Cloud Monitoring.
- Managed HTTPS load balancer.
- Automated database migrations with a reviewed migration strategy; keep `ddl-auto=validate` in deployment.
- Object storage and SMTP/SMS providers as explicitly configured external services.
