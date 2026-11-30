# Support module

## Existing tables identified
- `support_tickets`
- `support_categories`
- `support_priorities`
- `support_assignments`
- `support_messages`
- `support_attachments`
- `support_status_history`
- `support_escalations`
- `support_sla_policies`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
