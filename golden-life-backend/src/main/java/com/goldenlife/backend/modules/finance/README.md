# Finance module

## Existing tables identified
- `chart_of_accounts`
- `journal_entries`
- `journal_entry_lines`
- `financial_transactions`
- `financial_periods`
- `bank_accounts`
- `bank_reconciliations`
- `business_expenses`
- `expense_categories`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
