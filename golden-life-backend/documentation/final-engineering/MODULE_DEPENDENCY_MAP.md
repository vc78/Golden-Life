# Golden Life Backend — Module Dependency Map

## Integration Contracts (`com.goldenlife.backend.integration.contract.*`)

| Contract Interface | Implementing Module | Primary Consumers |
|---|---|---|
| `CatalogVariantLookup` | `catalog` (`CatalogVariantLookupAdapter`) | `cart`, `order` |
| `InventoryReservationContract` | `inventory` (`OrderInventoryReservationAdapter`) | `order`, `membership` |
| `CouponValidationContract` | `marketing` (`CouponValidationContractAdapter`) | `cart`, `order` |
| `DeliveryContract` | `delivery` (`DeliveryContractAdapter`) | `order` |
| `FinancePostingContract` | `finance` (`FinanceServiceImpl`) | `payment`, `procurement`, `order` |
| `NotificationPublishContract` | `notification` (`NotificationServiceImpl`) | `payment`, `order`, `membership`, `delivery` |
| `ConsentVerificationContract` | `compliance` (`ComplianceServiceImpl`) | `marketing`, `user` |
| `UserAuthIntegrationService` | `user` (`UserAuthIntegrationServiceImpl`) | `auth` |
| `PaymentMembershipNotificationPort` | `membership` | `payment` (`OrderStatusCallbackService`) |

## Domain Events (`com.goldenlife.backend.integration.event.definition.*`)

- `OrderCreatedEvent`, `PaymentSucceededEvent`, `PaymentFailedEvent`, `InventoryReservedEvent`, `InventoryReleasedEvent`, `MembershipActivatedEvent`, `DeliveryCompletedEvent`, `SupportTicketCreatedEvent`.
- **Reliability Note:** Events currently use Spring in-process `ApplicationEventPublisher` + `InMemoryIdempotencyRegistry` (non-durable across JVM restarts). Critical payment webhooks (`payment_webhook_events`) and financial postings (`financial_transactions.transaction_reference`) enforce DB-backed idempotency.
