# Golden Life Backend — End-to-End Workflows

1. **Customer Purchase Workflow:**
   `POST /api/v1/customers/register` → OTP/email verify → `POST /api/v1/auth/login` (or `/google`) → `GET /api/v1/catalog/products` → `POST /api/v1/cart/validate` → `POST /api/v1/orders` (reserves inventory) → `POST /api/v1/payments/initiate` (creates Razorpay order) → `POST /api/v1/payments/verify` or `/webhooks/razorpay` → `OrderStatusCallbackService` confirms order, posts to `finance`, queues `notification` → `POST /api/v1/delivery/assignments`.
2. **Payment Failure & Compensation:**
   Gateway failure/webhook → payment marked `FAILED` → order cancelled/updated → inventory reservations released.
3. **Membership Workflow:**
   `GET /api/v1/memberships/plans` → application & kit selection → `POST /api/v1/orders` (orderType `MEMBERSHIP`) → Razorpay payment → verified capture → `PaymentMembershipNotificationPort` activates membership & kit fulfillment → notification queued.
4. **Procurement Workflow:**
   `POST /api/v1/admin/procurement/suppliers` → `POST /purchase-orders` → `POST /purchase-orders/{id}/approve` → `POST /goods-receipts` (updates PO status, posts accepted stock via `ProcurementGoodsReceiptIntakeService`, posts accounting entry via `FinancePostingContract`).
5. **Delivery Workflow:**
   `POST /api/v1/delivery/assignments` → `PATCH /assignments/{id}/status` (`ACCEPTED` → `PICKED_UP` → `IN_TRANSIT` → `OUT_FOR_DELIVERY` → `DELIVERED`) → `POST /assignments/{id}/proof` → `DeliveryCompletedEvent` published.
6. **Compliance Workflow:**
   `POST /api/v1/compliance/consents` → `POST /api/v1/compliance/privacy-requests` → `PATCH /api/v1/compliance/admin/privacy-requests/{id}` (audit logged in `compliance_audit_logs`; does not directly delete other modules' tables).
