package com.goldenlife.backend.integration.contract.support;

public interface SupportReferenceContract {
    record TicketReference(Long ticketId, Long customerId, Long orderId, Long paymentId, Long membershipId,
            Long deliveryId) {
    }

    boolean validateReferenceOwnership(TicketReference reference);
}
