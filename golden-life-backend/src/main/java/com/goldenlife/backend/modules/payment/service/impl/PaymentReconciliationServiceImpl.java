package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.dto.request.GatewaySettlementRecord;
import com.goldenlife.backend.modules.payment.dto.request.ReconciliationRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliation;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliationItem;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationItemType;
import com.goldenlife.backend.modules.payment.enums.ReconciliationMatchStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationType;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.exception.ReconciliationException;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentReconciliationItemRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentReconciliationRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.service.PaymentReconciliationService;
import com.goldenlife.backend.modules.payment.validation.PaymentReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PaymentReconciliationServiceImpl implements PaymentReconciliationService {

    private final PaymentRepository paymentRepository;
    private final PaymentReconciliationRepository reconciliationRepository;
    private final PaymentReconciliationItemRepository reconciliationItemRepository;
    private final UserRepository userRepository;
    private final PaymentAuditService auditService;
    private final PaymentMapper paymentMapper;

    public PaymentReconciliationServiceImpl(
            PaymentRepository paymentRepository,
            PaymentReconciliationRepository reconciliationRepository,
            PaymentReconciliationItemRepository reconciliationItemRepository,
            UserRepository userRepository,
            PaymentAuditService auditService,
            PaymentMapper paymentMapper
    ) {
        this.paymentRepository = paymentRepository;
        this.reconciliationRepository = reconciliationRepository;
        this.reconciliationItemRepository = reconciliationItemRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public ReconciliationResponse runReconciliation(Long adminUserId, ReconciliationRequest request) {
        if (request.periodEnd().isBefore(request.periodStart())) {
            throw new ReconciliationException("Reconciliation periodEnd must be on or after periodStart");
        }
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Admin user not found"));

        String provider = request.paymentProvider().trim().toUpperCase();
        List<Payment> internalPayments = paymentRepository.findByPaymentProviderIgnoreCaseAndInitiatedAtBetween(
                provider, request.periodStart(), request.periodEnd()
        );

        List<Payment> capturedInternal = internalPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.CAPTURED
                        || p.getPaymentStatus() == PaymentStatus.PARTIALLY_REFUNDED
                        || p.getPaymentStatus() == PaymentStatus.REFUNDED)
                .toList();

        List<GatewaySettlementRecord> gatewayRecords = request.gatewayRecords() != null ? request.gatewayRecords() : List.of();
        Map<String, GatewaySettlementRecord> gatewayByTxId = new HashMap<>();
        Set<String> duplicateGatewayIds = new HashSet<>();
        for (GatewaySettlementRecord rec : gatewayRecords) {
            if (gatewayByTxId.putIfAbsent(rec.providerTransactionId(), rec) != null) {
                duplicateGatewayIds.add(rec.providerTransactionId());
            }
        }

        LocalDateTime now = LocalDateTime.now();
        PaymentReconciliation recon = new PaymentReconciliation();
        recon.setReconciliationNumber(PaymentReferenceGenerator.generate("GL-REC"));
        recon.setPaymentProvider(provider);
        recon.setReconciliationType(request.reconciliationType() != null ? request.reconciliationType() : ReconciliationType.DAILY);
        recon.setReconciliationStatus(ReconciliationStatus.IN_PROGRESS);
        recon.setPeriodStart(request.periodStart());
        recon.setPeriodEnd(request.periodEnd());
        recon.setInitiatedBy(admin);
        recon.setStartedAt(now);
        recon.setReconciliationNotes(request.notes());
        recon = reconciliationRepository.save(recon);

        List<PaymentReconciliationItem> items = new ArrayList<>();
        Set<String> matchedGatewayIds = new HashSet<>();
        BigDecimal internalTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal gatewayTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        boolean hasDiscrepancies = false;

        for (Payment p : capturedInternal) {
            BigDecimal internalAmt = p.getPaymentAmount().setScale(2, RoundingMode.HALF_UP);
            internalTotal = internalTotal.add(internalAmt);

            PaymentReconciliationItem item = new PaymentReconciliationItem();
            item.setReconciliation(recon);
            item.setPayment(p);
            item.setGatewayTransactionReference(p.getProviderPaymentId());
            item.setGatewayOrderReference(p.getProviderOrderId());
            item.setItemType(ReconciliationItemType.PAYMENT);
            item.setInternalAmount(internalAmt);
            item.setCurrencyCode(p.getCurrencyCode());
            item.setInternalTransactionDate(p.getCapturedAt() != null ? p.getCapturedAt() : p.getInitiatedAt());

            GatewaySettlementRecord gwRec = p.getProviderPaymentId() != null ? gatewayByTxId.get(p.getProviderPaymentId()) : null;
            if (gwRec == null) {
                item.setMatchStatus(ReconciliationMatchStatus.MISSING_IN_GATEWAY);
                item.setGatewayAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                item.setDiscrepancyAmount(internalAmt);
                item.setInvestigationNotes("Captured payment missing from supplied gateway settlement batch");
                hasDiscrepancies = true;
            } else {
                matchedGatewayIds.add(gwRec.providerTransactionId());
                BigDecimal gwAmt = gwRec.amount().setScale(2, RoundingMode.HALF_UP);
                gatewayTotal = gatewayTotal.add(gwAmt);
                item.setGatewayAmount(gwAmt);
                item.setGatewayTransactionDate(gwRec.transactionDate());

                if (duplicateGatewayIds.contains(gwRec.providerTransactionId())) {
                    item.setMatchStatus(ReconciliationMatchStatus.DUPLICATE);
                    item.setDiscrepancyAmount(internalAmt.subtract(gwAmt));
                    item.setInvestigationNotes("Duplicate gateway transaction reference in settlement feed");
                    hasDiscrepancies = true;
                } else if (internalAmt.compareTo(gwAmt) != 0) {
                    item.setMatchStatus(ReconciliationMatchStatus.AMOUNT_MISMATCH);
                    item.setDiscrepancyAmount(internalAmt.subtract(gwAmt));
                    item.setInvestigationNotes("Internal captured amount differs from gateway settlement amount");
                    hasDiscrepancies = true;
                } else {
                    item.setMatchStatus(ReconciliationMatchStatus.MATCHED);
                    item.setDiscrepancyAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                }
            }
            items.add(item);
        }

        // Unmatched gateway records missing internally
        for (GatewaySettlementRecord gwRec : gatewayRecords) {
            if (!matchedGatewayIds.contains(gwRec.providerTransactionId())) {
                BigDecimal gwAmt = gwRec.amount().setScale(2, RoundingMode.HALF_UP);
                gatewayTotal = gatewayTotal.add(gwAmt);
                hasDiscrepancies = true;

                PaymentReconciliationItem missingItem = new PaymentReconciliationItem();
                missingItem.setReconciliation(recon);
                missingItem.setGatewayTransactionReference(gwRec.providerTransactionId());
                missingItem.setGatewayOrderReference(gwRec.providerOrderId());
                missingItem.setItemType(ReconciliationItemType.PAYMENT);
                missingItem.setMatchStatus(ReconciliationMatchStatus.MISSING_IN_INTERNAL);
                missingItem.setInternalAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                missingItem.setGatewayAmount(gwAmt);
                missingItem.setDiscrepancyAmount(gwAmt.negate());
                missingItem.setCurrencyCode(gwRec.currencyCode() != null ? gwRec.currencyCode() : PaymentConstants.DEFAULT_CURRENCY);
                missingItem.setGatewayTransactionDate(gwRec.transactionDate());
                missingItem.setInvestigationNotes("Gateway settlement transaction missing in internal payments table");
                items.add(missingItem);
            }
        }

        List<PaymentReconciliationItem> savedItems = reconciliationItemRepository.saveAll(items);
        recon.setTotalInternalTransactions(capturedInternal.size());
        recon.setTotalGatewayTransactions(gatewayRecords.size());
        recon.setInternalTotalAmount(internalTotal);
        recon.setGatewayTotalAmount(gatewayTotal);
        recon.setDiscrepancyAmount(internalTotal.subtract(gatewayTotal).setScale(2, RoundingMode.HALF_UP));
        recon.setCompletedBy(admin);
        recon.setCompletedAt(LocalDateTime.now());
        recon.setReconciliationStatus(
                hasDiscrepancies ? ReconciliationStatus.COMPLETED_WITH_DISCREPANCIES : ReconciliationStatus.COMPLETED
        );
        PaymentReconciliation completed = reconciliationRepository.save(recon);

        auditService.recordAudit(
                admin, null, null, PaymentAuditActionType.RECONCILIATION_COMPLETED,
                "PAYMENT_RECONCILIATION", completed.getReconciliationId(), null, null,
                "Reconciliation completed with status " + completed.getReconciliationStatus()
        );

        return paymentMapper.toReconciliationResponse(completed, savedItems);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentPagedResponse<ReconciliationResponse> listReconciliations(Pageable pageable) {
        int size = pageable != null && pageable.isPaged()
                ? Math.min(pageable.getPageSize(), PaymentConstants.MAX_PAGE_SIZE)
                : 20;
        Pageable bounded = PageRequest.of(pageable != null && pageable.isPaged() ? pageable.getPageNumber() : 0, size);
        Page<PaymentReconciliation> page = reconciliationRepository.findAllByOrderByReconciliationIdDesc(bounded);
        return PaymentPagedResponse.from(page.map(r -> paymentMapper.toReconciliationResponse(
                r, reconciliationItemRepository.findByReconciliation_ReconciliationIdOrderByReconciliationItemIdAsc(r.getReconciliationId())
        )));
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationResponse getReconciliation(Long reconciliationId) {
        PaymentReconciliation recon = reconciliationRepository.findById(reconciliationId)
                .orElseThrow(() -> new PaymentNotFoundException("Reconciliation not found with id: " + reconciliationId));
        List<PaymentReconciliationItem> items = reconciliationItemRepository
                .findByReconciliation_ReconciliationIdOrderByReconciliationItemIdAsc(reconciliationId);
        return paymentMapper.toReconciliationResponse(recon, items);
    }
}
