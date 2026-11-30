package com.goldenlife.backend.modules.auth.google;

import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verifies Google OAuth2 ID tokens (RS256) against Google's JWKS public keys,
 * validating signature, issuer, audience (GOOGLE_CLIENT_ID), expiry, and email_verified.
 */
@Component
public class GoogleJwksIdTokenVerifier implements GoogleIdTokenVerifier {

    private static final String DEFAULT_JWKS_URL = "https://www.googleapis.com/oauth2/v3/certs";
    private static final Set<String> VALID_ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();
    private static final Duration CACHE_TTL = Duration.ofHours(1);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String clientId;
    private final String jwksUrl;

    private final Map<String, PublicKey> keyCache = new ConcurrentHashMap<>();
    private volatile Instant cacheLoadedAt = Instant.EPOCH;

    @Autowired
    public GoogleJwksIdTokenVerifier(
            ObjectMapper objectMapper,
            @Value("${goldenlife.auth.google.client-id:}") String clientId
    ) {
        this(
                objectMapper,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                clientId,
                DEFAULT_JWKS_URL
        );
    }

    public GoogleJwksIdTokenVerifier(
            ObjectMapper objectMapper,
            HttpClient httpClient,
            String clientId,
            String jwksUrl
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
        this.clientId = clientId != null ? clientId.trim() : "";
        this.jwksUrl = jwksUrl != null && !jwksUrl.isBlank() ? jwksUrl.trim() : DEFAULT_JWKS_URL;
    }

    @Override
    public GoogleTokenClaims verify(String idToken) {
        if (clientId.isEmpty()) {
            throw new InvalidTokenException("Google OAuth client ID is not configured on the server");
        }
        if (idToken == null || idToken.isBlank()) {
            throw new InvalidTokenException("Google ID token is required");
        }

        String[] parts = idToken.trim().split("\\.");
        if (parts.length != 3) {
            throw new InvalidTokenException("Malformed Google ID token");
        }

        try {
            JsonNode header = objectMapper.readTree(URL_DECODER.decode(parts[0]));
            String alg = textOrNull(header, "alg");
            String kid = textOrNull(header, "kid");
            if (!"RS256".equals(alg) || kid == null || kid.isBlank()) {
                throw new InvalidTokenException("Unsupported Google ID token algorithm or missing key id");
            }

            PublicKey publicKey = resolvePublicKey(kid);
            if (publicKey == null) {
                throw new InvalidTokenException("Unknown Google signing key");
            }

            byte[] signedContent = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII);
            byte[] signatureBytes = URL_DECODER.decode(parts[2]);

            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(signedContent);
            if (!verifier.verify(signatureBytes)) {
                throw new InvalidTokenException("Invalid Google ID token signature");
            }

            JsonNode payload = objectMapper.readTree(URL_DECODER.decode(parts[1]));
            String iss = textOrNull(payload, "iss");
            String aud = textOrNull(payload, "aud");
            long expEpoch = payload.path("exp").asLong(0);
            String sub = textOrNull(payload, "sub");
            String email = textOrNull(payload, "email");
            boolean emailVerified = payload.path("email_verified").asBoolean(false);
            String name = textOrNull(payload, "name");

            if (iss == null || !VALID_ISSUERS.contains(iss)) {
                throw new InvalidTokenException("Invalid Google ID token issuer");
            }
            if (!clientId.equals(aud)) {
                throw new InvalidTokenException("Google ID token audience mismatch");
            }
            Instant expiresAt = Instant.ofEpochSecond(expEpoch);
            if (expEpoch <= 0 || Instant.now().isAfter(expiresAt)) {
                throw new TokenExpiredException("Google ID token has expired");
            }
            if (sub == null || email == null || !emailVerified) {
                throw new InvalidTokenException("Google ID token missing verified email");
            }

            return new GoogleTokenClaims(sub, email, emailVerified, name, iss, aud, expiresAt);
        } catch (InvalidTokenException | TokenExpiredException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidTokenException("Failed to verify Google ID token");
        }
    }

    private PublicKey resolvePublicKey(String kid) {
        if (Instant.now().isAfter(cacheLoadedAt.plus(CACHE_TTL)) || !keyCache.containsKey(kid)) {
            refreshJwks();
        }
        return keyCache.get(kid);
    }

    private synchronized void refreshJwks() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(jwksUrl))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return;
            }
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode keys = root.path("keys");
            if (!keys.isArray()) {
                return;
            }
            Map<String, PublicKey> refreshed = new ConcurrentHashMap<>();
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            for (JsonNode keyNode : keys) {
                String kty = textOrNull(keyNode, "kty");
                String kid = textOrNull(keyNode, "kid");
                String n = textOrNull(keyNode, "n");
                String e = textOrNull(keyNode, "e");
                if ("RSA".equals(kty) && kid != null && n != null && e != null) {
                    BigInteger modulus = new BigInteger(1, URL_DECODER.decode(n));
                    BigInteger exponent = new BigInteger(1, URL_DECODER.decode(e));
                    PublicKey pub = keyFactory.generatePublic(new RSAPublicKeySpec(modulus, exponent));
                    refreshed.put(kid, pub);
                }
            }
            if (!refreshed.isEmpty()) {
                keyCache.clear();
                keyCache.putAll(refreshed);
                cacheLoadedAt = Instant.now();
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
            // Preserve previous cache if refresh fails transiently
        }
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode val = node.get(field);
        return (val != null && val.isTextual()) ? val.asText() : null;
    }
}
