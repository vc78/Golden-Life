# Inventory module

## Existing tables identified
- `warehouses`
- `warehouse_locations`
- `inventory_stock`
- `inventory_batches`
- `inventory_transactions`
- `inventory_reservations`
- `inventory_adjustments`
- `inventory_alerts`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
