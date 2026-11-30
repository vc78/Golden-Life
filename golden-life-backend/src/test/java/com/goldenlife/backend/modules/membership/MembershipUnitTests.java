package com.goldenlife.backend.modules.membership;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.membership.dto.request.ApplicationDecisionRequest;
import com.goldenlife.backend.modules.membership.dto.request.BenefitUsageRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipApplicationRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipPlanRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipStatusUpdateRequest;
import com.goldenlife.backend.modules.membership.dto.response.BenefitUsageResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.eligibility.MembershipEligibilityService;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefit;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefitUsage;
import com.goldenlife.backend.modules.membership.entity.MembershipKit;
import com.goldenlife.backend.modules.membership.entity.MembershipKitItem;
import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import com.goldenlife.backend.modules.membership.enums.BenefitCategory;
import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import com.goldenlife.backend.modules.membership.enums.BenefitType;
import com.goldenlife.backend.modules.membership.enums.BenefitUsageStatus;
import com.goldenlife.backend.modules.membership.enums.KitStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.membership.exception.BenefitUsageLimitExceededException;
import com.goldenlife.backend.modules.membership.exception.InvalidMembershipTransitionException;
import com.goldenlife.backend.modules.membership.exception.MembershipAlreadyExistsException;
import com.goldenlife.backend.modules.membership.exception.MembershipKitValidationException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotEligibleException;
import com.goldenlife.backend.modules.membership.exception.MembershipOwnershipException;
import com.goldenlife.backend.modules.membership.exception.MembershipPaymentRequiredException;
import com.goldenlife.backend.modules.membership.integration.MembershipInventoryPort;
import com.goldenlife.backend.modules.membership.integration.MembershipKitEligibilityPort;
import com.goldenlife.backend.modules.membership.integration.MembershipPaymentNotificationAdapter;
import com.goldenlife.backend.modules.membership.lifecycle.MembershipLifecycleValidator;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipBenefitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipBenefitUsageRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipKitItemRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipKitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPaymentRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanBenefitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipRenewalRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipStatusHistoryRepository;
import com.goldenlife.backend.modules.membership.service.impl.MembershipApplicationServiceImpl;
import com.goldenlife.backend.modules.membership.service.impl.MembershipBenefitServiceImpl;
import com.goldenlife.backend.modules.membership.service.impl.MembershipKitServiceImpl;
import com.goldenlife.backend.modules.membership.service.impl.MembershipPaymentPersistenceHelper;
import com.goldenlife.backend.modules.membership.service.impl.MembershipPlanServiceImpl;
import com.goldenlife.backend.modules.membership.service.impl.MembershipServiceImpl;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipUnitTests {

    private MembershipLifecycleValidator lifecycleValidator;
    private MembershipMapper mapper;

    @Mock
    private MembershipPlanRepository planRepository;
    @Mock
    private MembershipBenefitRepository benefitRepository;
    @Mock
    private MembershipPlanBenefitRepository planBenefitRepository;
    @Mock
    private MembershipApplicationRepository applicationRepository;
    @Mock
    private CustomerMembershipRepository membershipRepository;
    @Mock
    private MembershipKitRepository kitRepository;
    @Mock
    private MembershipKitItemRepository kitItemRepository;
    @Mock
    private MembershipPaymentRepository membershipPaymentRepository;
    @Mock
    private MembershipRenewalRepository renewalRepository;
    @Mock
    private MembershipStatusHistoryRepository statusHistoryRepository;
    @Mock
    private MembershipBenefitUsageRepository usageRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductVariantRepository variantRepository;
    @Mock
    private CatalogProductIntegrationService catalogIntegrationService;
    @Mock
    private MembershipPaymentPersistenceHelper paymentPersistenceHelper;
    @Mock
    private PaymentService paymentService;
    @Mock
    private ObjectProvider<MembershipKitEligibilityPort> kitEligibilityProvider;
    @Mock
    private ObjectProvider<MembershipInventoryPort> inventoryProvider;
    @Mock
    private MembershipKitEligibilityPort kitEligibilityPort;
    @Mock
    private MembershipInventoryPort inventoryPort;

    private MembershipEligibilityService eligibilityService;
    private MembershipPlanServiceImpl planService;
    private MembershipApplicationServiceImpl applicationService;
    private MembershipKitServiceImpl kitService;
    private MembershipServiceImpl membershipService;
    private MembershipBenefitServiceImpl benefitService;
    private MembershipPaymentNotificationAdapter paymentNotificationAdapter;

    @BeforeEach
    void setUp() {
        lifecycleValidator = new MembershipLifecycleValidator();
        mapper = new MembershipMapper();
        eligibilityService = new MembershipEligibilityService(
                membershipRepository, applicationRepository, membershipPaymentRepository, usageRepository
        );
        planService = new MembershipPlanServiceImpl(planRepository, benefitRepository, planBenefitRepository, mapper);
        applicationService = new MembershipApplicationServiceImpl(
                applicationRepository, planRepository, membershipRepository, kitRepository,
                statusHistoryRepository, userRepository, eligibilityService, mapper
        );
        kitService = new MembershipKitServiceImpl(
                applicationRepository, membershipRepository, kitRepository, kitItemRepository,
                variantRepository, catalogIntegrationService, mapper, kitEligibilityProvider, inventoryProvider
        );
        membershipService = new MembershipServiceImpl(
                membershipRepository, statusHistoryRepository, renewalRepository, userRepository,
                paymentPersistenceHelper, eligibilityService, lifecycleValidator, paymentService, mapper
        );
        benefitService = new MembershipBenefitServiceImpl(
                membershipRepository, planBenefitRepository, usageRepository, eligibilityService, mapper
        );
        paymentNotificationAdapter = new MembershipPaymentNotificationAdapter(
                membershipPaymentRepository, membershipRepository, applicationRepository, renewalRepository, statusHistoryRepository
        );
    }

    @Test
    @DisplayName("Plans: supports configurable Rs 2000 one-time offer and blocks inactive plan access")
    void planConfigurationAndValidation() {
        when(planRepository.existsByPlanCodeIgnoreCase("GL-ONE-2000")).thenReturn(false);
        when(planRepository.save(any(MembershipPlan.class))).thenAnswer(inv -> {
            MembershipPlan p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "membershipPlanId", 1L);
            return p;
        });

        MembershipPlanResponse created = planService.createPlan(new MembershipPlanRequest(
                "GL-ONE-2000", "Golden Life One-Time Offer", "Starter FMCG kit + partner assistance",
                new BigDecimal("2000.00"), "INR", null, MembershipType.ONE_TIME, false, true, (short) 1
        ));
        assertEquals(new BigDecimal("2000.00"), created.membershipFee());
        assertEquals(MembershipType.ONE_TIME, created.membershipType());
        assertFalse(created.renewable());

        // Inactive plan lookup rejected
        MembershipPlan inactivePlan = new MembershipPlan();
        ReflectionTestUtils.setField(inactivePlan, "membershipPlanId", 2L);
        inactivePlan.setPlanCode("LEGACY");
        inactivePlan.setActive(false);
        when(planRepository.findById(2L)).thenReturn(Optional.of(inactivePlan));
        assertThrows(MembershipNotEligibleException.class, () -> planService.getActivePlan(2L));
    }

    @Test
    @DisplayName("Applications: blocks duplicate/inactive users, verifies ownership, provisions PENDING_PAYMENT membership on approval")
    void applicationLifecycleAndApproval() {
        User activeUser = mockUser(1L, UserStatus.ACTIVE);
        User admin = mockUser(99L, UserStatus.ACTIVE);
        MembershipPlan plan = mockPlan(10L, "GL-ONE-2000", new BigDecimal("2000.00"), MembershipType.ONE_TIME, false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser));
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));
        when(membershipRepository.existsByUser_UserIdAndMembershipStatusIn(eq(1L), anyList())).thenReturn(true);

        // Duplicate/existing membership blocks application
        assertThrows(MembershipAlreadyExistsException.class, () -> applicationService.submitApplication(
                1L, new MembershipApplicationRequest(10L, "Applying")
        ));

        // Successful application submission
        when(membershipRepository.existsByUser_UserIdAndMembershipStatusIn(eq(1L), anyList())).thenReturn(false);
        when(applicationRepository.existsByUser_UserIdAndApplicationStatusIn(eq(1L), anyList())).thenReturn(false);
        when(applicationRepository.save(any(MembershipApplication.class))).thenAnswer(inv -> {
            MembershipApplication a = inv.getArgument(0);
            if (a.getApplicationId() == null) {
                ReflectionTestUtils.setField(a, "applicationId", 50L);
            }
            return a;
        });

        MembershipApplicationResponse submitted = applicationService.submitApplication(
                1L, new MembershipApplicationRequest(10L, "First application")
        );
        assertEquals(MembershipApplicationStatus.SUBMITTED, submitted.applicationStatus());

        // Cross-customer view blocked
        MembershipApplication stored = new MembershipApplication();
        ReflectionTestUtils.setField(stored, "applicationId", 50L);
        stored.setUser(activeUser);
        stored.setMembershipPlan(plan);
        stored.setApplicationStatus(MembershipApplicationStatus.SUBMITTED);
        when(applicationRepository.findWithDetailsByApplicationId(50L)).thenReturn(Optional.of(stored));
        assertThrows(MembershipOwnershipException.class, () -> applicationService.getCustomerApplication(2L, 50L));

        // Approval provisions CustomerMembership in PENDING_PAYMENT (never ACTIVE!) + NOT_PREPARED Kit
        when(applicationRepository.findWithLockByApplicationId(50L)).thenReturn(Optional.of(stored));
        when(userRepository.findById(99L)).thenReturn(Optional.of(admin));
        when(membershipRepository.findByApplication_ApplicationId(50L)).thenReturn(Optional.empty());
        when(membershipRepository.save(any(CustomerMembership.class))).thenAnswer(inv -> {
            CustomerMembership m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "membershipId", 88L);
            return m;
        });
        when(kitRepository.save(any(MembershipKit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statusHistoryRepository.save(any(MembershipStatusHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        MembershipApplicationResponse approved = applicationService.approveApplication(
                99L, 50L, new ApplicationDecisionRequest("KYC verified")
        );
        assertEquals(MembershipApplicationStatus.APPROVED, approved.applicationStatus());
        assertEquals(88L, approved.provisionedMembershipId());
    }

    @Test
    @DisplayName("Kit: enforces Catalog eligibility, stock availability, plan allowance, duplicate item & ownership checks")
    void membershipKitValidationAndCatalogIntegration() {
        User owner = mockUser(1L, UserStatus.ACTIVE);
        MembershipPlan plan = mockPlan(10L, "GL-ONE-2000", new BigDecimal("2000.00"), MembershipType.ONE_TIME, false);
        MembershipApplication app = new MembershipApplication();
        ReflectionTestUtils.setField(app, "applicationId", 50L);
        app.setUser(owner);
        app.setMembershipPlan(plan);
        app.setApplicationStatus(MembershipApplicationStatus.APPROVED);

        CustomerMembership membership = new CustomerMembership();
        ReflectionTestUtils.setField(membership, "membershipId", 88L);
        membership.setUser(owner);
        membership.setMembershipPlan(plan);
        membership.setApplication(app);
        membership.setMembershipStatus(MembershipStatus.PENDING_PAYMENT);

        MembershipKit kit = new MembershipKit();
        ReflectionTestUtils.setField(kit, "membershipKitId", 33L);
        kit.setKitNumber("GL-KIT-33");
        kit.setCustomerMembership(membership);
        kit.setKitStatus(KitStatus.NOT_PREPARED);

        when(applicationRepository.findWithDetailsByApplicationId(50L)).thenReturn(Optional.of(app));
        // Cross-customer access blocked
        assertThrows(MembershipOwnershipException.class, () -> kitService.addKitItem(
                2L, 50L, new MembershipKitItemRequest(100L, BigDecimal.ONE)
        ));

        when(membershipRepository.findByApplication_ApplicationId(50L)).thenReturn(Optional.of(membership));
        when(kitRepository.findFirstByCustomerMembership_MembershipIdOrderByMembershipKitIdDesc(88L)).thenReturn(Optional.of(kit));
        when(kitRepository.findWithLockByMembershipKitId(33L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findByMembershipKit_MembershipKitIdAndVariant_VariantId(33L, 100L)).thenReturn(Optional.empty());
        when(kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(33L)).thenReturn(List.of());

        // Ineligible/inactive variant rejected
        when(catalogIntegrationService.getPurchasableVariantSnapshot(100L, 1L)).thenReturn(Optional.of(
                new CatalogVariantSnapshot(1L, 100L, "Discontinued Oil", "1L", "SKU-BAD",
                        BigDecimal.ONE, UnitOfMeasure.LITRE, new BigDecimal("250"), new BigDecimal("200"), new BigDecimal("200"),
                        BigDecimal.ZERO, null, true, false)
        ));
        assertThrows(MembershipKitValidationException.class, () -> kitService.addKitItem(
                1L, 50L, new MembershipKitItemRequest(100L, BigDecimal.ONE)
        ));

        // Exceeding plan allowance (3 * 800 = 2400 > 2000) rejected
        when(catalogIntegrationService.getPurchasableVariantSnapshot(100L, 3L)).thenReturn(Optional.of(
                new CatalogVariantSnapshot(1L, 100L, "Premium Ghee", "1L", "SKU-OK",
                        BigDecimal.ONE, UnitOfMeasure.LITRE, new BigDecimal("900"), new BigDecimal("850"), new BigDecimal("800.00"),
                        BigDecimal.ZERO, null, true, true)
        ));
        when(kitEligibilityProvider.getIfAvailable()).thenReturn(kitEligibilityPort);
        when(kitEligibilityPort.isVariantEligibleForMembershipKit(1L, 100L)).thenReturn(true);
        when(inventoryProvider.getIfAvailable()).thenReturn(inventoryPort);
        when(inventoryPort.isStockAvailableForKit(100L, new BigDecimal("3"))).thenReturn(true);
        assertThrows(MembershipKitValidationException.class, () -> kitService.addKitItem(
                1L, 50L, new MembershipKitItemRequest(100L, new BigDecimal("3"))
        ));

        // Valid quantity (2 * 800 = 1600 <= 2000) succeeds
        ProductVariant variant = new ProductVariant();
        ReflectionTestUtils.setField(variant, "variantId", 100L);
        when(catalogIntegrationService.getPurchasableVariantSnapshot(100L, 2L)).thenReturn(Optional.of(
                new CatalogVariantSnapshot(1L, 100L, "Premium Ghee", "1L", "SKU-OK",
                        BigDecimal.ONE, UnitOfMeasure.LITRE, new BigDecimal("900"), new BigDecimal("850"), new BigDecimal("800.00"),
                        BigDecimal.ZERO, null, true, true)
        ));
        when(inventoryPort.isStockAvailableForKit(100L, new BigDecimal("2"))).thenReturn(true);
        when(variantRepository.getReferenceById(100L)).thenReturn(variant);
        when(kitItemRepository.save(any(MembershipKitItem.class))).thenAnswer(inv -> {
            MembershipKitItem ki = inv.getArgument(0);
            ReflectionTestUtils.setField(ki, "membershipKitItemId", 5L);
            return ki;
        });
        when(kitRepository.save(any(MembershipKit.class))).thenAnswer(inv -> inv.getArgument(0));

        MembershipKitResponse added = kitService.addKitItem(1L, 50L, new MembershipKitItemRequest(100L, new BigDecimal("2")));
        assertEquals(1, added.totalItems());
    }

    @Test
    @DisplayName("Activation, Benefits & Renewals: blocks unpaid activation, activates via verified payment, enforces benefit limits and non-renewable plans")
    void activationBenefitsAndRenewalRules() {
        User owner = mockUser(1L, UserStatus.ACTIVE);
        User admin = mockUser(99L, UserStatus.ACTIVE);
        MembershipPlan oneTimePlan = mockPlan(10L, "GL-ONE-2000", new BigDecimal("2000.00"), MembershipType.ONE_TIME, false);
        CustomerMembership membership = new CustomerMembership();
        ReflectionTestUtils.setField(membership, "membershipId", 88L);
        membership.setMembershipNumber("GL-MEM-88");
        membership.setUser(owner);
        membership.setMembershipPlan(oneTimePlan);
        membership.setMembershipStatus(MembershipStatus.PENDING_PAYMENT);

        // Cannot activate manually without verified payment
        when(membershipRepository.findWithLockByMembershipId(88L)).thenReturn(Optional.of(membership));
        when(userRepository.findById(99L)).thenReturn(Optional.of(admin));
        when(membershipPaymentRepository.existsByCustomerMembership_MembershipIdAndPaymentStatus(88L, MembershipPaymentStatus.SUCCESS))
                .thenReturn(false);
        assertThrows(MembershipPaymentRequiredException.class, () -> membershipService.updateMembershipStatusAsAdmin(
                99L, 88L, new MembershipStatusUpdateRequest(MembershipStatus.ACTIVE, "Manual activation attempt")
        ));

        // Verified webhook activates ONE_TIME membership without expirationDate
        MembershipPayment mp = new MembershipPayment();
        mp.setCustomerMembership(membership);
        mp.setAmount(new BigDecimal("2000.00"));
        mp.setPaymentStatus(MembershipPaymentStatus.PENDING);
        when(membershipPaymentRepository.findByPayment_PaymentId(500L)).thenReturn(Optional.of(mp));
        when(membershipRepository.save(any(CustomerMembership.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statusHistoryRepository.save(any(MembershipStatusHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        paymentNotificationAdapter.onMembershipPaymentCaptured(900L, 1L, 500L, new BigDecimal("2000.00"));
        assertEquals(MembershipPaymentStatus.SUCCESS, mp.getPaymentStatus());
        assertEquals(MembershipStatus.ACTIVE, membership.getMembershipStatus());
        assertNull(membership.getExpirationDate());

        // Non-renewable ONE_TIME plan blocks renewal
        assertThrows(MembershipNotEligibleException.class, () -> lifecycleValidator.validateRenewable(membership));

        // Benefit usage limit check (limit = 1 per YEARLY, already used = 1 -> throws BenefitUsageLimitExceededException)
        MembershipBenefit benefit = new MembershipBenefit();
        ReflectionTestUtils.setField(benefit, "membershipBenefitId", 7L);
        benefit.setBenefitCode("CARE-ASSIST");
        benefit.setBenefitName("Healthcare Desk Assistance");
        benefit.setBenefitCategory(BenefitCategory.HEALTHCARE);
        benefit.setBenefitType(BenefitType.SERVICE_ASSISTANCE);
        benefit.setActive(true);

        MembershipPlanBenefit planBenefit = new MembershipPlanBenefit();
        planBenefit.setMembershipPlan(oneTimePlan);
        planBenefit.setMembershipBenefit(benefit);
        planBenefit.setBenefitLimit(1);
        planBenefit.setBenefitLimitPeriod(BenefitLimitPeriod.YEARLY);
        planBenefit.setActive(true);

        when(membershipRepository.findFirstByUser_UserIdAndMembershipStatusOrderByCreatedAtDesc(1L, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(membership));
        when(planBenefitRepository.findByMembershipPlan_MembershipPlanIdAndMembershipBenefit_MembershipBenefitId(10L, 7L))
                .thenReturn(Optional.of(planBenefit));
        when(usageRepository.countActiveUsageInWindow(eq(88L), eq(7L), any())).thenReturn(0L);
        when(usageRepository.save(any(MembershipBenefitUsage.class))).thenAnswer(inv -> {
            MembershipBenefitUsage u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "benefitUsageId", 12L);
            return u;
        });

        BenefitUsageResponse usage = benefitService.recordBenefitUsage(
                1L, new BenefitUsageRequest(7L, "Consultation booking assistance", null, null)
        );
        assertEquals(BenefitUsageStatus.REQUESTED, usage.usageStatus());

        when(usageRepository.countActiveUsageInWindow(eq(88L), eq(7L), any())).thenReturn(1L);
        assertThrows(BenefitUsageLimitExceededException.class, () -> benefitService.recordBenefitUsage(
                1L, new BenefitUsageRequest(7L, "Second request", null, null)
        ));

        // Invalid transition (CANCELLED -> ACTIVE) rejected
        membership.setMembershipStatus(MembershipStatus.CANCELLED);
        assertThrows(InvalidMembershipTransitionException.class, () -> lifecycleValidator.validateTransition(
                MembershipStatus.CANCELLED, MembershipStatus.ACTIVE
        ));
    }

    private User mockUser(Long id, UserStatus status) {
        User u = new User();
        ReflectionTestUtils.setField(u, "userId", id);
        u.setAccountStatus(status);
        return u;
    }

    private MembershipPlan mockPlan(Long id, String code, BigDecimal fee, MembershipType type, boolean renewable) {
        MembershipPlan p = new MembershipPlan();
        ReflectionTestUtils.setField(p, "membershipPlanId", id);
        p.setPlanCode(code);
        p.setPlanName(code);
        p.setMembershipFee(fee);
        p.setCurrencyCode("INR");
        p.setMembershipType(type);
        p.setRenewable(renewable);
        p.setActive(true);
        return p;
    }
}
