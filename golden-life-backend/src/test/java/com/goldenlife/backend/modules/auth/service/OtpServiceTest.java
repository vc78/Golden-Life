package com.goldenlife.backend.modules.auth.service;

import com.goldenlife.backend.modules.auth.dto.request.OtpSendRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpVerifyRequest;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.entity.UserOtp;
import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import com.goldenlife.backend.modules.auth.exception.AuthRateLimitExceededException;
import com.goldenlife.backend.modules.auth.exception.InvalidOtpException;
import com.goldenlife.backend.modules.auth.exception.OtpAttemptLimitExceededException;
import com.goldenlife.backend.modules.auth.exception.OtpExpiredException;
import com.goldenlife.backend.modules.auth.mapper.AuthMapper;
import com.goldenlife.backend.modules.auth.otp.OtpDeliveryGateway;
import com.goldenlife.backend.modules.auth.otp.OtpDeliveryResult;
import com.goldenlife.backend.modules.auth.repository.UserOtpRepository;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.auth.security.AuthSecurityAuditService;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import com.goldenlife.backend.modules.auth.service.impl.OtpServiceImpl;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    @Mock
    private UserOtpRepository otpRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAuthIntegrationService userAuthIntegrationService;

    @Mock
    private OtpDeliveryGateway otpDeliveryGateway;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private SessionService sessionService;

    @Mock
    private AuthSecurityAuditService auditService;

    private PasswordEncoder passwordEncoder;
    private AuthSecurityProperties properties;
    private OtpServiceImpl otpService;
    private AuthRequestMetadata metadata;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        properties = new AuthSecurityProperties();
        properties.getOtp().setExpirationSeconds(300);
        properties.getOtp().setMaxAttempts((short) 3);
        properties.getOtp().setResendCooldownSeconds(60);
        properties.getOtp().setMaxRequestsPerWindow(5);

        otpService = new OtpServiceImpl(
                otpRepository,
                userRepository,
                userAuthIntegrationService,
                passwordEncoder,
                otpDeliveryGateway,
                jwtTokenService,
                sessionService,
                properties,
                auditService,
                new AuthMapper()
        );

        metadata = new AuthRequestMetadata("127.0.0.1", "JUnit", null, DeviceType.OTHER, null, null, null, LoginSource.API);
    }

    @Test
    @DisplayName("Sending OTP hashes OTP securely and never marks provider configured falsely")
    void sendOtp_HashesOtpAndHonorsDeliveryGateway() {
        when(otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.MOBILE_VERIFICATION))
                .thenReturn(Optional.empty());
        when(otpRepository.countByMobileNumberAndCreatedAtAfter(eq("9876543210"), any())).thenReturn(0L);
        when(userRepository.findByMobileNumber("9876543210")).thenReturn(Optional.empty());
        when(otpRepository.save(any(UserOtp.class))).thenAnswer(inv -> {
            UserOtp o = inv.getArgument(0);
            ReflectionTestUtils.setField(o, "otpId", 11L);
            return o;
        });
        when(otpDeliveryGateway.dispatchSmsOtp(eq("9876543210"), anyString(), eq(OtpPurpose.MOBILE_VERIFICATION)))
                .thenReturn(new OtpDeliveryResult(false, "PROVIDER_NOT_CONFIGURED", "Not configured"));

        OtpChallengeResponse response = otpService.sendOtp(
                new OtpSendRequest("9876543210", OtpPurpose.MOBILE_VERIFICATION),
                metadata
        );

        assertThat(response.maskedDestination()).isEqualTo("******3210");
        assertThat(response.deliveryDispatched()).isFalse();
        assertThat(response.deliveryStatus()).isEqualTo("PROVIDER_NOT_CONFIGURED");

        ArgumentCaptor<UserOtp> otpCaptor = ArgumentCaptor.forClass(UserOtp.class);
        verify(otpRepository).save(otpCaptor.capture());
        ArgumentCaptor<String> rawOtpCaptor = ArgumentCaptor.forClass(String.class);
        verify(otpDeliveryGateway).dispatchSmsOtp(eq("9876543210"), rawOtpCaptor.capture(), eq(OtpPurpose.MOBILE_VERIFICATION));

        String rawOtp = rawOtpCaptor.getValue();
        assertThat(rawOtp).matches("^[0-9]{6}$");
        assertThat(otpCaptor.getValue().getOtpHash()).isNotEqualTo(rawOtp);
        assertThat(passwordEncoder.matches(rawOtp, otpCaptor.getValue().getOtpHash())).isTrue();
    }

    @Test
    @DisplayName("Resending OTP inside cooldown window throws AuthRateLimitExceededException")
    void sendOtp_CooldownActive_ThrowsRateLimit() {
        UserOtp recent = new UserOtp();
        ReflectionTestUtils.setField(recent, "createdAt", LocalDateTime.now().minusSeconds(10));
        when(otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.LOGIN))
                .thenReturn(Optional.of(recent));

        assertThatThrownBy(() -> otpService.sendOtp(new OtpSendRequest("9876543210", OtpPurpose.LOGIN), metadata))
                .isInstanceOf(AuthRateLimitExceededException.class);
    }

    @Test
    @DisplayName("Verifying valid OTP consumes it atomically and verifies mobile")
    void verifyOtp_Success() {
        User user = new User();
        ReflectionTestUtils.setField(user, "userId", 5L);
        user.setAccountStatus(UserStatus.PENDING_VERIFICATION);

        UserOtp otpEntity = new UserOtp();
        ReflectionTestUtils.setField(otpEntity, "otpId", 99L);
        otpEntity.setUser(user);
        otpEntity.setMobileNumber("9876543210");
        otpEntity.setOtpHash(passwordEncoder.encode("123456"));
        otpEntity.setPurpose(OtpPurpose.MOBILE_VERIFICATION);
        otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpEntity.setUsed(false);

        when(otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.MOBILE_VERIFICATION))
                .thenReturn(Optional.of(otpEntity));
        when(otpRepository.consumeOtpAtomically(eq(99L), any())).thenReturn(1);

        OtpVerificationResponse resp = otpService.verifyOtp(
                new OtpVerifyRequest("9876543210", "123456", OtpPurpose.MOBILE_VERIFICATION),
                metadata
        );

        assertThat(resp.verified()).isTrue();
        verify(userAuthIntegrationService).markMobileVerified(5L);
    }

    @Test
    @DisplayName("Wrong OTP increments attempts and throws OtpAttemptLimitExceededException at max")
    void verifyOtp_WrongAndMaxAttempts() {
        UserOtp otpEntity = new UserOtp();
        ReflectionTestUtils.setField(otpEntity, "otpId", 99L);
        otpEntity.setMobileNumber("9876543210");
        otpEntity.setOtpHash(passwordEncoder.encode("654321"));
        otpEntity.setPurpose(OtpPurpose.MOBILE_VERIFICATION);
        otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpEntity.setAttempts((short) 2); // max is 3

        when(otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.MOBILE_VERIFICATION))
                .thenReturn(Optional.of(otpEntity));

        assertThatThrownBy(() -> otpService.verifyOtp(
                new OtpVerifyRequest("9876543210", "000000", OtpPurpose.MOBILE_VERIFICATION),
                metadata
        )).isInstanceOf(OtpAttemptLimitExceededException.class);

        verify(auditService).recordOtpFailedAttempt(99L, true);
    }

    @Test
    @DisplayName("Expired OTP throws OtpExpiredException and reused OTP throws InvalidOtpException")
    void verifyOtp_ExpiredAndReused() {
        UserOtp expired = new UserOtp();
        ReflectionTestUtils.setField(expired, "otpId", 10L);
        expired.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        expired.setUsed(false);

        when(otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc("9876543210", OtpPurpose.MOBILE_VERIFICATION))
                .thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> otpService.verifyOtp(
                new OtpVerifyRequest("9876543210", "123456", OtpPurpose.MOBILE_VERIFICATION),
                metadata
        )).isInstanceOf(OtpExpiredException.class);

        expired.setUsed(true);
        assertThatThrownBy(() -> otpService.verifyOtp(
                new OtpVerifyRequest("9876543210", "123456", OtpPurpose.MOBILE_VERIFICATION),
                metadata
        )).isInstanceOf(InvalidOtpException.class);
    }
}
