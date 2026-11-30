package com.goldenlife.backend.modules.payment.gateway.provider;

import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.exception.WebhookSignatureException;
import com.goldenlife.backend.modules.payment.gateway.PaymentGateway;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentResponse;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundResponse;
import com.goldenlife.backend.modules.payment.gateway.dto.ParsedWebhookEvent;
import com.goldenlife.backend.modules.payment.validation.PaymentPayloadSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Razorpay HTTP REST & HMAC-SHA256 adapter using JDK HttpClient.
 * Credentials MUST be injected via environment variables or external config; never simulated or hardcoded.
 */
@Component
public class RazorpayPaymentGateway implements PaymentGateway {

    private static final BigDecimal SUBUNIT_MULTIPLIER = new BigDecimal("100");
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

    private final ObjectMapper objectMapper;
    private final PaymentPayloadSanitizer payloadSanitizer;
    private final HttpClient httpClient;
    private final String keyId;
    private final String keySecret;
    private final String webhookSecret;
    private final String baseUrl;

    @Autowired
    public RazorpayPaymentGateway(
            ObjectMapper objectMapper,
            PaymentPayloadSanitizer payloadSanitizer,
            @Value("${goldenlife.payment.razorpay.key-id:}") String keyId,
            @Value("${goldenlife.payment.razorpay.key-secret:}") String keySecret,
            @Value("${goldenlife.payment.razorpay.webhook-secret:}") String webhookSecret,
            @Value("${goldenlife.payment.razorpay.base-url:https://api.razorpay.com/v1}") String baseUrl
    ) {
        this(
                objectMapper,
                payloadSanitizer,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                keyId,
                keySecret,
                webhookSecret,
                baseUrl
        );
    }

    public RazorpayPaymentGateway(
            ObjectMapper objectMapper,
            PaymentPayloadSanitizer payloadSanitizer,
            HttpClient httpClient,
            String keyId,
            String keySecret,
            String webhookSecret,
            String baseUrl
    ) {
        this.objectMapper = objectMapper;
        this.payloadSanitizer = payloadSanitizer;
        this.httpClient = httpClient;
        this.keyId = keyId != null ? keyId.trim() : "";
        this.keySecret = keySecret != null ? keySecret.trim() : "";
        this.webhookSecret = webhookSecret != null ? webhookSecret.trim() : "";
        this.baseUrl = baseUrl != null ? baseUrl.trim() : "https://api.razorpay.com/v1";
    }

    @Override
    public String providerCode() {
        return PaymentConstants.PROVIDER_RAZORPAY;
    }

    @Override
    public boolean isConfigured() {
        return !keyId.isEmpty() && !keySecret.isEmpty();
    }

    @Override
    public GatewayPaymentResponse createGatewayOrder(GatewayPaymentRequest request) {
        if (!isConfigured()) {
            return new GatewayPaymentResponse(
                    false,
                    providerCode(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    "GATEWAY_NOT_CONFIGURED",
                    "Razorpay API credentials (key-id/key-secret) are not configured"
            );
        }

        long amountInSubunits = toSubunits(request.amount());
        Map<String, Object> bodyMap = new LinkedHashMap<>();
        bodyMap.put("amount", amountInSubunits);
        bodyMap.put("currency", request.currencyCode());
        bodyMap.put("receipt", request.paymentNumber());
        bodyMap.put("notes", Map.of("orderNumber", request.orderNumber()));

        String rawRequest = serializeSafe(bodyMap);
        String sanitizedReq = payloadSanitizer.sanitizeJsonString(rawRequest);

        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/orders"))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Authorization", basicAuthHeader())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(rawRequest, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            short status = (short) response.statusCode();
            String sanitizedResp = payloadSanitizer.sanitizeJsonString(response.body());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode json = objectMapper.readTree(response.body());
                String providerOrderId = textOrNull(json, "id");
                if (providerOrderId == null) {
                    return new GatewayPaymentResponse(
                            false, providerCode(), null, null, status,
                            sanitizedReq, sanitizedResp, "MALFORMED_RESPONSE", "Gateway response missing order id"
                    );
                }
                return new GatewayPaymentResponse(
                        true, providerCode(), providerOrderId, keyId, status,
                        sanitizedReq, sanitizedResp, null, null
                );
            }
            return new GatewayPaymentResponse(
                    false, providerCode(), null, null, status,
                    sanitizedReq, sanitizedResp, "HTTP_" + response.statusCode(), "Razorpay order creation rejected"
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new GatewayPaymentResponse(
                    false, providerCode(), null, null, null,
                    sanitizedReq, null, "GATEWAY_INTERRUPTED", "Razorpay request interrupted"
            );
        } catch (Exception ex) {
            return new GatewayPaymentResponse(
                    false, providerCode(), null, null, null,
                    sanitizedReq, null, "GATEWAY_ERROR", "Razorpay communication failure: " + ex.getClass().getSimpleName()
            );
        }
    }

    @Override
    public boolean verifyCheckoutSignature(String providerOrderId, String providerPaymentId, String signature) {
        if (keySecret.isEmpty() || providerOrderId == null || providerPaymentId == null || signature == null) {
            return false;
        }
        String payload = providerOrderId + "|" + providerPaymentId;
        String expected = hmacSha256Hex(payload, keySecret);
        return constantTimeEquals(expected, signature.trim());
    }

    @Override
    public ParsedWebhookEvent verifyAndParseWebhook(
            String rawPayload,
            String signatureHeader,
            String eventIdHeader,
            String timestampHeader
    ) {
        if (webhookSecret.isEmpty()) {
            throw new WebhookSignatureException("Razorpay webhook secret is not configured");
        }
        if (rawPayload == null || rawPayload.isBlank()) {
            throw new WebhookSignatureException("Empty webhook payload");
        }
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new WebhookSignatureException("Missing webhook signature header");
        }

        String expectedSignature = hmacSha256Hex(rawPayload, webhookSecret);
        if (!constantTimeEquals(expectedSignature, signatureHeader.trim())) {
            throw new WebhookSignatureException("Invalid Razorpay webhook signature");
        }

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = textOrNull(root, "event");
            if (eventType == null) {
                throw new WebhookSignatureException("Malformed Razorpay webhook: missing event type");
            }

            long createdAtEpoch = root.hasNonNull("created_at") ? root.get("created_at").asLong() : 0L;
            if (timestampHeader != null && !timestampHeader.isBlank()) {
                long headerEpoch = Long.parseLong(timestampHeader.trim());
                if (Math.abs(Instant.now().getEpochSecond() - headerEpoch) > PaymentConstants.WEBHOOK_REPLAY_TOLERANCE_SECONDS) {
                    throw new WebhookSignatureException("Webhook timestamp outside replay tolerance window");
                }
            } else if (createdAtEpoch > 0L) {
                long ageSeconds = Math.abs(Instant.now().getEpochSecond() - createdAtEpoch);
                if (ageSeconds > PaymentConstants.WEBHOOK_REPLAY_TOLERANCE_SECONDS * 12) {
                    throw new WebhookSignatureException("Webhook event expired beyond replay tolerance window");
                }
            }

            JsonNode paymentEntity = root.path("payload").path("payment").path("entity");
            JsonNode refundEntity = root.path("payload").path("refund").path("entity");

            String providerPaymentId = textOrNull(paymentEntity, "id");
            String providerOrderId = textOrNull(paymentEntity, "order_id");
            String providerRefundId = textOrNull(refundEntity, "id");
            if (providerPaymentId == null) {
                providerPaymentId = textOrNull(refundEntity, "payment_id");
            }

            BigDecimal amount = BigDecimal.ZERO;
            String currency = null;
            if (!refundEntity.isMissingNode() && refundEntity.hasNonNull("amount")) {
                amount = fromSubunits(refundEntity.get("amount").asLong());
                currency = textOrNull(refundEntity, "currency");
            } else if (!paymentEntity.isMissingNode() && paymentEntity.hasNonNull("amount")) {
                amount = fromSubunits(paymentEntity.get("amount").asLong());
                currency = textOrNull(paymentEntity, "currency");
            }

            String eventId = eventIdHeader != null && !eventIdHeader.isBlank()
                    ? eventIdHeader.trim()
                    : textOrNull(root, "event_id");
            if (eventId == null) {
                eventId = sha256Hex(rawPayload).substring(0, 48);
            }

            return new ParsedWebhookEvent(
                    providerCode(),
                    eventId,
                    eventType,
                    providerOrderId,
                    providerPaymentId,
                    providerRefundId,
                    amount,
                    currency != null ? currency.toUpperCase() : null,
                    textOrNull(paymentEntity, "error_code"),
                    textOrNull(paymentEntity, "error_description"),
                    createdAtEpoch
            );
        } catch (WebhookSignatureException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new WebhookSignatureException("Invalid Razorpay webhook JSON payload");
        }
    }

    @Override
    public GatewayRefundResponse initiateRefund(GatewayRefundRequest request) {
        if (!isConfigured()) {
            return new GatewayRefundResponse(
                    false, null, null, null, null, null,
                    "GATEWAY_NOT_CONFIGURED", "Razorpay API credentials are not configured"
            );
        }
        if (request.providerPaymentId() == null || request.providerPaymentId().isBlank()) {
            return new GatewayRefundResponse(
                    false, null, null, null, null, null,
                    "MISSING_PROVIDER_PAYMENT_ID", "Cannot refund payment without verified providerPaymentId"
            );
        }

        Map<String, Object> bodyMap = new LinkedHashMap<>();
        bodyMap.put("amount", toSubunits(request.refundAmount()));
        bodyMap.put("receipt", request.refundNumber());
        if (request.reason() != null) {
            bodyMap.put("notes", Map.of("reason", request.reason()));
        }

        String rawReq = serializeSafe(bodyMap);
        String sanitizedReq = payloadSanitizer.sanitizeJsonString(rawReq);

        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/payments/" + request.providerPaymentId() + "/refund"))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Authorization", basicAuthHeader())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(rawReq, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            short status = (short) response.statusCode();
            String sanitizedResp = payloadSanitizer.sanitizeJsonString(response.body());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode json = objectMapper.readTree(response.body());
                return new GatewayRefundResponse(
                        true,
                        textOrNull(json, "id"),
                        textOrNull(json, "status"),
                        status,
                        sanitizedReq,
                        sanitizedResp,
                        null,
                        null
                );
            }
            return new GatewayRefundResponse(
                    false, null, null, status, sanitizedReq, sanitizedResp,
                    "HTTP_" + response.statusCode(), "Razorpay refund rejected"
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new GatewayRefundResponse(false, null, null, null, sanitizedReq, null, "GATEWAY_INTERRUPTED", "Refund request interrupted");
        } catch (Exception ex) {
            return new GatewayRefundResponse(false, null, null, null, sanitizedReq, null, "GATEWAY_ERROR", "Razorpay refund error: " + ex.getClass().getSimpleName());
        }
    }

    private long toSubunits(BigDecimal amount) {
        return amount.multiply(SUBUNIT_MULTIPLIER).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private BigDecimal fromSubunits(long subunits) {
        return BigDecimal.valueOf(subunits).divide(SUBUNIT_MULTIPLIER, 2, RoundingMode.HALF_UP);
    }

    private String basicAuthHeader() {
        String creds = keyId + ":" + keySecret;
        return "Basic " + Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
    }

    private String serializeSafe(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return "{}";
        }
    }

    private String textOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode() || !node.hasNonNull(field)) {
            return null;
        }
        String text = node.get(field).asString();
        return text != null && !text.isBlank() ? text.trim() : null;
    }

    public static String hmacSha256Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC-SHA256 computation failed", ex);
        }
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
        );
    }
}
