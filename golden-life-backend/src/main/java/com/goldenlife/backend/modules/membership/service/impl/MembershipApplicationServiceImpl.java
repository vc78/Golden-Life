package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.modules.membership.dto.request.ApplicationDecisionRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipApplicationRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;
import com.goldenlife.backend.modules.membership.eligibility.MembershipEligibilityService;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipKit;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import com.goldenlife.backend.modules.membership.enums.KitStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.exception.InvalidMembershipTransitionException;
import com.goldenlife.backend.modules.membership.exception.MembershipApplicationNotFoundException;
import com.goldenlife.backend.modules.membership.exception.MembershipOwnershipException;
import com.goldenlife.backend.modules.membership.exception.MembershipPlanNotFoundException;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipKitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipStatusHistoryRepository;
import com.goldenlife.backend.modules.membership.service.MembershipApplicationService;
import com.goldenlife.backend.modules.membership.validation.MembershipReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipApplicationServiceImpl implements MembershipApplicationService {

    private final MembershipApplicationRepository applicationRepository;
    private final MembershipPlanRepository planRepository;
    private final CustomerMembershipRepository membershipRepository;
    private final MembershipKitRepository kitRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final MembershipEligibilityService eligibilityService;
    private final MembershipMapper mapper;

    public MembershipApplicationServiceImpl(
            MembershipApplicationRepository applicationRepository,
            MembershipPlanRepository planRepository,
            CustomerMembershipRepository membershipRepository,
            MembershipKitRepository kitRepository,
            MembershipStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            MembershipEligibilityService eligibilityService,
            MembershipMapper mapper
    ) {
        this.applicationRepository = applicationRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.kitRepository = kitRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.eligibilityService = eligibilityService;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public MembershipApplicationResponse submitApplication(Long authenticatedUserId, MembershipApplicationRequest request) {
        User applicant = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new UserNotFoundException("Customer user not found"));
        MembershipPlan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new MembershipPlanNotFoundException("Membership plan not found with id: " + request.planId()));

        eligibilityService.validateApplicationEligibility(applicant, plan);

        MembershipApplication app = new MembershipApplication();
        app.setApplicationNumber(MembershipReferenceGenerator.generate("GL-APP"));
        app.setUser(applicant);
        app.setMembershipPlan(plan);
        app.setApplicationStatus(MembershipApplicationStatus.SUBMITTED);
        app.setApplicantNotes(trimToNull(request.applicantNotes()));
        app.setSubmittedAt(LocalDateTime.now());

        MembershipApplication saved = applicationRepository.save(app);
        return mapper.toApplicationResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipApplicationResponse> getCustomerApplications(Long authenticatedUserId) {
        return applicationRepository.findByUser_UserIdOrderBySubmittedAtDesc(authenticatedUserId).stream()
                .map(app -> mapper.toApplicationResponse(
                        app,
                        membershipRepository.findByApplication_ApplicationId(app.getApplicationId())
                                .map(CustomerMembership::getMembershipId)
                                .orElse(null)
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipApplicationResponse getCustomerApplication(Long authenticatedUserId, Long applicationId) {
        MembershipApplication app = applicationRepository.findWithDetailsByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (!app.getUser().getUserId().equals(authenticatedUserId)) {
            throw new MembershipOwnershipException("You do not have permission to access this membership application");
        }
        Long membershipId = membershipRepository.findByApplication_ApplicationId(applicationId)
                .map(CustomerMembership::getMembershipId)
                .orElse(null);
        return mapper.toApplicationResponse(app, membershipId);
    }

    @Override
    @Transactional
    public MembershipApplicationResponse finalizeApplicationForPayment(Long authenticatedUserId, Long applicationId) {
        MembershipApplication app = applicationRepository.findWithLockByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (!app.getUser().getUserId().equals(authenticatedUserId)) {
            throw new MembershipOwnershipException("You do not have permission to submit this membership application");
        }
        if (app.getApplicationStatus() != MembershipApplicationStatus.APPROVED) {
            throw new InvalidMembershipTransitionException(
                    "Application must be APPROVED before finalizing kit and payment; current status: " + app.getApplicationStatus()
            );
        }

        CustomerMembership membership = membershipRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new InvalidMembershipTransitionException("Provisioned membership missing for application"));

        kitRepository.findFirstByCustomerMembership_MembershipIdOrderByMembershipKitIdDesc(membership.getMembershipId())
                .ifPresent(kit -> {
                    if (kit.getKitStatus() == KitStatus.NOT_PREPARED) {
                        kit.setKitStatus(KitStatus.PREPARING);
                        kitRepository.save(kit);
                    }
                });

        app.setApplicationStatus(MembershipApplicationStatus.PAYMENT_PENDING);
        return mapper.toApplicationResponse(applicationRepository.save(app), membership.getMembershipId());
    }

    @Override
    @Transactional
    public MembershipApplicationResponse approveApplication(
            Long adminUserId,
            Long applicationId,
            ApplicationDecisionRequest request
    ) {
        MembershipApplication app = applicationRepository.findWithLockByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (app.getApplicationStatus() != MembershipApplicationStatus.SUBMITTED
                && app.getApplicationStatus() != MembershipApplicationStatus.UNDER_REVIEW) {
            throw new InvalidMembershipTransitionException(
                    "Application cannot be approved in status: " + app.getApplicationStatus()
            );
        }

        User reviewer = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Reviewer user not found"));
        LocalDateTime now = LocalDateTime.now();

        app.setApplicationStatus(MembershipApplicationStatus.APPROVED);
        app.setReviewedBy(reviewer);
        app.setReviewedAt(now);
        MembershipApplication savedApp = applicationRepository.save(app);

        // Provision CustomerMembership in PENDING_PAYMENT (never ACTIVE before payment confirmation!)
        CustomerMembership membership = membershipRepository.findByApplication_ApplicationId(applicationId)
                .orElseGet(() -> {
                    CustomerMembership cm = new CustomerMembership();
                    cm.setMembershipNumber(MembershipReferenceGenerator.generate("GL-MEM"));
                    cm.setUser(savedApp.getUser());
                    cm.setMembershipPlan(savedApp.getMembershipPlan());
                    cm.setApplication(savedApp);
                    cm.setMembershipStatus(MembershipStatus.PENDING_PAYMENT);
                    cm.setAutoRenew(false);
                    CustomerMembership savedCm = membershipRepository.save(cm);

                    MembershipStatusHistory history = new MembershipStatusHistory();
                    history.setCustomerMembership(savedCm);
                    history.setPreviousStatus(null);
                    history.setNewStatus(MembershipStatus.PENDING_PAYMENT);
                    history.setChangedBy(reviewer);
                    history.setChangeReason(
                            request != null && request.reason() != null
                                    ? request.reason().trim()
                                    : "Application approved; awaiting kit finalization and payment"
                    );
                    statusHistoryRepository.save(history);

                    MembershipKit kit = new MembershipKit();
                    kit.setKitNumber(MembershipReferenceGenerator.generate("GL-KIT"));
                    kit.setCustomerMembership(savedCm);
                    kit.setKitStatus(KitStatus.NOT_PREPARED);
                    kit.setTotalItems(0);
                    kitRepository.save(kit);

                    return savedCm;
                });

        return mapper.toApplicationResponse(savedApp, membership.getMembershipId());
    }

    @Override
    @Transactional
    public MembershipApplicationResponse rejectApplication(
            Long adminUserId,
            Long applicationId,
            ApplicationDecisionRequest request
    ) {
        MembershipApplication app = applicationRepository.findWithLockByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (app.getApplicationStatus() != MembershipApplicationStatus.SUBMITTED
                && app.getApplicationStatus() != MembershipApplicationStatus.UNDER_REVIEW) {
            throw new InvalidMembershipTransitionException(
                    "Application cannot be rejected in status: " + app.getApplicationStatus()
            );
        }
        User reviewer = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Reviewer user not found"));

        app.setApplicationStatus(MembershipApplicationStatus.REJECTED);
        app.setReviewedBy(reviewer);
        app.setReviewedAt(LocalDateTime.now());
        app.setRejectionReason(request != null ? trimToNull(request.reason()) : null);
        return mapper.toApplicationResponse(applicationRepository.save(app), null);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
