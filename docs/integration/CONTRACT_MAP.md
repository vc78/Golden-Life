# Golden Life — Contract Map

> **Last Updated:** 2026-11-29  
> **Phase:** 0 → 1 (in progress)

Maps each frontend API call (from `src/services/**`) to its backend route.
Payload shape mismatches and status are noted.

**Base URL alignment (Phase 1 fix):**
- Frontend currently: `baseURL = env.apiBaseUrl` (e.g. `http://localhost:8080`), then paths like `/api/products`
- Backend routes: `/api/v1/...`
- Fix: set `baseURL = "${VITE_API_BASE_URL}/api/v1"`, update all paths to strip leading `/api` prefix

---

## Status Legend

| Status | Meaning |
|--------|---------|
| ✅ MAPPED | Frontend path maps to a backend route; shape compatible |
| ⚠️ SHAPE | Path maps but payload/response shape differs; needs adapter |
| ❌ NO_BACKEND | No backend endpoint exists; descoped or future work |
| 🔧 PATH_FIX | Path will match once base URL is corrected |

---

## catalogueService.ts

| # | Frontend Call | Frontend Path | Backend Route | Status | Notes |
|---|--------------|--------------|--------------|--------|-------|
| 1 | `getActiveDomains` | `GET /api/domains` | — | ❌ NO_BACKEND | "Domains" concept does not exist in backend. Catalog is flat categories. DESCOPED. |
| 2 | `getDomainBySlug` | `GET /api/domains/{slug}` | — | ❌ NO_BACKEND | Same as above. DESCOPED. |
| 3 | `getCategoryTree` | `GET /api/categories/tree` | `GET /api/v1/catalog/categories` | ⚠️ SHAPE | Backend returns flat list or paged; frontend expects tree `CategoryNode[]`. Needs adapter. |
| 4 | `getHomepageConfig` | `GET /api/homepage` | — | ❌ NO_BACKEND | No homepage CMS in backend. DESCOPED. |
| 5 | `getProducts` | `GET /api/products` | `GET /api/v1/catalog/products` | ⚠️ SHAPE | Path maps after baseURL fix. Backend returns `PagedResponse<T>`; frontend expects `PaginatedResponse<T>`. Need `unwrapPage()` adapter. |
| 6 | `getProductById/Slug` | `GET /api/products/{id}` | `GET /api/v1/catalog/products/{id:\d+}` | ⚠️ SHAPE | Backend uses numeric Long IDs only (no slug lookup). Frontend may pass slug. Need ID resolution. |
| 7 | `getFeaturedProducts` | `GET /api/products/featured` | `GET /api/v1/catalog/products?featured=true` (or similar) | ⚠️ SHAPE | Needs backend endpoint verification. |
| 8 | `getProductSuggestions` | `GET /api/products/suggestions` | — | ❌ NO_BACKEND | Not implemented in backend. DESCOPED for Phase 0. |

---

## adminCatalogueService.ts

| # | Frontend Call | Frontend Path | Backend Route | Status | Notes |
|---|--------------|--------------|--------------|--------|-------|
| 9 | `getDomains` | `GET /api/admin/domains` | — | ❌ NO_BACKEND | DESCOPED. |
| 10 | `createDomain` | `POST /api/admin/domains` | — | ❌ NO_BACKEND | DESCOPED. |
| 11 | `updateDomain` | `PUT /api/admin/domains/{id}` | — | ❌ NO_BACKEND | DESCOPED. |
| 12 | `createCategory` | `POST /api/admin/categories` | `POST /api/v1/catalog/admin/categories` | ⚠️ SHAPE | Path fix + shape verification needed. Admin only. |
| 13 | `getAdminProducts` | `GET /api/admin/products` | `GET /api/v1/catalog/admin/products` | ⚠️ SHAPE | Path fix + `unwrapPage()` needed. |
| 14 | `createProduct` | `POST /api/admin/products` | `POST /api/v1/catalog/admin/products` | ⚠️ SHAPE | Path fix + payload shape verification. |
| 15 | `updateProductStatus` | `PATCH /api/admin/products/{id}` | `PATCH /api/v1/catalog/admin/products/{id}` | ⚠️ SHAPE | Path fix needed. |
| 16 | `createProductVariant` | `POST /api/admin/products/{id}/variants` | `POST /api/v1/catalog/admin/products/{id}/variants` | ⚠️ SHAPE | Path fix needed. |
| 17 | `getBanners` | `GET /api/admin/homepage/banners` | — | ❌ NO_BACKEND | DESCOPED. |
| 18 | `createBanner` | `POST /api/admin/homepage/banners` | — | ❌ NO_BACKEND | DESCOPED. |
| 19 | `getSections` | `GET /api/admin/homepage/sections` | — | ❌ NO_BACKEND | DESCOPED. |
| 20 | `createSection` | `POST /api/admin/homepage/sections` | — | ❌ NO_BACKEND | DESCOPED. |

---

## cartService.ts

| # | Frontend Call | Frontend Path | Backend Route | Status | Notes |
|---|--------------|--------------|--------------|--------|-------|
| 21 | `getCart` | `GET /api/cart` | — | ❌ NO_BACKEND | No cart endpoint in backend. Backend uses order items directly. DESCOPED (use localStorage until cart module implemented). |
| 22 | `addToCart` | `POST /api/cart/items` | — | ❌ NO_BACKEND | DESCOPED. |
| 23 | `updateCartItem` | `PATCH /api/cart/items/{id}` | — | ❌ NO_BACKEND | DESCOPED. |
| 24 | `removeCartItem` | `DELETE /api/cart/items/{id}` | — | ❌ NO_BACKEND | DESCOPED. |
| 25 | `applyCoupon` | `POST /api/cart/coupon` | `POST /api/v1/orders` with `couponCode` field | ⚠️ SHAPE | Backend applies coupon at order creation time, not as a separate cart step. Restructure frontend flow. |
| 26 | `removeCoupon` | `DELETE /api/cart/coupon` | — | ❌ NO_BACKEND | Backend has no remove-coupon endpoint. |
| 27 | `checkout` | `POST /api/checkout` | `POST /api/v1/orders` | ⚠️ SHAPE | Backend checkout = `POST /orders` (items[], couponCode, idempotencyKey) → `POST /payments/initiate` → Razorpay → `POST /payments/verify`. Frontend sends single `/checkout` call. Full flow redesign needed. |
| 28 | `checkServiceability` | `GET /api/serviceability` | — | ❌ NO_BACKEND | DESCOPED. |

---

## membershipService.ts

| # | Frontend Call | Frontend Path | Backend Route | Status | Notes |
|---|--------------|--------------|--------------|--------|-------|
| 29 | `getMembershipOverview` | `GET /api/memberships/overview` | — | ❌ NO_BACKEND | No overview endpoint. Use `GET /api/v1/memberships/me` instead. ⚠️ SHAPE. |
| 30 | `getMembershipPlans` | `GET /api/memberships/plans` | `GET /api/v1/memberships/plans` | ✅ MAPPED | Path fix only (baseURL). Shape needs verification (backend has `PagedResponse`). |
| 31 | `getMyMembership` | `GET /api/memberships/me` | `GET /api/v1/memberships/me` | ✅ MAPPED | Path fix only. Shape differs: backend `MembershipStatus` vs frontend `MembershipStatus`. Verify fields. |
| 32 | `getMembershipProducts` | `GET /api/memberships/products` | `GET /api/v1/catalog/products?membershipOnly=true` (verify) | ⚠️ SHAPE | Needs backend endpoint verification. |
| 33 | `validateKit` | `POST /api/memberships/validate-kit` | `POST /api/v1/memberships/validate-kit` (verify) | ⚠️ SHAPE | Needs endpoint verification. |
| 34 | `checkoutMembership` | `POST /api/memberships/checkout` | `POST /api/v1/orders` + `POST /api/v1/payments/initiate` | ⚠️ SHAPE | Same multi-step checkout flow as regular orders. Restructure. |
| 35 | `getBenefitCategories` | `GET /api/benefits/categories` | — | ❌ NO_BACKEND | No benefits endpoint. DESCOPED. |
| 36 | `getBenefitDetail` | `GET /api/benefits/{id}` | — | ❌ NO_BACKEND | DESCOPED. |
| 37 | `accessDocument` | `POST /api/benefits/documents/{id}/access` | — | ❌ NO_BACKEND | DESCOPED. |
| 38 | `getServices` | `GET /api/services` | — | ❌ NO_BACKEND | DESCOPED. |
| 39 | `getServiceRequests` | `GET /api/services/requests` | — | ❌ NO_BACKEND | DESCOPED. |
| 40 | `createServiceRequest` | `POST /api/services/requests` | — | ❌ NO_BACKEND | DESCOPED. |
| 41 | `updateServiceRequest` | `POST /api/services/requests/{id}/cancel` (etc.) | — | ❌ NO_BACKEND | DESCOPED. |
| 42 | `cancelServiceRequest` | `POST /api/services/requests/{id}/cancel` | — | ❌ NO_BACKEND | DESCOPED. |
| 43 | `getReferralSummary` | `GET /api/referrals/me` | — | ❌ NO_BACKEND | DESCOPED. |
| 44 | `getReferralTracking` | `GET /api/referrals/tracking` | — | ❌ NO_BACKEND | DESCOPED. |
| 45 | `getRewardTransactions` | `GET /api/rewards/transactions` | — | ❌ NO_BACKEND | DESCOPED. |

---

## assistanceService.ts (ALL DESCOPED)

| # | Frontend Call | Frontend Path | Backend Route | Status |
|---|--------------|--------------|--------------|--------|
| 46 | `getHighlights` | `GET /api/assistance/highlights` | — | ❌ NO_BACKEND |
| 47 | `search` | `GET /api/assistance/search` | — | ❌ NO_BACKEND |
| 48 | `createRequest` | `POST /api/assistance/requests` | — | ❌ NO_BACKEND |
| 49 | `getInsurancePlans` | `GET /api/assistance/insurance/plans` | — | ❌ NO_BACKEND |
| 50 | `getRealEstate` | `GET /api/assistance/real-estate` | — | ❌ NO_BACKEND |
| 51 | `getPropertyById` | `GET /api/assistance/real-estate/{id}` | — | ❌ NO_BACKEND |
| 52 | `createPropertyListing` | `POST /api/assistance/real-estate` | — | ❌ NO_BACKEND |
| 53 | `getEducation` | `GET /api/assistance/education` | — | ❌ NO_BACKEND |
| 54 | `getHealthcare` | `GET /api/assistance/healthcare` | — | ❌ NO_BACKEND |
| 55 | `getBusiness` | `GET /api/assistance/business` | — | ❌ NO_BACKEND |
| 56 | `getJobs` | `GET /api/assistance/jobs` | — | ❌ NO_BACKEND |
| 57 | `createJob` | `POST /api/assistance/jobs` | — | ❌ NO_BACKEND |

All Assistance Hub features are DESCOPED from Phase 0–5 launch. The module has zero backend support.

---

## Summary

| Status | Count |
|--------|-------|
| ✅ MAPPED (path fix only) | 2 |
| ⚠️ SHAPE (path + adapter needed) | 12 |
| ❌ NO_BACKEND (descoped) | 43 |
| **Total** | **57** |

**Phase 1 work:** Fix base URL in `client.ts`, implement `unwrapPage()` adapter, wire auth endpoints (login/register/refresh/me/logout — not counted above as they're new). Wire 2 fully mapped + 12 shape-fixable calls.
