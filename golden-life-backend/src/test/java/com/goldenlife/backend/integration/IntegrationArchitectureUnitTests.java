package com.goldenlife.backend.integration;

import com.goldenlife.backend.integration.contract.catalog.CatalogVariantLookup;
import com.goldenlife.backend.integration.contract.inventory.InventoryReservationContract;
import com.goldenlife.backend.integration.contract.membership.MembershipActivationContract;
import com.goldenlife.backend.integration.event.definition.*;
import com.goldenlife.backend.integration.event.publisher.SpringIntegrationEventPublisher;
import com.goldenlife.backend.integration.idempotency.InMemoryIdempotencyRegistry;
import com.goldenlife.backend.integration.idempotency.IntegrationIdempotencyKeyGenerator;
import com.goldenlife.backend.integration.workflow.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IntegrationArchitectureUnitTests {
    @Test
    @DisplayName("Idempotency registry prevents duplicate event publication")
    void duplicateEventPublication() {
        InMemoryIdempotencyRegistry registry = new InMemoryIdempotencyRegistry();
        ApplicationEventPublisher springPublisher = mock(ApplicationEventPublisher.class);
        SpringIntegrationEventPublisher publisher = new SpringIntegrationEventPublisher(springPublisher, registry);
        PaymentSucceededEvent event = new PaymentSucceededEvent(
                "event-1", "PAYMENT_SUCCEEDED", "payment", "PAYMENT", "10", Instant.now(), "1",
                "payment-confirm-10", 10L, 20L, new BigDecimal("100.00"), "INR");
        publisher.publish(event);
        publisher.publish(event);
        verify(springPublisher, times(1)).publishEvent(event);
        assertTrue(registry.isPublished("payment-confirm-10"));
    }

    @Test
    @DisplayName("Contract validation rejects invalid identifier and amount")
    void contractValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new CatalogVariantLookup.VariantSnapshot(0L, 1L, "SKU", BigDecimal.TEN, "INR"));
        assertThrows(IllegalArgumentException.class,
                () -> new InventoryReservationContract.ReservationRequest("", 10L, 20L,
                        Map.of(1L, BigDecimal.ONE)));
        assertThrows(IllegalArgumentException.class,
                () -> new MembershipActivationContract.ActivationRequest(0L, 1L, 2L, "activation-key"));
    }

    @Test
    @DisplayName("Idempotency key is deterministic and scoped")
    void idempotencyKey() {
        String first = IntegrationIdempotencyKeyGenerator.forOperation("confirm-payment", "ORDER", 10L,
                "provider-ref-1");
        String second = IntegrationIdempotencyKeyGenerator.forOperation("confirm-payment", "ORDER", 10L,
                "provider-ref-1");
        assertEquals(first, second);
        assertEquals(32, first.length());
    }

    @Test
    @DisplayName("Checkout plan includes ownership, reserve, payment and compensation steps")
    void checkoutPlan() {
        CheckoutWorkflowPlan plan = CheckoutWorkflowPlan.create("checkout-10-1");
        assertTrue(plan.steps().stream().anyMatch(s -> s.owningModule().equals("inventory")));
        assertTrue(plan.steps().stream().anyMatch(s -> s.owningModule().equals("payment")));
        assertTrue(plan.compensationSteps().stream().anyMatch(s -> s.name().equals("release-inventory")));
    }

    @Test
    @DisplayName("Membership activation plan requires verified payment before activation")
    void membershipPlan() {
        MembershipActivationPlan plan = MembershipActivationPlan.create("membership-10-1");
        int paymentIndex = plan.steps().indexOf(
                plan.steps().stream().filter(s -> s.name().equals("confirm-payment")).findFirst().orElseThrow());
        int activationIndex = plan.steps().indexOf(
                plan.steps().stream().filter(s -> s.name().equals("activate-membership")).findFirst().orElseThrow());
        assertTrue(paymentIndex < activationIndex);
    }

    @Test
    @DisplayName("Payment failure compensation releases inventory and notifies customer")
    void paymentFailureCompensation() {
        PaymentFailureCompensationPlan plan = PaymentFailureCompensationPlan.create("payment-10", 10L);
        assertTrue(plan.compensationSteps().stream().anyMatch(s -> s.name().equals("release-reservation")));
        assertTrue(plan.compensationSteps().stream().anyMatch(s -> s.name().equals("notify-customer")));
    }
}
