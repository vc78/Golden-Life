package com.goldenlife.backend.modules.auth.token;

import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenServiceTest {

    private AuthSecurityProperties properties;
    private ObjectMapper objectMapper;
    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        properties = new AuthSecurityProperties();
        properties.getJwt().setSecret("golden-life-test-secret-key-at-least-32-bytes-long!");
        properties.getJwt().setIssuer("golden-life-backend");
        properties.getJwt().setAudience("golden-life-clients");
        properties.getJwt().setAccessTokenExpirationSeconds(300);
        objectMapper = new ObjectMapper();
        jwtTokenService = new JwtTokenService(properties, objectMapper, new MockEnvironment());
    }

    @Test
    @DisplayName("Valid HS256 access token parses claims, roles, permissions, and session ID")
    void validAccessToken_ParsesSuccessfully() {
        String token = jwtTokenService.generateAccessToken(
                42L,
                "9876543210",
                77L,
                List.of("CUSTOMER"),
                List.of("ORDER_VIEW", "PRODUCT_VIEW")
        );

        JwtClaims claims = jwtTokenService.parseAndValidateAccessToken(token);

        assertThat(claims.userId()).isEqualTo(42L);
        assertThat(claims.subjectIdentifier()).isEqualTo("9876543210");
        assertThat(claims.sessionId()).isEqualTo(77L);
        assertThat(claims.roles()).containsExactly("CUSTOMER");
        assertThat(claims.permissions()).containsExactly("ORDER_VIEW", "PRODUCT_VIEW");
    }

    @Test
    @DisplayName("Expired token throws TokenExpiredException")
    void expiredToken_ThrowsTokenExpiredException() {
        properties.getJwt().setAccessTokenExpirationSeconds(-5);
        JwtTokenService expiredIssuer = new JwtTokenService(properties, objectMapper, new MockEnvironment());
        String expired = expiredIssuer.generateAccessToken(1L, "9876543210", 10L, List.of("CUSTOMER"), List.of());

        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken(expired))
                .isInstanceOf(TokenExpiredException.class);
    }

    @Test
    @DisplayName("Token signed with a different secret fails signature verification")
    void invalidSignature_ThrowsInvalidTokenException() {
        AuthSecurityProperties otherProps = new AuthSecurityProperties();
        otherProps.getJwt().setSecret("another-completely-different-secret-key-32bytes!");
        JwtTokenService otherService = new JwtTokenService(otherProps, objectMapper, new MockEnvironment());
        String forged = otherService.generateAccessToken(1L, "9876543210", 10L, List.of("SUPER_ADMIN"), List.of());

        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken(forged))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("signature");
    }

    @Test
    @DisplayName("Malformed JWT and alg=none tokens are rejected")
    void malformedToken_ThrowsInvalidTokenException() {
        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken("not.a.valid.jwt"))
                .isInstanceOf(InvalidTokenException.class);

        String algNoneHeader = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"9876543210\",\"uid\":1,\"exp\":9999999999}".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken(algNoneHeader + "." + payload + ".sig"))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName("Invalid issuer or audience is rejected")
    void invalidIssuerOrAudience_ThrowsInvalidTokenException() {
        AuthSecurityProperties wrongIssuerProps = new AuthSecurityProperties();
        wrongIssuerProps.getJwt().setSecret(properties.getJwt().getSecret());
        wrongIssuerProps.getJwt().setIssuer("untrusted-issuer");
        JwtTokenService wrongIssuerService = new JwtTokenService(wrongIssuerProps, objectMapper, new MockEnvironment());
        String token = wrongIssuerService.generateAccessToken(1L, "9876543210", 10L, List.of(), List.of());

        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("issuer");
    }

    @Test
    @DisplayName("Password reset token cannot be accepted as access token")
    void wrongTokenUse_ThrowsInvalidTokenException() {
        String resetToken = jwtTokenService.generatePasswordResetToken(1L, "9876543210");

        assertThatThrownBy(() -> jwtTokenService.parseAndValidateAccessToken(resetToken))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("token type");
    }
}
