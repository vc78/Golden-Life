package com.goldenlife.backend.modules.payment.validation;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Redacts card details, CVVs, UPI PINs, tokens, and secrets before persisting logs or webhooks.
 */
@Component
public class PaymentPayloadSanitizer {

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "card", "card_number", "cardnumber", "number", "cvv", "cvc",
            "pin", "upi_pin", "mpin", "token", "access_token", "refresh_token",
            "secret", "key_secret", "webhook_secret", "password", "authorization"
    );

    private final ObjectMapper objectMapper;

    public PaymentPayloadSanitizer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String sanitizeJsonString(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode redacted = redactNode(root);
            return objectMapper.writeValueAsString(redacted);
        } catch (Exception ex) {
            return "{\"redactedRaw\":true}";
        }
    }

    private JsonNode redactNode(JsonNode node) {
        if (node == null) {
            return null;
        }
        if (node instanceof ObjectNode obj) {
            ObjectNode copy = objectMapper.createObjectNode();
            obj.properties().forEach(entry -> {
                String fieldName = entry.getKey();
                if (SENSITIVE_KEYS.contains(fieldName.toLowerCase())) {
                    copy.put(fieldName, "[REDACTED]");
                } else {
                    copy.set(fieldName, redactNode(entry.getValue()));
                }
            });
            return copy;
        }
        if (node instanceof ArrayNode arr) {
            ArrayNode copy = objectMapper.createArrayNode();
            for (JsonNode item : arr) {
                copy.add(redactNode(item));
            }
            return copy;
        }
        return node;
    }
}
