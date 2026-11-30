# Order module

## Existing tables identified
- `orders`
- `order_items`
- `order_addresses`
- `order_status_history`
- `order_cancellations`
- `order_returns`
- `order_return_items`
- `order_refunds`
- `order_invoices`
- `order_shipments`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
