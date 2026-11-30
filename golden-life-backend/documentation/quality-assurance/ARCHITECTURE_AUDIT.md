# Architecture Audit

## Scope
Evidence-based inspection of the 18 business modules, shared infrastructure, integration architecture, source files, REST controllers, entities, repositories, services, security configuration, and database metadata.

## Module Inventory
The modules are User, Auth, Security, Catalog, Cart, Order, Payment, Membership, Inventory, Procurement, Delivery, Support, Partner, Finance, Notification, Analytics, Marketing, and Compliance.

Cart, Analytics, Compliance, Finance, Marketing, Notification, and Partner are package skeletons. Delivery has entities and enums but no repository/service/controller implementation. Procurement has entities and repositories but no controllers or complete service workflow.

## Ownership
- User: users, profiles, addresses, consent-related user data.
- Auth: credentials, sessions, tokens, OTP state.
- Security: roles, permissions, authorization decisions.
- Catalog: products, variants, prices, discounts.
- Cart: cart state; implementation missing.
- Order: order lifecycle and snapshots.
- Payment: provider transactions and refunds.
- Membership: applications, memberships, benefits and kit state.
- Inventory: stock, reservations, batches and movements.
- Procurement: supplier and purchase receiving data.
- Delivery: delivery entities exist but workflow implementation is incomplete.
- Support: tickets, conversations, assignments, SLA and surveys.
- Partner: no implementation beyond package skeleton.
- Finance: no implementation beyond package skeleton.
- Notification: no implementation beyond package skeleton.
- Analytics: no implementation beyond package skeleton.
- Marketing: no implementation beyond package skeleton.
- Compliance: no implementation beyond package skeleton.

## Dependency Findings
- Implemented module integration adapters exist for Catalog-Inventory, Order-Inventory, Order-Payment, and Membership-Payment.
- Support directly imports User, Order and Membership repositories rather than consuming integration contracts.
- Several Order and Membership integration ports have no implementation, including cart, delivery, promotion, invoice document and kit eligibility ports.
- No Spring application events or event listeners existed before Module 20; they have now been introduced only in the integration package.

## Defects
### Critical
- No critical source compilation defect was found in the final clean compile.

### High
- JWT filter exists but is not attached to `SecurityFilterChain`; `@EnableMethodSecurity` is absent.
- Skeleton modules prevent complete cross-module workflows.
- Support previously had direct repository coupling and remains outside the permitted Module 20 modification scope.
- Several declared integration ports are missing implementations.

### Medium
- `product_discounts.minimum_quantity` database mismatch requires external source correction.
- Legacy `server.error.*` properties are deprecated under Spring Boot 4.2 behavior.
- In-memory events are process-local and are lost across restart or transaction failure.
