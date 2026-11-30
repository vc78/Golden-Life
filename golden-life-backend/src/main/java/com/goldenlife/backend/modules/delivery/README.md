# Delivery module

## Existing tables identified
- `delivery_executives`
- `delivery_partners`
- `delivery_zones`
- `delivery_assignments`
- `delivery_routes`
- `delivery_route_stops`
- `delivery_tracking_events`
- `delivery_status_history`
- `delivery_proofs`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
