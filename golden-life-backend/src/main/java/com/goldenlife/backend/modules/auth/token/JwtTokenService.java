package com.goldenlife.backend.modules.auth.token;

import com.goldenlife.backend.modules.auth.constants.AuthConstants;
import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * HS256 JWT (RFC 7519) signing and validation service using JDK JCA HMAC-SHA256
 * and constant-time signature comparison. Signing secret is loaded from configuration
 * or JWT_SECRET environment variable and is never hardcoded.
 */
@Component
public class JwtTokenService {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final AuthSecurityProperties properties;
    private final ObjectMapper objectMapper;
    private final byte[] signingKeyBytes;

    public JwtTokenService(
            AuthSecurityProperties properties,
            ObjectMapper objectMapper,
            Environment environment
    ) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.signingKeyBytes = resolveSigningKey(properties, environment);
    }

    public String generateAccessToken(
            Long userId,
            String mobileNumber,
            Long sessionId,
            List<String> roles,
            List<String> permissions
    ) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.getJwt().getAccessTokenExpirationSeconds());

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", properties.getJwt().getIssuer());
        claims.put("aud", properties.getJwt().getAudience());
        claims.put("sub", mobileNumber);
        claims.put("uid", userId);
        claims.put("jti", UUID.randomUUID().toString());
        claims.put(AuthConstants.CLAIM_TOKEN_USE, AuthConstants.TOKEN_USE_ACCESS);
        claims.put(AuthConstants.CLAIM_SESSION_ID, sessionId);
        claims.put(AuthConstants.CLAIM_ROLES, roles != null ? roles : List.of());
        claims.put(AuthConstants.CLAIM_PERMISSIONS, permissions != null ? permissions : List.of());
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", expiresAt.getEpochSecond());

        return signJwt(claims);
    }

    public String generatePasswordResetToken(Long userId, String mobileNumber) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.getJwt().getPasswordResetTokenExpirationSeconds());

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", properties.getJwt().getIssuer());
        claims.put("aud", properties.getJwt().getAudience());
        claims.put("sub", mobileNumber);
        claims.put("uid", userId);
        claims.put("jti", UUID.randomUUID().toString());
        claims.put(AuthConstants.CLAIM_TOKEN_USE, AuthConstants.TOKEN_USE_PASSWORD_RESET);
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", expiresAt.getEpochSecond());

        return signJwt(claims);
    }

    public String generateEmailVerificationToken(Long userId, String mobileNumber, String email) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.getJwt().getEmailVerificationTokenExpirationSeconds());

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", properties.getJwt().getIssuer());
        claims.put("aud", properties.getJwt().getAudience());
        claims.put("sub", mobileNumber);
        claims.put("uid", userId);
        claims.put("jti", UUID.randomUUID().toString());
        claims.put(AuthConstants.CLAIM_TOKEN_USE, AuthConstants.TOKEN_USE_EMAIL_VERIFICATION);
        claims.put(AuthConstants.CLAIM_EMAIL, email);
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", expiresAt.getEpochSecond());

        return signJwt(claims);
    }

    public JwtClaims parseAndValidateAccessToken(String token) {
        return parseAndValidateToken(token, AuthConstants.TOKEN_USE_ACCESS);
    }

    public JwtClaims parseAndValidatePasswordResetToken(String token) {
        return parseAndValidateToken(token, AuthConstants.TOKEN_USE_PASSWORD_RESET);
    }

    public JwtClaims parseAndValidateEmailVerificationToken(String token) {
        return parseAndValidateToken(token, AuthConstants.TOKEN_USE_EMAIL_VERIFICATION);
    }

    public JwtClaims parseAndValidateToken(String token, String expectedTokenUse) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Token is missing");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new InvalidTokenException("Malformed JWT structure");
        }

        byte[] headerBytes;
        byte[] payloadBytes;
        byte[] providedSig;
        try {
            headerBytes = URL_DECODER.decode(parts[0]);
            payloadBytes = URL_DECODER.decode(parts[1]);
            providedSig = URL_DECODER.decode(parts[2]);
        } catch (IllegalArgumentException ex) {
            throw new InvalidTokenException("Malformed JWT encoding");
        }

        JsonNode headerNode;
        JsonNode payloadNode;
        try {
            headerNode = objectMapper.readTree(headerBytes);
            payloadNode = objectMapper.readTree(payloadBytes);
        } catch (JacksonException ex) {
            throw new InvalidTokenException("Malformed JWT JSON payload");
        }

        String alg = headerNode.path("alg").asString("");
        if (!"HS256".equals(alg)) {
            throw new InvalidTokenException("Unsupported JWT signing algorithm");
        }

        byte[] expectedSig = computeHmacSha256(parts[0] + "." + parts[1]);
        if (!MessageDigest.isEqual(expectedSig, providedSig)) {
            throw new InvalidTokenException("Invalid token signature");
        }

        String expectedIssuer = properties.getJwt().getIssuer();
        if (expectedIssuer != null && !expectedIssuer.isBlank()) {
            String tokenIssuer = payloadNode.path("iss").asString("");
            if (!expectedIssuer.equals(tokenIssuer)) {
                throw new InvalidTokenException("Invalid token issuer");
            }
        }

        String expectedAudience = properties.getJwt().getAudience();
        if (expectedAudience != null && !expectedAudience.isBlank()) {
            String tokenAudience = payloadNode.path("aud").asString("");
            if (!expectedAudience.equals(tokenAudience)) {
                throw new InvalidTokenException("Invalid token audience");
            }
        }

        long expEpoch = payloadNode.path("exp").asLong(-1L);
        if (expEpoch <= 0) {
            throw new InvalidTokenException("Token expiration claim is missing");
        }
        Instant expiresAt = Instant.ofEpochSecond(expEpoch);
        if (!expiresAt.isAfter(Instant.now())) {
            throw new TokenExpiredException("Token has expired");
        }

        long iatEpoch = payloadNode.path("iat").asLong(-1L);
        Instant issuedAt = iatEpoch > 0 ? Instant.ofEpochSecond(iatEpoch) : null;

        String tokenUse = payloadNode.path(AuthConstants.CLAIM_TOKEN_USE).asString("");
        if (expectedTokenUse != null && !expectedTokenUse.equals(tokenUse)) {
            throw new InvalidTokenException("Invalid token type for this operation");
        }

        long userId = payloadNode.path("uid").asLong(-1L);
        String subject = payloadNode.path("sub").asString(null);
        if (userId <= 0 || subject == null || subject.isBlank()) {
            throw new InvalidTokenException("Token subject claims are invalid");
        }

        Long sessionId = payloadNode.hasNonNull(AuthConstants.CLAIM_SESSION_ID)
                ? payloadNode.path(AuthConstants.CLAIM_SESSION_ID).asLong()
                : null;

        String tokenId = payloadNode.path("jti").asString(null);
        String email = payloadNode.hasNonNull(AuthConstants.CLAIM_EMAIL)
                ? payloadNode.path(AuthConstants.CLAIM_EMAIL).asString(null)
                : null;

        List<String> roles = extractStringList(payloadNode.path(AuthConstants.CLAIM_ROLES));
        List<String> permissions = extractStringList(payloadNode.path(AuthConstants.CLAIM_PERMISSIONS));

        return new JwtClaims(tokenId, userId, subject, sessionId, tokenUse, email, roles, permissions, issuedAt, expiresAt);
    }

    private String signJwt(Map<String, Object> claims) {
        try {
            Map<String, String> header = Map.of("alg", "HS256", "typ", "JWT");
            String encodedHeader = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String encodedPayload = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(claims));
            String signingInput = encodedHeader + "." + encodedPayload;
            String encodedSignature = URL_ENCODER.encodeToString(computeHmacSha256(signingInput));
            return signingInput + "." + encodedSignature;
        } catch (JacksonException ex) {
            throw new IllegalStateException("Failed to serialize JWT claims", ex);
        }
    }

    private byte[] computeHmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(signingKeyBytes, HMAC_ALG));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to compute HS256 signature", ex);
        }
    }

    private List<String> extractStringList(JsonNode arrayNode) {
        if (arrayNode == null || !arrayNode.isArray()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (JsonNode element : arrayNode) {
            if (element.isString()) {
                result.add(element.asString());
            }
        }
        return List.copyOf(result);
    }

    private byte[] resolveSigningKey(AuthSecurityProperties props, Environment env) {
        String configuredSecret = props.getJwt().getSecret();
        if (configuredSecret == null || configuredSecret.isBlank()) {
            configuredSecret = env.getProperty("JWT_SECRET");
        }
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            byte[] keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < AuthConstants.MIN_HMAC_KEY_BYTES) {
                throw new IllegalStateException(
                        "Configured JWT secret must be at least " + AuthConstants.MIN_HMAC_KEY_BYTES + " bytes for HS256"
                );
            }
            return keyBytes;
        }
        if (props.getJwt().isRequireConfiguredSecret()) {
            throw new IllegalStateException("JWT_SECRET / goldenlife.auth.jwt.secret must be configured");
        }
        log.warn("No JWT_SECRET configured; generating ephemeral per-process HS256 signing key. Configure JWT_SECRET before deployment.");
        byte[] ephemeral = new byte[AuthConstants.MIN_HMAC_KEY_BYTES];
        new SecureRandom().nextBytes(ephemeral);
        return ephemeral;
    }
}
