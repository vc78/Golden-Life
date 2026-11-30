package com.goldenlife.backend.modules.membership.integration;

import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipRenewal;
import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.membership.enums.RenewalStatus;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPaymentRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipRenewalRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipStatusHistoryRepository;
import com.goldenlife.backend.modules.payment.integration.PaymentMembershipNotificationPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Receives verified webhook capture & refund confirmations from Payment module.
 */
@Component
public class MembershipPaymentNotificationAdapter implements PaymentMembershipNotificationPort {

    private final MembershipPaymentRepository membershipPaymentRepository;
    private final CustomerMembershipRepository membershipRepository;
    private final MembershipApplicationRepository applicationRepository;
    private final MembershipRenewalRepository renewalRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;

    public MembershipPaymentNotificationAdapter(
            MembershipPaymentRepository membershipPaymentRepository,
            CustomerMembershipRepository membershipRepository,
            MembershipApplicationRepository applicationRepository,
            MembershipRenewalRepository renewalRepository,
            MembershipStatusHistoryRepository statusHistoryRepository
    ) {
        this.membershipPaymentRepository = membershipPaymentRepository;
        this.membershipRepository = membershipRepository;
        this.applicationRepository = applicationRepository;
        this.renewalRepository = renewalRepository;
        this.statusHistoryRepository = statusHistoryRepository;
    }

    @Override
    @Transactional
    public void onMembershipPaymentCaptured(Long orderId, Long userId, Long paymentId, BigDecimal amount) {
        var mpOpt = membershipPaymentRepository.findByPayment_PaymentId(paymentId);
        if (mpOpt.isEmpty()) {
            return;
        }
        MembershipPayment mp = mpOpt.get();
        if (mp.getPaymentStatus() == MembershipPaymentStatus.SUCCESS) {
            return; // Idempotent webhook confirmation
        }
        if (amount == null || amount.compareTo(mp.getAmount()) < 0) {
            return; // Never activate on underpayment
        }

        LocalDateTime now = LocalDateTime.now();
        mp.setPaymentStatus(MembershipPaymentStatus.SUCCESS);
        mp.setPaidAt(now);
        membershipPaymentRepository.save(mp);

        CustomerMembership membership = membershipRepository.findWithLockByMembershipId(
                mp.getCustomerMembership().getMembershipId()
        ).orElseThrow();

        MembershipPlan plan = membership.getMembershipPlan();
        MembershipStatus previousStatus = membership.getMembershipStatus();

        // Check if this payment settles a renewal
        var renewalOpt = renewalRepository.findByPayment_PaymentId(paymentId);
        if (renewalOpt.isPresent()) {
            MembershipRenewal renewal = renewalOpt.get();
            renewal.setRenewalStatus(RenewalStatus.CONFIRMED);
            renewal.setConfirmedAt(now);
            if (plan.getValidityDays() != null) {
                LocalDate baseDate = membership.getMembershipEndDate() != null && membership.getMembershipEndDate().isAfter(LocalDate.now())
                        ? membership.getMembershipEndDate()
                        : LocalDate.now();
                LocalDate newExpiry = baseDate.plusDays(plan.getValidityDays());
                renewal.setNewExpiryDate(newExpiry);
                membership.setMembershipEndDate(newExpiry);
                membership.setExpirationDate(newExpiry.atTime(23, 59, 59));
            }
            renewalRepository.save(renewal);
            if (membership.getMembershipStatus() != MembershipStatus.ACTIVE) {
                membership.setMembershipStatus(MembershipStatus.ACTIVE);
                membershipRepository.save(membership);
                recordStatusHistory(membership, previousStatus, MembershipStatus.ACTIVE, "Membership renewed upon verified payment");
            }
            return;
        }

        // Initial activation
        if (previousStatus == MembershipStatus.PENDING_PAYMENT || previousStatus == MembershipStatus.PENDING_ACTIVATION) {
            membership.setMembershipStatus(MembershipStatus.ACTIVE);
            membership.setActivationDate(now);
            membership.setMembershipStartDate(now.toLocalDate());
            if (plan.getMembershipType() == MembershipType.TIME_BASED && plan.getValidityDays() != null) {
                LocalDate endDate = now.toLocalDate().plusDays(plan.getValidityDays());
                membership.setMembershipEndDate(endDate);
                membership.setExpirationDate(endDate.atTime(23, 59, 59));
            }
            membershipRepository.save(membership);

            MembershipApplication app = membership.getApplication();
            if (app != null && app.getApplicationStatus() != MembershipApplicationStatus.COMPLETED) {
                app.setApplicationStatus(MembershipApplicationStatus.COMPLETED);
                app.setCompletedAt(now);
                applicationRepository.save(app);
            }

            recordStatusHistory(membership, previousStatus, MembershipStatus.ACTIVE, "Verified membership payment captured");
        }
    }

    @Override
    @Transactional
    public void onMembershipPaymentRefunded(Long orderId, Long userId, Long paymentId, BigDecimal refundAmount) {
        var mpOpt = membershipPaymentRepository.findByPayment_PaymentId(paymentId);
        if (mpOpt.isEmpty()) {
            return;
        }
        MembershipPayment mp = mpOpt.get();
        if (mp.getPaymentStatus() == MembershipPaymentStatus.REFUNDED) {
            return;
        }
        mp.setPaymentStatus(MembershipPaymentStatus.REFUNDED);
        membershipPaymentRepository.save(mp);

        CustomerMembership membership = membershipRepository.findWithLockByMembershipId(
                mp.getCustomerMembership().getMembershipId()
        ).orElseThrow();
        if (membership.getMembershipStatus() != MembershipStatus.CANCELLED
                && membership.getMembershipStatus() != MembershipStatus.REVOKED) {
            MembershipStatus prev = membership.getMembershipStatus();
            membership.setMembershipStatus(MembershipStatus.CANCELLED);
            membershipRepository.save(membership);
            recordStatusHistory(membership, prev, MembershipStatus.CANCELLED, "Membership cancelled due to verified payment refund");
        }
    }

    private void recordStatusHistory(CustomerMembership membership, MembershipStatus prev, MembershipStatus next, String reason) {
        MembershipStatusHistory history = new MembershipStatusHistory();
        history.setCustomerMembership(membership);
        history.setPreviousStatus(prev);
        history.setNewStatus(next);
        history.setChangedBy(membership.getUser());
        history.setChangeReason(reason);
        statusHistoryRepository.save(history);
    }
}
