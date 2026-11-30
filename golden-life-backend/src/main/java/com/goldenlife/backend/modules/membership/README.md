# Membership module

## Existing tables identified
- `customer_memberships`
- `membership_plans`
- `membership_applications`
- `membership_benefits`
- `membership_plan_benefits`
- `membership_kits`
- `membership_kit_items`
- `membership_payments`
- `membership_status_history`
- `membership_benefit_usage`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
