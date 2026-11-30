# Golden Life Backend — Database Audit

**Audit Date:** 2026-11-30  
**Database Engine:** MySQL 8.0.40  
**Schemas Inspected:**
- `golden_life_db` (293 tables — production/source-of-truth schema)
- `golden_life_dev_db` (294 tables — `golden_life_db` tables + `flyway_schema_history`)

---

## 1. Schema Verification

- `spring.jpa.hibernate.ddl-auto=validate` is enabled in `application.yml`.
- `V1__baseline.sql` (Flyway) matches `golden_life_db` (all 293 tables).
- Hibernate `EntityManagerFactory` initializes cleanly with `ddl-auto=validate` against `golden_life_dev_db` for all existing entities.
- No destructive operations (`DROP`, `TRUNCATE`, `RESET`) were performed on `golden_life_db`.

---

## 2. Table Coverage by Module

| Module | Tables in `golden_life_db` | Entity Mapping Status |
|---|---|---|
| `user` | `users`, `customer_profiles`, `customer_addresses`, `customer_wallets`, `wallet_transactions`, `roles`, `permissions`, `role_permissions`, `user_roles`, `user_activity_logs`, `user_security_settings` | Mapped (12 entities) |
| `auth` | `user_sessions`, `user_otps`, `user_devices`, `user_login_history` (+ `users` ref) | Mapped (6 entities) |
| `security` | `security_audit_logs`, `security_policies`, `security_policy_assignments`, `security_incidents`, `security_risk_assessments`, etc. | Mapped (2 core entities + 56 module files; remaining security_* tables are extended compliance/training tables) |
| `catalog` | `products`, `product_variants`, `product_categories`, `brands`, `product_discounts`, `product_attributes`, `product_attribute_values`, `product_images`, `product_price_history`, `product_related_items`, `product_reviews`, `product_tags`, `product_tag_mapping` | Mapped (12 entities) |
| `cart` | **None** (`carts` / `cart_items` do not exist in `golden_life_db`) | Stateless validation/calculation APIs recommended; migration proposal documented if persistent cart is required |
| `order` | `orders`, `order_items`, `order_addresses`, `order_cancellations`, `order_invoices`, `order_notes`, `order_refunds`, `order_returns`, `order_return_items`, `order_status_history` (+ `order_shipments`, `order_shipment_items`) | Mapped (11 entities) |
| `payment` | `payments`, `payment_methods`, `payment_transactions`, `payment_refunds`, `payment_refund_transactions`, `payment_webhook_events`, `payment_gateway_logs`, `payment_audit_logs`, `payment_reconciliations`, `payment_reconciliation_items` | Mapped (10 entities) |
| `membership` | `membership_plans`, `membership_applications`, `customer_memberships`, `membership_kits`, `membership_kit_items`, `membership_benefits`, `membership_plan_benefits`, `membership_benefit_usage`, `membership_payments`, `membership_renewals`, `membership_status_history`, `membership_audit_logs` | Mapped (11 entities) |
| `inventory` | `warehouses`, `warehouse_locations`, `inventory_stock`, `inventory_batches`, `inventory_reservations`, `inventory_transactions`, `inventory_adjustments`, `inventory_alerts`, `stock_transfers`, `stock_transfer_items` | Mapped (10 entities) |
| `procurement` | `suppliers`, `supplier_contacts`, `supplier_documents`, `supplier_products`, `supplier_price_history`, `supplier_performance`, `purchase_orders`, `purchase_order_items`, `goods_receipts`, `goods_receipt_items`, `supplier_invoices`, `supplier_invoice_items`, `supplier_payments` | Mapped (13 entities, 10 repos) |
| `delivery` | `delivery_partners`, `delivery_executives`, `delivery_zones`, `delivery_charges`, `delivery_routes`, `delivery_route_stops`, `delivery_assignments`, `delivery_attempts`, `delivery_proofs`, `delivery_status_history`, `delivery_tracking_events`, `delivery_feedback` | Mapped (11 entities; `delivery_feedback` unmapped) |
| `support` | `support_tickets`, `support_categories`, `support_priorities`, `support_sla_policies`, `support_assignments`, `support_messages`, `support_internal_notes`, `support_attachments`, `support_escalations`, `support_status_history`, `support_satisfaction_surveys`, `support_audit_logs` | Mapped (11 entities) |
| `partner` | **None** (`delivery_partners` is owned by `delivery`; `referral_programs`, `referral_relationships`, `referral_rewards` exist) | Partner eligibility / referral integration |
| `finance` | `chart_of_accounts`, `journal_entries`, `journal_entry_lines`, `financial_transactions`, `financial_periods`, `bank_accounts`, `bank_reconciliations`, `business_expenses`, `expense_categories`, `expense_approvals`, `tax_categories`, `tax_rates` | **Unmapped (0 entities)** — needs JPA entities matching exact MySQL DDL |
| `notification` | `notifications`, `notification_events`, `notification_queue`, `notification_templates`, `notification_channels`, `notification_delivery_logs`, `notification_preferences`, `notification_recipients`, `email_logs`, `sms_logs`, `whatsapp_logs`, `push_notification_tokens` | **Unmapped (0 entities)** — needs JPA entities matching exact MySQL DDL |
| `analytics` | `analytics_events`, `analytics_event_properties`, `analytics_page_views`, `analytics_sessions`, `kpi_definitions`, `kpi_measurements`, `report_definitions`, `report_categories`, `report_execution_logs` | Mapped (9 entities) |
| `marketing` | `marketing_campaigns`, `marketing_channels`, `campaign_audiences`, `campaign_channels`, `campaign_events`, `coupon_codes`, `coupon_redemptions`, `promotions`, `promotion_rules` | Mapped (9 entities, 9 repos) |
| `compliance` | `compliance_frameworks`, `compliance_requirements`, `compliance_assessments`, `compliance_action_plans`, `compliance_evidence`, `compliance_audit_logs`, `user_consents`, `consent_management_records`, `consent_audit_logs`, `data_access_requests`, `data_access_request_logs`, `data_correction_requests`, `data_correction_request_logs`, `data_deletion_requests`, `data_deletion_logs`, `data_retention_policies` | **Unmapped (0 entities)** — needs JPA entities matching exact MySQL DDL |

---

## 3. Integrity & Type Mapping Notes

- All new JPA entities for `finance`, `notification`, and `compliance` MUST match exact MySQL `INT UNSIGNED` / `BIGINT UNSIGNED` / `TINYINT UNSIGNED` (`Byte`), `DECIMAL(p, s)`, `ENUM(...)`, and `JSON` column definitions in `golden_life_db` so `spring.jpa.hibernate.ddl-auto=validate` continues to pass.
- No schema changes are applied to `golden_life_db` without an explicit migration proposal.
