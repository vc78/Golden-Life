# Security module

## Existing tables identified
- `roles`
- `permissions`
- `role_permissions`
- `user_roles`
- `security_policies`
- `security_audit_logs`
- `security_incidents`
- `security_risk_assessments`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
