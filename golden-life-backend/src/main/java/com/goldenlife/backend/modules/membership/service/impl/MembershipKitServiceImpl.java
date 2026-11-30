package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemQuantityRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitResponse;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipKit;
import com.goldenlife.backend.modules.membership.entity.MembershipKitItem;
import com.goldenlife.backend.modules.membership.enums.KitItemStatus;
import com.goldenlife.backend.modules.membership.enums.KitStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.exception.MembershipApplicationNotFoundException;
import com.goldenlife.backend.modules.membership.exception.MembershipKitValidationException;
import com.goldenlife.backend.modules.membership.exception.MembershipOwnershipException;
import com.goldenlife.backend.modules.membership.integration.MembershipInventoryPort;
import com.goldenlife.backend.modules.membership.integration.MembershipKitEligibilityPort;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipKitItemRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipKitRepository;
import com.goldenlife.backend.modules.membership.service.MembershipKitService;
import com.goldenlife.backend.modules.membership.validation.MembershipReferenceGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MembershipKitServiceImpl implements MembershipKitService {

    private final MembershipApplicationRepository applicationRepository;
    private final CustomerMembershipRepository membershipRepository;
    private final MembershipKitRepository kitRepository;
    private final MembershipKitItemRepository kitItemRepository;
    private final ProductVariantRepository variantRepository;
    private final CatalogProductIntegrationService catalogIntegrationService;
    private final MembershipMapper mapper;
    private final ObjectProvider<MembershipKitEligibilityPort> kitEligibilityPortProvider;
    private final ObjectProvider<MembershipInventoryPort> inventoryPortProvider;

    public MembershipKitServiceImpl(
            MembershipApplicationRepository applicationRepository,
            CustomerMembershipRepository membershipRepository,
            MembershipKitRepository kitRepository,
            MembershipKitItemRepository kitItemRepository,
            ProductVariantRepository variantRepository,
            CatalogProductIntegrationService catalogIntegrationService,
            MembershipMapper mapper,
            ObjectProvider<MembershipKitEligibilityPort> kitEligibilityPortProvider,
            ObjectProvider<MembershipInventoryPort> inventoryPortProvider
    ) {
        this.applicationRepository = applicationRepository;
        this.membershipRepository = membershipRepository;
        this.kitRepository = kitRepository;
        this.kitItemRepository = kitItemRepository;
        this.variantRepository = variantRepository;
        this.catalogIntegrationService = catalogIntegrationService;
        this.mapper = mapper;
        this.kitEligibilityPortProvider = kitEligibilityPortProvider;
        this.inventoryPortProvider = inventoryPortProvider;
    }

    @Override
    @Transactional
    public MembershipKitResponse createOrUpdateKit(
            Long authenticatedUserId,
            Long applicationId,
            MembershipKitRequest request
    ) {
        MembershipKit kit = resolveOwnedEditableKit(authenticatedUserId, applicationId);
        if (request != null && request.deliveryNotes() != null) {
            kit.setDeliveryNotes(request.deliveryNotes().trim());
        }
        MembershipKit saved = kitRepository.save(kit);
        return mapper.toKitResponse(saved, kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(saved.getMembershipKitId()));
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipKitResponse getKitByApplication(Long authenticatedUserId, Long applicationId) {
        MembershipApplication app = applicationRepository.findWithDetailsByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (!app.getUser().getUserId().equals(authenticatedUserId)) {
            throw new MembershipOwnershipException("You do not have permission to view another customer's kit");
        }
        CustomerMembership membership = membershipRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new MembershipKitValidationException("Membership kit has not been provisioned yet"));
        MembershipKit kit = kitRepository.findFirstByCustomerMembership_MembershipIdOrderByMembershipKitIdDesc(membership.getMembershipId())
                .orElseThrow(() -> new MembershipKitValidationException("Membership kit not found for application: " + applicationId));
        return mapper.toKitResponse(kit, kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(kit.getMembershipKitId()));
    }

    @Override
    @Transactional
    public MembershipKitResponse addKitItem(
            Long authenticatedUserId,
            Long applicationId,
            MembershipKitItemRequest request
    ) {
        MembershipKit kit = resolveOwnedEditableKit(authenticatedUserId, applicationId);
        kit = kitRepository.findWithLockByMembershipKitId(kit.getMembershipKitId())
                .orElseThrow(() -> new MembershipKitValidationException("Membership kit not found"));

        if (kitItemRepository.findByMembershipKit_MembershipKitIdAndVariant_VariantId(kit.getMembershipKitId(), request.variantId()).isPresent()) {
            throw new MembershipKitValidationException("Variant is already present in this membership kit; update quantity instead");
        }

        List<MembershipKitItem> existingItems = kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(kit.getMembershipKitId());
        if (existingItems.size() >= MembershipConstants.DEFAULT_MAX_KIT_ITEMS) {
            throw new MembershipKitValidationException("Maximum distinct kit items exceeded (" + MembershipConstants.DEFAULT_MAX_KIT_ITEMS + ")");
        }

        long qtyUnits = Math.max(1L, request.quantity().setScale(0, RoundingMode.CEILING).longValue());
        CatalogVariantSnapshot snapshot = catalogIntegrationService.getPurchasableVariantSnapshot(request.variantId(), qtyUnits)
                .orElseThrow(() -> new MembershipKitValidationException("Product variant not found with id: " + request.variantId()));
        if (!snapshot.availableForPurchase()) {
            throw new MembershipKitValidationException("Product variant is inactive or unavailable: " + snapshot.sku());
        }

        MembershipKitEligibilityPort eligibilityPort = kitEligibilityPortProvider.getIfAvailable();
        if (eligibilityPort != null && !eligibilityPort.isVariantEligibleForMembershipKit(snapshot.productId(), snapshot.variantId())) {
            throw new MembershipKitValidationException("Product variant is not eligible for membership kits: " + snapshot.sku());
        }

        MembershipInventoryPort inventoryPort = inventoryPortProvider.getIfAvailable();
        if (inventoryPort != null && !inventoryPort.isStockAvailableForKit(request.variantId(), request.quantity())) {
            throw new MembershipKitValidationException("Insufficient inventory for kit item: " + snapshot.sku());
        }

        BigDecimal planFeeAllowance = kit.getCustomerMembership().getMembershipPlan().getMembershipFee();
        BigDecimal currentKitValue = existingItems.stream()
                .map(i -> i.getUnitPrice().multiply(i.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal addedValue = snapshot.effectivePrice().multiply(request.quantity().setScale(3, RoundingMode.HALF_UP));
        if (currentKitValue.add(addedValue).setScale(2, RoundingMode.HALF_UP).compareTo(planFeeAllowance) > 0) {
            throw new MembershipKitValidationException(
                    "Selected kit total exceeds plan fee allowance of " + planFeeAllowance
            );
        }

        ProductVariant variantRef = variantRepository.getReferenceById(snapshot.variantId());
        MembershipKitItem item = new MembershipKitItem();
        item.setMembershipKit(kit);
        item.setVariant(variantRef);
        item.setProductNameSnapshot(snapshot.productName());
        item.setSkuSnapshot(snapshot.sku());
        item.setQuantity(request.quantity().setScale(3, RoundingMode.HALF_UP));
        item.setUnitPrice(snapshot.effectivePrice().setScale(2, RoundingMode.HALF_UP));
        item.setItemStatus(KitItemStatus.SELECTED);
        kitItemRepository.save(item);

        kit.setTotalItems(existingItems.size() + 1);
        MembershipKit saved = kitRepository.save(kit);
        return mapper.toKitResponse(saved, kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(saved.getMembershipKitId()));
    }

    @Override
    @Transactional
    public MembershipKitResponse updateKitItemQuantity(
            Long authenticatedUserId,
            Long applicationId,
            Long itemId,
            MembershipKitItemQuantityRequest request
    ) {
        MembershipKit kit = resolveOwnedEditableKit(authenticatedUserId, applicationId);
        kit = kitRepository.findWithLockByMembershipKitId(kit.getMembershipKitId())
                .orElseThrow(() -> new MembershipKitValidationException("Membership kit not found"));

        MembershipKitItem item = kitItemRepository.findByMembershipKitItemIdAndMembershipKit_MembershipKitId(itemId, kit.getMembershipKitId())
                .orElseThrow(() -> new MembershipKitValidationException("Kit item not found with id: " + itemId));

        long qtyUnits = Math.max(1L, request.quantity().setScale(0, RoundingMode.CEILING).longValue());
        CatalogVariantSnapshot snapshot = catalogIntegrationService.getPurchasableVariantSnapshot(item.getVariant().getVariantId(), qtyUnits)
                .orElseThrow(() -> new MembershipKitValidationException("Variant is no longer available"));
        if (!snapshot.availableForPurchase()) {
            throw new MembershipKitValidationException("Variant is inactive: " + snapshot.sku());
        }

        MembershipInventoryPort inventoryPort = inventoryPortProvider.getIfAvailable();
        if (inventoryPort != null && !inventoryPort.isStockAvailableForKit(item.getVariant().getVariantId(), request.quantity())) {
            throw new MembershipKitValidationException("Insufficient inventory for updated quantity");
        }

        List<MembershipKitItem> allItems = kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(kit.getMembershipKitId());
        BigDecimal planFeeAllowance = kit.getCustomerMembership().getMembershipPlan().getMembershipFee();
        BigDecimal otherValue = allItems.stream()
                .filter(i -> !i.getMembershipKitItemId().equals(itemId))
                .map(i -> i.getUnitPrice().multiply(i.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal newLineValue = snapshot.effectivePrice().multiply(request.quantity().setScale(3, RoundingMode.HALF_UP));
        if (otherValue.add(newLineValue).setScale(2, RoundingMode.HALF_UP).compareTo(planFeeAllowance) > 0) {
            throw new MembershipKitValidationException(
                    "Updated kit total exceeds plan fee allowance of " + planFeeAllowance
            );
        }

        item.setQuantity(request.quantity().setScale(3, RoundingMode.HALF_UP));
        item.setUnitPrice(snapshot.effectivePrice().setScale(2, RoundingMode.HALF_UP));
        kitItemRepository.save(item);

        return mapper.toKitResponse(kit, kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(kit.getMembershipKitId()));
    }

    @Override
    @Transactional
    public MembershipKitResponse removeKitItem(Long authenticatedUserId, Long applicationId, Long itemId) {
        MembershipKit kit = resolveOwnedEditableKit(authenticatedUserId, applicationId);
        kit = kitRepository.findWithLockByMembershipKitId(kit.getMembershipKitId())
                .orElseThrow(() -> new MembershipKitValidationException("Membership kit not found"));

        MembershipKitItem item = kitItemRepository.findByMembershipKitItemIdAndMembershipKit_MembershipKitId(itemId, kit.getMembershipKitId())
                .orElseThrow(() -> new MembershipKitValidationException("Kit item not found with id: " + itemId));

        kitItemRepository.delete(item);
        List<MembershipKitItem> remaining = kitItemRepository.findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(kit.getMembershipKitId());
        kit.setTotalItems(remaining.size());
        MembershipKit saved = kitRepository.save(kit);
        return mapper.toKitResponse(saved, remaining);
    }

    private MembershipKit resolveOwnedEditableKit(Long userId, Long applicationId) {
        MembershipApplication app = applicationRepository.findWithDetailsByApplicationId(applicationId)
                .orElseThrow(() -> new MembershipApplicationNotFoundException("Application not found with id: " + applicationId));
        if (!app.getUser().getUserId().equals(userId)) {
            throw new MembershipOwnershipException("You do not have permission to modify another customer's membership kit");
        }
        if (app.getApplicationStatus() == MembershipApplicationStatus.REJECTED
                || app.getApplicationStatus() == MembershipApplicationStatus.CANCELLED
                || app.getApplicationStatus() == MembershipApplicationStatus.COMPLETED) {
            throw new MembershipKitValidationException("Kit cannot be modified in application status: " + app.getApplicationStatus());
        }
        CustomerMembership membership = membershipRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new MembershipKitValidationException(
                        "Application must be approved before selecting membership kit items"
                ));

        MembershipKit kit = kitRepository.findFirstByCustomerMembership_MembershipIdOrderByMembershipKitIdDesc(membership.getMembershipId())
                .orElseGet(() -> {
                    MembershipKit newKit = new MembershipKit();
                    newKit.setKitNumber(MembershipReferenceGenerator.generate("GL-KIT"));
                    newKit.setCustomerMembership(membership);
                    newKit.setKitStatus(KitStatus.NOT_PREPARED);
                    newKit.setTotalItems(0);
                    return kitRepository.save(newKit);
                });

        if (kit.getKitStatus() != KitStatus.NOT_PREPARED) {
            throw new MembershipKitValidationException("Membership kit is locked in status: " + kit.getKitStatus());
        }
        return kit;
    }
}
