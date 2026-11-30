package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipRenewal;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentPurpose;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.RenewalStatus;
import com.goldenlife.backend.modules.membership.exception.InvalidMembershipTransitionException;
import com.goldenlife.backend.modules.membership.exception.MembershipAlreadyExistsException;
import com.goldenlife.backend.modules.membership.exception.MembershipApplicationNotFoundException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotEligibleException;
import com.goldenlife.backend.modules.membership.exception.MembershipOwnershipException;
import com.goldenlife.backend.modules.membership.lifecycle.MembershipLifecycleValidator;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPaymentRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipRenewalRepository;
import com.goldenlife.backend.modules.membership.validation.MembershipReferenceGenerator;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Coordinates transactional DB preparation and post-call linking around external PaymentService calls.
 */
@Service
public class MembershipPaymentPersistenceHelper {

    private final MembershipApplicationRepository applicationRepository;
    private final CustomerMembershipRepository membershipRepository;
    private final MembershipPaymentRepository membershipPaymentRepository;
    private final MembershipRenewalRepository renewalRepository;
    private final OrderEntityRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final MembershipLifecycleValidator lifecycleValidator;

    public MembershipPaymentPersistenceHelper(
            MembershipApplicationRepository applicationRepository,
            CustomerMembershipRepository membershipRepository,
            MembershipPaymentRepository membershipPaymentRepository,
            MembershipRenewalRepository renewalRepository,
            OrderEntityRepository orderRepository,
            OrderStatusHistoryRepository orderStatusHistoryRepository,
            PaymentRepository paymentRepository,
            MembershipLifecycleValidator lifecycleValidator
    ) {
        this.applicationRepository = applicationRepository;
        this.membershipRepository = membershipRepository;
        this.membershipPaymentRepository = membershipPaymentRepository;
        this.renewalRepository = renewalRepository;
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.paymentRepository = paymentRepository;
        this.lifecycleValidator = lifecycleValidator;
    }

    @Transactional
    public PreparedMembershipOrder prepareInitialPaymentOrder(Long userId, Long applicationId) {
        MembershipApplication app = applicationRepository.findWithLockByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (!app.getUser().getUserId().equals(userId)) {
            throw new MembershipOwnershipException("You do not have permission to pay for another customer's application");
        }
        if (app.getApplicationStatus() != MembershipApplicationStatus.APPROVED
                && app.getApplicationStatus() != MembershipApplicationStatus.PAYMENT_PENDING) {
            throw new InvalidMembershipTransitionException(
                    "Application must be APPROVED or PAYMENT_PENDING before payment; status=" + app.getApplicationStatus()
            );
        }

        CustomerMembership membership = membershipRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new MembershipNotEligibleException("Provisioned membership not found for application"));
        if (membershipPaymentRepository.existsByCustomerMembership_MembershipIdAndPaymentStatus(
                membership.getMembershipId(), MembershipPaymentStatus.SUCCESS)) {
            throw new MembershipAlreadyExistsException("Membership payment has already been completed");
        }

        MembershipPlan plan = membership.getMembershipPlan();
        OrderEntity order = createMembershipOrder(app.getUser(), plan.getMembershipFee(), plan.getCurrencyCode(),
                "Membership plan fee: " + plan.getPlanCode());

        app.setApplicationStatus(MembershipApplicationStatus.PAYMENT_PENDING);
        applicationRepository.save(app);

        return new PreparedMembershipOrder(membership, order.getOrderId(), plan.getMembershipFee(), plan.getCurrencyCode(), null);
    }

    @Transactional
    public PreparedMembershipOrder prepareRenewalPaymentOrder(Long userId, String notes) {
        CustomerMembership membership = membershipRepository.findFirstByUser_UserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new MembershipNotEligibleException("No membership found for customer"));
        membership = membershipRepository.findWithLockByMembershipId(membership.getMembershipId())
                .orElseThrow();
        lifecycleValidator.validateRenewable(membership);

        MembershipPlan plan = membership.getMembershipPlan();
        OrderEntity order = createMembershipOrder(membership.getUser(), plan.getMembershipFee(), plan.getCurrencyCode(),
                "Membership renewal: " + membership.getMembershipNumber());

        MembershipRenewal renewal = new MembershipRenewal();
        renewal.setRenewalNumber(MembershipReferenceGenerator.generate("GL-REN"));
        renewal.setCustomerMembership(membership);
        renewal.setRenewalStatus(RenewalStatus.PAYMENT_PENDING);
        renewal.setPreviousExpiryDate(membership.getMembershipEndDate());
        renewal.setRenewalAmount(plan.getMembershipFee());
        renewal.setCurrencyCode(plan.getCurrencyCode());
        renewal.setInitiatedAt(LocalDateTime.now());
        renewal.setProcessedBy(membership.getUser());
        renewal.setRenewalNotes(notes != null ? notes.trim() : null);
        MembershipRenewal savedRenewal = renewalRepository.save(renewal);

        return new PreparedMembershipOrder(membership, order.getOrderId(), plan.getMembershipFee(), plan.getCurrencyCode(), savedRenewal.getRenewalId());
    }

    @Transactional
    public MembershipPayment linkMembershipPayment(
            Long membershipId,
            Long paymentId,
            MembershipPaymentPurpose purpose,
            Long renewalId
    ) {
        CustomerMembership membership = membershipRepository.findWithDetailsByMembershipId(membershipId).orElseThrow();
        Payment payment = paymentRepository.findById(paymentId).orElseThrow();

        var existing = membershipPaymentRepository.findByPayment_PaymentId(paymentId);
        if (existing.isPresent()) {
            return existing.get();
        }

        MembershipPayment mp = new MembershipPayment();
        mp.setCustomerMembership(membership);
        mp.setPayment(payment);
        mp.setPaymentPurpose(purpose);
        mp.setAmount(payment.getPaymentAmount());
        mp.setCurrencyCode(payment.getCurrencyCode());
        mp.setPaymentStatus(MembershipPaymentStatus.PENDING);
        MembershipPayment saved = membershipPaymentRepository.save(mp);

        if (renewalId != null) {
            renewalRepository.findById(renewalId).ifPresent(r -> {
                r.setPayment(payment);
                renewalRepository.save(r);
            });
        }
        return saved;
    }

    private OrderEntity createMembershipOrder(
            com.goldenlife.backend.modules.user.entity.User user,
            BigDecimal fee,
            String currencyCode,
            String reason
    ) {
        OrderEntity order = new OrderEntity();
        order.setOrderNumber(MembershipReferenceGenerator.generate("GL-MORD"));
        order.setUser(user);
        order.setOrderType(OrderType.MEMBERSHIP);
        order.setOrderStatus(OrderStatus.PENDING_CONFIRMATION);
        order.setCurrencyCode(currencyCode != null ? currencyCode : MembershipConstants.DEFAULT_CURRENCY);
        order.setItemsSubtotal(fee);
        order.setDiscountTotal(BigDecimal.ZERO);
        order.setTaxTotal(BigDecimal.ZERO);
        order.setShippingFee(BigDecimal.ZERO);
        order.setHandlingFee(BigDecimal.ZERO);
        order.setGrandTotal(fee);
        order.setPlacedAt(LocalDateTime.now());
        OrderEntity savedOrder = orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(savedOrder);
        history.setPreviousStatus(null);
        history.setNewStatus(OrderStatus.PENDING_CONFIRMATION);
        history.setChangedBy(user);
        history.setChangeReason(reason);
        orderStatusHistoryRepository.save(history);
        return savedOrder;
    }

    public record PreparedMembershipOrder(
            CustomerMembership membership,
            Long orderId,
            BigDecimal fee,
            String currencyCode,
            Long renewalId
    ) {
    }
}
