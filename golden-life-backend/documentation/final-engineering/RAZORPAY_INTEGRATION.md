# Razorpay Integration Guide

## Environment Variables (Backend Only)

```env
RAZORPAY_KEY_ID=rzp_test_...
RAZORPAY_KEY_SECRET=...
RAZORPAY_WEBHOOK_SECRET=...
```

> [!CAUTION]
> Never place `RAZORPAY_KEY_SECRET` or `RAZORPAY_WEBHOOK_SECRET` in frontend environment variables, JavaScript bundles, Git, API responses, or logs.

## Implemented Workflow (`RazorpayPaymentGateway` + `PaymentServiceImpl` + `PaymentWebhookServiceImpl`)

1. `POST /api/v1/payments/initiate` — Authenticates customer, locks/validates order, computes authoritative amount from the backend `OrderEntity` / `MembershipPlan`, creates Razorpay order (`POST /v1/orders`), and stores `payment` + `payment_transactions` records.
2. `POST /api/v1/payments/verify` — Verifies HMAC-SHA256 signature (`razorpay_order_id|razorpay_payment_id` with `RAZORPAY_KEY_SECRET`) using constant-time comparison.
3. `POST /api/v1/payments/webhooks/razorpay` — Verifies `X-Razorpay-Signature` against the raw request body using `RAZORPAY_WEBHOOK_SECRET` and enforces DB-backed webhook idempotency (`payment_webhook_events`).
4. `OrderStatusCallbackService` — On verified capture, confirms the `OrderEntity`, triggers `PaymentMembershipNotificationPort` for membership orders, posts to `FinancePostingContract`, and queues customer notification via `NotificationPublishContract`.
5. `PaymentRefundServiceImpl` — Supports authoritative refund initiation and gateway status tracking.
