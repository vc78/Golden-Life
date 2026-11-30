# Analytics module

## Existing tables identified
- `analytics_events`
- `analytics_event_properties`
- `analytics_sessions`
- `analytics_page_views`
- `kpi_definitions`
- `kpi_measurements`
- `dashboard_definitions`
- `dashboard_widgets`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
