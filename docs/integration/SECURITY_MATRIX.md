# Golden Life — Security Matrix

> **Last Updated:** 2026-11-29  
> **Phase:** 0 (Backend Boots and Is Safe)

This document defines the endpoint-to-role authorization matrix enforced by `SecurityConfig.java`
and controller-level `@PreAuthorize` annotations.

---

## Public Endpoints (permitAll — no token required)

| Method | Path Pattern | Controller | Notes |
|--------|-------------|-----------|-------|
| POST | `/api/v1/auth/login` | `AuthController` | Returns access + refresh tokens |
| POST | `/api/v1/auth/refresh` | `AuthController` | Refresh token rotation |
| POST | `/api/v1/auth/otp/**` | `AuthController` | OTP send/verify |
| POST | `/api/v1/auth/password/forgot` | `AuthController` | Password reset initiation |
| POST | `/api/v1/auth/password/reset` | `AuthController` | Password reset completion |
| POST | `/api/v1/customers/register` | `CustomerController` | New customer registration |
| GET | `/api/v1/catalog/**` | `CatalogPublicController` | Excludes `/catalog/admin/**` and `/catalog/reviews/me` |
| GET | `/api/v1/memberships/plans/**` | `CustomerMembershipController` | Public plan listing |
| GET | `/api/v1/payments/methods` | `PaymentController` | Available payment methods |
| POST | `/api/v1/payments/webhooks/**` | `PaymentWebhookController` | Signature-verified (Razorpay HMAC-SHA256); rejects invalid/missing sig with 401 |
| GET | `/actuator/health/**` | Spring Actuator | Liveness + readiness probes |
| ANY | `/error` | Spring error handler | Error responses |
| GET | `/v3/api-docs/**` | springdoc | DEV profile only; SUPER_ADMIN in prod |
| GET | `/swagger-ui/**` | springdoc | DEV profile only; SUPER_ADMIN in prod |

---

## Authenticated Endpoints — Role Matrix

Legend: ✅ Allowed | ❌ Forbidden | 🔑 Owner-only (resource belongs to authenticated user)

| Endpoint Group | CUSTOMER | ORDER_MANAGER | FINANCE_ADMIN | INVENTORY_MANAGER | CUSTOMER_SUPPORT | AUDITOR | SERVICE_COORDINATOR | SUPER_ADMIN |
|---------------|----------|--------------|--------------|------------------|-----------------|---------|--------------------|-----------:|
| `GET /api/v1/auth/me` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `GET /api/v1/customers/me` | 🔑 | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| `GET /api/v1/orders` | 🔑 | ✅ | ✅ | ❌ | ✅ | ✅ | ❌ | ✅ |
| `GET /api/v1/catalog/reviews/me` | 🔑 | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `GET /api/v1/memberships/me` | 🔑 | ❌ | ✅ | ❌ | ✅ | ❌ | ✅ | ✅ |
| **Admin — Orders** | | | | | | | | |
| `GET /api/v1/admin/orders` | ❌ | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| `PUT /api/v1/admin/orders/{id}` | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ |
| **Admin — Payments** | | | | | | | | |
| `GET /api/v1/admin/payments` | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| `POST /api/v1/admin/payments/refund` | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ |
| **Admin — Memberships** | | | | | | | | |
| `GET /api/v1/admin/memberships` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| **Admin — Users** | | | | | | | | |
| `GET /api/v1/admin/users` | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| **Support — Admin** | | | | | | | | |
| `GET /api/v1/support/admin/tickets` | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| **Support — Agent** | | | | | | | | |
| `GET /api/v1/support/agent/tickets` | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| **Catalog Admin** | | | | | | | | |
| `GET /api/v1/catalog/admin/products` | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ✅ |
| **Inventory** | | | | | | | | |
| `GET /api/v1/inventory/warehouses` | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ | ❌ | ✅ |
| **Analytics** | | | | | | | | |
| `GET /api/v1/analytics/executive-dashboard` | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| **Security / Roles** | | | | | | | | |
| `GET /api/v1/security/roles` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `POST /api/v1/security/roles` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |

---

## Security Implementation Notes

### Method Security
- `@EnableMethodSecurity` active on `SecurityConfig` (added Phase 0)
- `MethodSecurityExpressionHandler` wired with `GoldenLifePermissionEvaluator`
- Controllers use **both** `@PreAuthorize` annotations AND runtime `AuthorizationEvaluationService.requirePermission()` calls (defense in depth)

### JWT
- Access token: short-lived, held in memory on frontend (Phase 1)
- Refresh token: rotated on use; stored in sessionStorage with strict CSP (Phase 1)
- Secret: read from env var `JWT_SECRET` (min 32 bytes); fails fast in prod if unset

### Webhook Security
- Razorpay: HMAC-SHA256 signature verified against `X-Razorpay-Signature` header
- Missing/invalid signature → 401 Unauthorized (`WebhookSignatureException`)
- Idempotency: DB-backed via `PaymentWebhookEventRepository.findByPaymentProviderAndProviderEventId()`

### CORS
- Dev profile: `http://localhost:5173` only
- Prod profile: `CORS_ALLOWED_ORIGINS` env var; never `*` with credentials

### OpenAPI / Swagger
- Dev: publicly accessible at `/v3/api-docs` and `/swagger-ui`
- Prod: restricted to `SUPER_ADMIN` role

### Production Fail-Fast
`ProdEnvironmentValidator` (active only on `prod` profile) fails startup with a clear message if any of these env vars are absent:
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`
