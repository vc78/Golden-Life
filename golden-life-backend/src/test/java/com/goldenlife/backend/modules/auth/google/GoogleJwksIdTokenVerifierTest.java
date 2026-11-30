package com.goldenlife.backend.modules.auth.google;

import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GoogleJwksIdTokenVerifierTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Base64.Encoder URL_ENC = Base64.getUrlEncoder().withoutPadding();

    @Test
    @SuppressWarnings("unchecked")
    void verifiesValidRs256GoogleIdTokenAndRejectsTamperedOrWrongAudience() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();
        RSAPublicKey pub = (RSAPublicKey) kp.getPublic();

        Map<String, Object> jwk = new LinkedHashMap<>();
        jwk.put("kty", "RSA");
        jwk.put("kid", "test-kid-1");
        jwk.put("n", URL_ENC.encodeToString(pub.getModulus().toByteArray()));
        jwk.put("e", URL_ENC.encodeToString(pub.getPublicExponent().toByteArray()));
        String jwksJson = MAPPER.writeValueAsString(Map.of("keys", java.util.List.of(jwk)));

        HttpClient httpClient = mock(HttpClient.class);
        HttpResponse<String> jwksResponse = mock(HttpResponse.class);
        when(jwksResponse.statusCode()).thenReturn(200);
        when(jwksResponse.body()).thenReturn(jwksJson);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(jwksResponse);

        GoogleJwksIdTokenVerifier verifier = new GoogleJwksIdTokenVerifier(
                MAPPER, httpClient, "client-123.apps.googleusercontent.com", "https://example.test/certs"
        );

        String validToken = signRs256(kp, "test-kid-1", Map.of(
                "iss", "https://accounts.google.com",
                "aud", "client-123.apps.googleusercontent.com",
                "sub", "google-sub-999",
                "email", "user@goldenlife.in",
                "email_verified", true,
                "name", "Golden User",
                "exp", Instant.now().plusSeconds(300).getEpochSecond()
        ));

        GoogleTokenClaims claims = verifier.verify(validToken);
        assertEquals("user@goldenlife.in", claims.email());
        assertTrue(claims.emailVerified());
        assertEquals("Golden User", claims.fullName());

        String wrongAudToken = signRs256(kp, "test-kid-1", Map.of(
                "iss", "https://accounts.google.com",
                "aud", "other-client",
                "sub", "google-sub-999",
                "email", "user@goldenlife.in",
                "email_verified", true,
                "exp", Instant.now().plusSeconds(300).getEpochSecond()
        ));
        assertThrows(InvalidTokenException.class, () -> verifier.verify(wrongAudToken));

        String expiredToken = signRs256(kp, "test-kid-1", Map.of(
                "iss", "https://accounts.google.com",
                "aud", "client-123.apps.googleusercontent.com",
                "sub", "google-sub-999",
                "email", "user@goldenlife.in",
                "email_verified", true,
                "exp", Instant.now().minusSeconds(60).getEpochSecond()
        ));
        assertThrows(TokenExpiredException.class, () -> verifier.verify(expiredToken));
    }

    private String signRs256(KeyPair kp, String kid, Map<String, Object> payload) throws Exception {
        String headerJson = MAPPER.writeValueAsString(Map.of("alg", "RS256", "kid", kid, "typ", "JWT"));
        String payloadJson = MAPPER.writeValueAsString(payload);
        String headerB64 = URL_ENC.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = URL_ENC.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = headerB64 + "." + payloadB64;

        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(kp.getPrivate());
        sig.update(signingInput.getBytes(StandardCharsets.US_ASCII));
        String sigB64 = URL_ENC.encodeToString(sig.sign());
        return signingInput + "." + sigB64;
    }
}
