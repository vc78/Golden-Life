# Catalog module

## Existing tables identified
- `products`
- `product_categories`
- `brands`
- `product_variants`
- `product_images`
- `product_attributes`
- `product_attribute_values`
- `product_reviews`
- `product_tags`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
