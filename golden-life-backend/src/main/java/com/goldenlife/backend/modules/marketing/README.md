# Marketing module

## Existing tables identified
- `marketing_campaigns`
- `marketing_channels`
- `campaign_audiences`
- `campaign_channels`
- `campaign_events`
- `coupon_codes`
- `coupon_redemptions`
- `promotions`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
