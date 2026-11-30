# Compliance module

## Existing tables identified
- `compliance_frameworks`
- `compliance_requirements`
- `compliance_assessments`
- `compliance_evidence`
- `compliance_action_plans`
- `consent_audit_logs`
- `data_access_requests`
- `data_correction_requests`
- `data_deletion_requests`

## Layers
- `controller`: REST endpoints; no business logic.
- `service`: business rules and transaction boundaries.
- `repository`: Spring Data JPA access.
- `entity`: JPA mappings to existing MySQL tables.
- `dto`: validated API request/response models.
- `mapper`: entity/DTO conversion.

Inspect each table's exact DDL before implementing entities. Reuse existing tables; do not guess columns or relationships.
