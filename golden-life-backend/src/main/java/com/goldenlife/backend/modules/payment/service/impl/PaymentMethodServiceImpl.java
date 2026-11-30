package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.payment.dto.response.PaymentMethodResponse;
import com.goldenlife.backend.modules.payment.entity.PaymentMethod;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentMethodRepository;
import com.goldenlife.backend.modules.payment.service.PaymentMethodService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository methodRepository;
    private final PaymentMapper paymentMapper;

    public PaymentMethodServiceImpl(PaymentMethodRepository methodRepository, PaymentMapper paymentMapper) {
        this.methodRepository = methodRepository;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getActivePaymentMethods() {
        return methodRepository.findByActiveTrueOrderByDisplayOrderAscMethodNameAsc().stream()
                .map(paymentMapper::toMethodResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getAllPaymentMethodsForAdmin() {
        return methodRepository.findAllByOrderByDisplayOrderAscMethodNameAsc().stream()
                .map(paymentMapper::toMethodResponse)
                .toList();
    }

    @Override
    @Transactional
    public PaymentMethodResponse setPaymentMethodActive(Long methodId, boolean active) {
        PaymentMethod method = methodRepository.findById(methodId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment method not found with id: " + methodId));
        method.setActive(active);
        return paymentMapper.toMethodResponse(methodRepository.save(method));
    }
}
