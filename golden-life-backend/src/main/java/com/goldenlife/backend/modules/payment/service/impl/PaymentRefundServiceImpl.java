package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.payment.dto.request.AdminRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.CustomerRefundRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.exception.PaymentOwnershipException;
import com.goldenlife.backend.modules.payment.gateway.PaymentGateway;
import com.goldenlife.backend.modules.payment.gateway.PaymentGatewayFactory;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundResponse;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.service.PaymentRefundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentRefundServiceImpl implements PaymentRefundService {

    private final PaymentRefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentRefundPersistenceHelper refundPersistenceHelper;
    private final PaymentGatewayFactory gatewayFactory;
    private final PaymentMapper paymentMapper;

    public PaymentRefundServiceImpl(
            PaymentRefundRepository refundRepository,
            PaymentRepository paymentRepository,
            PaymentRefundPersistenceHelper refundPersistenceHelper,
            PaymentGatewayFactory gatewayFactory,
            PaymentMapper paymentMapper
    ) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.refundPersistenceHelper = refundPersistenceHelper;
        this.gatewayFactory = gatewayFactory;
        this.paymentMapper = paymentMapper;
    }

    @Override
    public PaymentRefundResponse requestCustomerRefund(Long authenticatedUserId, CustomerRefundRequest request) {
        PaymentRefundPersistenceHelper.PreparedRefund prepared = refundPersistenceHelper.prepareRefund(
                authenticatedUserId,
                request.paymentId(),
                request.refundAmount(),
                request.refundReason(),
                request.refundMethod(),
                null,
                request.customerReason().trim(),
                null,
                true
        );
        return paymentMapper.toRefundResponse(prepared.refund());
    }

    @Override
    public PaymentRefundResponse initiateAdminRefund(Long adminUserId, Long paymentId, AdminRefundRequest request) {
        PaymentRefundPersistenceHelper.PreparedRefund prepared = refundPersistenceHelper.prepareRefund(
                adminUserId,
                paymentId,
                request.refundAmount(),
                request.refundReason(),
                request.refundMethod(),
                request.orderRefundId(),
                null,
                request.adminNotes() != null ? request.adminNotes().trim() : null,
                false
        );

        PaymentGateway gateway = gatewayFactory.getGateway(prepared.paymentProvider());
        GatewayRefundResponse gatewayResponse = gateway.initiateRefund(new GatewayRefundRequest(
                prepared.providerPaymentId(),
                prepared.refund().getRefundNumber(),
                prepared.refund().getRefundAmount(),
                prepared.refund().getCurrencyCode(),
                request.refundReason().name()
        ));

        PaymentRefund updated = refundPersistenceHelper.recordRefundGatewayResult(
                prepared.refund().getPaymentRefundId(),
                prepared.refundTransaction().getRefundTransactionId(),
                gatewayResponse
        );
        return paymentMapper.toRefundResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentRefundResponse getCustomerRefund(Long authenticatedUserId, Long paymentRefundId) {
        PaymentRefund refund = refundRepository.findWithDetailsByPaymentRefundId(paymentRefundId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment refund not found with id: " + paymentRefundId));
        if (!refund.getPayment().getUser().getUserId().equals(authenticatedUserId)) {
            throw new PaymentOwnershipException("You do not have permission to view this refund");
        }
        return paymentMapper.toRefundResponse(refund);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentRefundResponse> getRefundsForPayment(Long paymentId) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new PaymentNotFoundException("Payment not found with id: " + paymentId);
        }
        return refundRepository.findByPayment_PaymentIdOrderByPaymentRefundIdDesc(paymentId).stream()
                .map(paymentMapper::toRefundResponse)
                .toList();
    }
}
