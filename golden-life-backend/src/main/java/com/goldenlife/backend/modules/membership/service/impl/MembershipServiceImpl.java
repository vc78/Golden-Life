package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.dto.request.InitiateMembershipPaymentRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipRenewalRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipStatusUpdateRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPagedResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPaymentResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipRenewalResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipStatusHistoryResponse;
import com.goldenlife.backend.modules.membership.eligibility.MembershipEligibilityService;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipRenewal;
import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentPurpose;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.membership.exception.MembershipNotFoundException;
import com.goldenlife.backend.modules.membership.lifecycle.MembershipLifecycleValidator;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipRenewalRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipStatusHistoryRepository;
import com.goldenlife.backend.modules.membership.service.MembershipService;
import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipServiceImpl implements MembershipService {

    private final CustomerMembershipRepository membershipRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;
    private final MembershipRenewalRepository renewalRepository;
    private final UserRepository userRepository;
    private final MembershipPaymentPersistenceHelper paymentPersistenceHelper;
    private final MembershipEligibilityService eligibilityService;
    private final MembershipLifecycleValidator lifecycleValidator;
    private final PaymentService paymentService;
    private final MembershipMapper mapper;

    public MembershipServiceImpl(
            CustomerMembershipRepository membershipRepository,
            MembershipStatusHistoryRepository statusHistoryRepository,
            MembershipRenewalRepository renewalRepository,
            UserRepository userRepository,
            MembershipPaymentPersistenceHelper paymentPersistenceHelper,
            MembershipEligibilityService eligibilityService,
            MembershipLifecycleValidator lifecycleValidator,
            PaymentService paymentService,
            MembershipMapper mapper
    ) {
        this.membershipRepository = membershipRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.renewalRepository = renewalRepository;
        this.userRepository = userRepository;
        this.paymentPersistenceHelper = paymentPersistenceHelper;
        this.eligibilityService = eligibilityService;
        this.lifecycleValidator = lifecycleValidator;
        this.paymentService = paymentService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipResponse getCurrentMembership(Long authenticatedUserId) {
        CustomerMembership membership = membershipRepository.findFirstByUser_UserIdOrderByCreatedAtDesc(authenticatedUserId)
                .orElseThrow(() -> new MembershipNotFoundException("No membership found for customer"));
        return mapper.toMembershipResponse(membership);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipStatusHistoryResponse> getMyStatusHistory(Long authenticatedUserId) {
        CustomerMembership membership = membershipRepository.findFirstByUser_UserIdOrderByCreatedAtDesc(authenticatedUserId)
                .orElseThrow(() -> new MembershipNotFoundException("No membership found for customer"));
        return statusHistoryRepository.findByCustomerMembership_MembershipIdOrderByStatusHistoryIdAsc(membership.getMembershipId())
                .stream()
                .map(mapper::toStatusHistoryResponse)
                .toList();
    }

    @Override
    public MembershipPaymentResponse initiateApplicationPayment(
            Long authenticatedUserId,
            Long applicationId,
            InitiateMembershipPaymentRequest request
    ) {
        MembershipPaymentPersistenceHelper.PreparedMembershipOrder prepared =
                paymentPersistenceHelper.prepareInitialPaymentOrder(authenticatedUserId, applicationId);

        // Execute gateway call via PaymentService outside any outer DB lock
        PaymentResponse paymentResponse = paymentService.initiatePayment(
                authenticatedUserId,
                new InitiatePaymentRequest(
                        prepared.orderId(),
                        request != null ? request.paymentMethodId() : null,
                        request != null ? request.providerCode() : null,
                        request != null ? request.idempotencyKey() : null
                )
        );

        MembershipPayment mp = paymentPersistenceHelper.linkMembershipPayment(
                prepared.membership().getMembershipId(),
                paymentResponse.paymentId(),
                MembershipPaymentPurpose.INITIAL_PURCHASE,
                null
        );
        return mapper.toPaymentResponse(mp, paymentResponse.providerOrderId(), paymentResponse.checkoutKeyId());
    }

    @Override
    public MembershipRenewalResponse initiateRenewal(Long authenticatedUserId, MembershipRenewalRequest request) {
        MembershipPaymentPersistenceHelper.PreparedMembershipOrder prepared =
                paymentPersistenceHelper.prepareRenewalPaymentOrder(
                        authenticatedUserId,
                        request != null ? request.renewalNotes() : null
                );

        PaymentResponse paymentResponse = paymentService.initiatePayment(
                authenticatedUserId,
                new InitiatePaymentRequest(
                        prepared.orderId(),
                        request != null ? request.paymentMethodId() : null,
                        request != null ? request.providerCode() : null,
                        request != null ? request.idempotencyKey() : null
                )
        );

        paymentPersistenceHelper.linkMembershipPayment(
                prepared.membership().getMembershipId(),
                paymentResponse.paymentId(),
                MembershipPaymentPurpose.RENEWAL,
                prepared.renewalId()
        );

        MembershipRenewal renewal = renewalRepository.findById(prepared.renewalId())
                .orElseThrow(() -> new MembershipNotFoundException("Renewal record not found"));
        return mapper.toRenewalResponse(renewal);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPagedResponse<MembershipResponse> listMembershipsForAdmin(
            MembershipStatus status,
            Pageable pageable
    ) {
        int size = pageable != null && pageable.isPaged()
                ? Math.min(pageable.getPageSize(), MembershipConstants.MAX_PAGE_SIZE)
                : 20;
        Pageable bounded = PageRequest.of(pageable != null && pageable.isPaged() ? pageable.getPageNumber() : 0, size);
        Page<CustomerMembership> page = status != null
                ? membershipRepository.findByMembershipStatusOrderByCreatedAtDesc(status, bounded)
                : membershipRepository.findAllByOrderByCreatedAtDesc(bounded);
        return MembershipPagedResponse.from(page.map(mapper::toMembershipResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipResponse getAdminMembership(Long membershipId) {
        CustomerMembership membership = membershipRepository.findWithDetailsByMembershipId(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException("Membership not found with id: " + membershipId));
        return mapper.toMembershipResponse(membership);
    }

    @Override
    @Transactional
    public MembershipResponse updateMembershipStatusAsAdmin(
            Long adminUserId,
            Long membershipId,
            MembershipStatusUpdateRequest request
    ) {
        CustomerMembership membership = membershipRepository.findWithLockByMembershipId(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException("Membership not found with id: " + membershipId));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Admin user not found"));

        MembershipStatus previous = membership.getMembershipStatus();
        MembershipStatus target = request.status();
        lifecycleValidator.validateTransition(previous, target);

        if (target == MembershipStatus.ACTIVE) {
            eligibilityService.validateActivationEligibility(membership);
            LocalDateTime now = LocalDateTime.now();
            if (membership.getActivationDate() == null) {
                membership.setActivationDate(now);
            }
            if (membership.getMembershipStartDate() == null) {
                membership.setMembershipStartDate(now.toLocalDate());
            }
            MembershipPlan plan = membership.getMembershipPlan();
            if (plan.getMembershipType() == MembershipType.TIME_BASED
                    && plan.getValidityDays() != null
                    && membership.getMembershipEndDate() == null) {
                LocalDate end = now.toLocalDate().plusDays(plan.getValidityDays());
                membership.setMembershipEndDate(end);
                membership.setExpirationDate(end.atTime(23, 59, 59));
            }
        }

        membership.setMembershipStatus(target);
        CustomerMembership saved = membershipRepository.save(membership);

        MembershipStatusHistory history = new MembershipStatusHistory();
        history.setCustomerMembership(saved);
        history.setPreviousStatus(previous);
        history.setNewStatus(target);
        history.setChangedBy(admin);
        history.setChangeReason(request.reason() != null ? request.reason().trim() : null);
        statusHistoryRepository.save(history);

        return mapper.toMembershipResponse(saved);
    }
}
