# Notification module

## Existing tables identified
- `notifications`
- `notification_events`
- `notification_queue`
- `notification_templates`
- `notification_channels`
- `notification_delivery_logs`
- `notification_preferences`
- `sms_logs`
- `email_logs`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
