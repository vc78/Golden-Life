# Database Validation

## Configuration
- `spring.jpa.hibernate.ddl-auto=validate` remains configured.
- No schema or database modification was performed.

## Verified Defect
Entity: `com.goldenlife.backend.catalog.entity.ProductDiscount`
Field: `minimumQuantity`
Java type: `long`
Database metadata: `product_discounts.minimum_quantity` as `INT UNSIGNED NOT NULL`, default `1`.

This is a signed Java 64-bit versus unsigned MySQL 32-bit mismatch risk and may prevent Hibernate context startup or schema validation. Exact source/entity correction or database change is outside the permitted QA source-scope and must be decided by the catalog owner.

## Additional Verified Mismatches
- `support_escalations.escalation_level`: database `TINYINT UNSIGNED`, entity initially mapped `SHORT`/`SMALLINT`; corrected entity to `Byte`.
- `support_priorities.priority_level`: database `TINYINT UNSIGNED`, entity initially mapped `Short`; corrected entity to `Byte`.
- `delivery_route_stops`: source file was empty and prevented compilation; recreated from the actual DDL.

## Other Validation Status
- DDL validation for all 981 source entities was not completed by a successful full application context.
- Foreign keys, decimal precision, enum mappings and transaction rollback behavior remain NOT TESTED.
- No destructive test database or Testcontainers infrastructure was available.

Startup remained blocked by sequential Hibernate validation until all mismatches are corrected and another full startup run completes.
