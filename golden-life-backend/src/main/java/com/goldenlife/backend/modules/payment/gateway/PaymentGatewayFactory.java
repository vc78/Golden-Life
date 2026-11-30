package com.goldenlife.backend.modules.payment.gateway;

import com.goldenlife.backend.modules.payment.exception.PaymentInitiationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentGatewayFactory {

    private final Map<String, PaymentGateway> gateways;

    public PaymentGatewayFactory(List<PaymentGateway> gatewayList) {
        this.gateways = gatewayList.stream()
                .collect(Collectors.toMap(
                        g -> g.providerCode().trim().toUpperCase(),
                        Function.identity()
                ));
    }

    public PaymentGateway getGateway(String providerCode) {
        if (providerCode == null || providerCode.isBlank()) {
            throw new PaymentInitiationException("Payment provider is required");
        }
        PaymentGateway gateway = gateways.get(providerCode.trim().toUpperCase());
        if (gateway == null) {
            throw new PaymentInitiationException("Unsupported payment provider: " + providerCode);
        }
        return gateway;
    }

    public boolean supportsProvider(String providerCode) {
        return providerCode != null && gateways.containsKey(providerCode.trim().toUpperCase());
    }
}
