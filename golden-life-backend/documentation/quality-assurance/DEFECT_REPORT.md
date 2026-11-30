# Defect Report

| Severity | Defect | Evidence | Required External Change |
|---|---|---|---|
| High | JWT bearer filter not registered | `SecurityConfig` lacks `addFilterBefore`; `@EnableMethodSecurity` is absent | SecurityConfig and auth filter integration |
| High | Cart implementation missing | Cart module contains only package skeleton | Cart module implementation |
| High | Analytics implementation missing | Analytics module contains only package skeleton | Analytics module implementation |
| High | Finance implementation missing | Finance module contains only package skeleton | Finance module implementation |
| High | Marketing implementation missing | Marketing module contains only package skeleton | Marketing module implementation |
| High | Notification implementation missing | Notification module contains only package skeleton | Notification module implementation |
| High | Compliance implementation missing | Compliance module contains only package skeleton | Compliance module implementation |
| High | Partner implementation missing | Partner module contains only package skeleton | Partner module implementation |
| High | Delivery workflow missing | Delivery entities exist but no repository, service or controller implementation | Delivery module implementation |
| Medium | Product discount signed/unsigned mismatch | `ProductDiscount.minimumQuantity` vs database `INT UNSIGNED` | Catalog entity/repository or agreed database change |
| Medium | Deprecated error properties | `server.error.include-message` and `server.error.include-binding-errors` | application.properties external change |
| Medium | Support direct cross-module repository access | Support service imports Order, Membership and User repositories | Support integration adapters |
| Medium | Missing durable event infrastructure | Only in-process Spring events are available | Existing outbox table or approved broker/infrastructure |
| Medium | External providers not configured | OTP, notification, storage and provider health cannot be verified | Environment and provider configuration |
