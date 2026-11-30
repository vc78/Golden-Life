# Payment module

## Existing tables identified
- `payments`
- `payment_transactions`
- `payment_methods`
- `payment_refunds`
- `payment_gateway_logs`
- `payment_webhook_events`
- `payment_audit_logs`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
