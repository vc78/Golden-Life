# Golden Life Backend — API Documentation

OpenAPI / Swagger UI is enabled in `dev` profile at `/swagger-ui.html` and `/v3/api-docs` (and restricted to `SUPER_ADMIN` in `prod`).

## Key Endpoint Groups

- **Auth (`/api/v1/auth`):** `POST /login`, `POST /google`, `POST /refresh`, `POST /logout`, `POST /logout-all`, `POST /otp/send`, `POST /otp/verify`, `POST /verify-mobile`, `POST /verify-email`, `POST /password/change`, `POST /password/forgot`, `POST /password/reset`, `GET /sessions`, `DELETE /sessions/{id}`, `GET /me`.
- **Users & Admin (`/api/v1/customers`, `/api/v1/admin/users`):** `POST /api/v1/customers/register`, profile & address CRUD, `GET /api/v1/admin/users`, `PATCH /api/v1/admin/users/{id}/status`, `POST /api/v1/admin/users/admins`, `POST /api/v1/admin/users/{id}/password-reset`.
- **Catalog (`/api/v1/catalog`):** Public products/categories/brands/reviews + `/admin/**` CRUD.
- **Cart (`/api/v1/cart`):** `POST /validate`, `POST /checkout-preview`.
- **Orders (`/api/v1/orders`, `/api/v1/admin/orders`):** Order creation, cancellation, returns, invoices.
- **Payments (`/api/v1/payments`, `/api/v1/admin/payments`):** `GET /methods`, `POST /initiate`, `POST /verify`, `POST /webhooks/{provider}`, refunds, reconciliation.
- **Memberships (`/api/v1/memberships`, `/api/v1/admin/memberships`):** Plans, applications, kits, benefits, renewals.
- **Inventory (`/api/v1/inventory`):** Warehouses, stock, batches, transfers, adjustments, alerts.
- **Procurement (`/api/v1/admin/procurement`):** Suppliers, purchase orders, approvals, goods receipts.
- **Delivery (`/api/v1/delivery`):** Partners, assignments, status transitions, tracking events, proofs.
- **Support (`/api/v1/support`):** Customer tickets, agent queue, admin management, SLA & surveys.
- **Partner (`/api/v1/partners`):** `GET /eligible`.
- **Finance (`/api/v1/admin/finance`):** Chart of accounts, financial transactions.
- **Notification (`/api/v1/notifications`):** `GET /me`, `PATCH /{id}/read`, `POST /admin/process-queue`.
- **Marketing (`/api/v1/marketing`, `/api/v1/admin/marketing`):** Campaigns, promotions, coupons, validation, redemption.
- **Compliance (`/api/v1/compliance`):** Consents, privacy requests (DSAR), admin review.
- **Analytics (`/api/v1/analytics`):** Executive dashboard, KPIs, reports.
