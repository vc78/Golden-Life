package com.goldenlife.backend.modules.auth.service.impl;

import com.goldenlife.backend.modules.auth.constants.AuthConstants;
import com.goldenlife.backend.modules.auth.dto.request.OtpSendRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpVerifyRequest;
import com.goldenlife.backend.modules.auth.dto.response.AuthenticatedUserResponse;
import com.goldenlife.backend.modules.auth.dto.response.LoginResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.entity.UserOtp;
import com.goldenlife.backend.modules.auth.enums.AuthenticationMethod;
import com.goldenlife.backend.modules.auth.enums.LoginStatus;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.auth.exception.AccountNotActiveException;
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
import com.goldenlife.backend.modules.auth.service.OtpService;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.auth.validation.AuthInputHelper;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpServiceImpl implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);

    private final UserOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final UserAuthIntegrationService userAuthIntegrationService;
    private final PasswordEncoder passwordEncoder;
    private final OtpDeliveryGateway otpDeliveryGateway;
    private final JwtTokenService jwtTokenService;
    private final SessionService sessionService;
    private final AuthSecurityProperties properties;
    private final AuthSecurityAuditService auditService;
    private final AuthMapper authMapper;
    private final Environment environment;
    private final boolean demoEchoEnabled;

    public OtpServiceImpl(
            UserOtpRepository otpRepository,
            UserRepository userRepository,
            UserAuthIntegrationService userAuthIntegrationService,
            PasswordEncoder passwordEncoder,
            OtpDeliveryGateway otpDeliveryGateway,
            JwtTokenService jwtTokenService,
            SessionService sessionService,
            AuthSecurityProperties properties,
            AuthSecurityAuditService auditService,
            AuthMapper authMapper
    ) {
        this(otpRepository, userRepository, userAuthIntegrationService, passwordEncoder,
                otpDeliveryGateway, jwtTokenService, sessionService, properties,
                auditService, authMapper, null, false);
    }

    @Autowired
    public OtpServiceImpl(
            UserOtpRepository otpRepository,
            UserRepository userRepository,
            UserAuthIntegrationService userAuthIntegrationService,
            PasswordEncoder passwordEncoder,
            OtpDeliveryGateway otpDeliveryGateway,
            JwtTokenService jwtTokenService,
            SessionService sessionService,
            AuthSecurityProperties properties,
            AuthSecurityAuditService auditService,
            AuthMapper authMapper,
            Environment environment,
            @Value("${goldenlife.auth.otp.demo-echo-enabled:false}") boolean demoEchoEnabled
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.userAuthIntegrationService = userAuthIntegrationService;
        this.passwordEncoder = passwordEncoder;
        this.otpDeliveryGateway = otpDeliveryGateway;
        this.jwtTokenService = jwtTokenService;
        this.sessionService = sessionService;
        this.properties = properties;
        this.auditService = auditService;
        this.authMapper = authMapper;
        this.environment = environment;
        this.demoEchoEnabled = demoEchoEnabled;
    }

    @Override
    @Transactional
    public OtpChallengeResponse sendOtp(OtpSendRequest request, AuthRequestMetadata metadata) {
        String mobile = AuthInputHelper.normalizeMobileNumber(request.mobileNumber());
        if (!AuthInputHelper.isValidIndianMobile(mobile)) {
            throw new InvalidOtpException("Enter a valid 10-digit Indian mobile number");
        }

        LocalDateTime now = LocalDateTime.now();

        // Resend cooldown check
        Optional<UserOtp> latestOpt = otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc(
                mobile,
                request.purpose()
        );
        if (latestOpt.isPresent() && latestOpt.get().getCreatedAt() != null) {
            LocalDateTime allowedAfter = latestOpt.get().getCreatedAt()
                    .plusSeconds(properties.getOtp().getResendCooldownSeconds());
            if (now.isBefore(allowedAfter)) {
                throw new AuthRateLimitExceededException(
                        "Please wait before requesting another OTP"
                );
            }
        }

        // Sliding window OTP request throttling
        LocalDateTime windowStart = now.minusMinutes(properties.getOtp().getRequestWindowMinutes());
        long recentRequests = otpRepository.countByMobileNumberAndCreatedAtAfter(mobile, windowStart);
        if (recentRequests >= properties.getOtp().getMaxRequestsPerWindow()) {
            throw new AuthRateLimitExceededException(
                    "Maximum OTP request limit exceeded. Please try again later."
            );
        }

        Optional<User> userOpt = userRepository.findByMobileNumber(mobile);
        if (userOpt.isPresent() && userOpt.get().getAccountStatus() == UserStatus.BLOCKED) {
            // Do not expose account existence or blocked state on public OTP send; still do not issue active OTP
            log.warn("Suppressed OTP generation for blocked account");
            return new OtpChallengeResponse(
                    request.purpose(),
                    maskMobile(mobile),
                    properties.getOtp().getExpirationSeconds(),
                    properties.getOtp().getResendCooldownSeconds(),
                    false,
                    "SUPPRESSED",
                    "If the mobile number is eligible, an OTP challenge has been initiated."
            );
        }

        otpRepository.invalidateActiveOtps(mobile, request.purpose());

        String rawOtp = AuthInputHelper.generateNumericOtp(AuthConstants.OTP_LENGTH);
        UserOtp otpEntity = new UserOtp();
        otpEntity.setUser(userOpt.orElse(null));
        otpEntity.setMobileNumber(mobile);
        otpEntity.setOtpHash(passwordEncoder.encode(rawOtp));
        otpEntity.setPurpose(request.purpose());
        otpEntity.setExpiresAt(now.plusSeconds(properties.getOtp().getExpirationSeconds()));
        otpEntity.setAttempts((short) 0);
        otpEntity.setUsed(false);
        otpRepository.save(otpEntity);

        OtpDeliveryResult delivery = otpDeliveryGateway.dispatchSmsOtp(mobile, rawOtp, request.purpose());

        auditService.recordSecurityEvent(
                userOpt.map(User::getUserId).orElse(null),
                SecurityActionType.OTHER,
                "USER_OTP",
                otpEntity.getOtpId(),
                "OTP challenge generated for purpose " + request.purpose(),
                SecurityActionStatus.SUCCESS,
                metadata
        );

        String demoOtp = (demoEchoEnabled
                && environment != null
                && environment.acceptsProfiles(Profiles.of("dev"))
                && !environment.acceptsProfiles(Profiles.of("prod")))
                ? rawOtp
                : null;

        return new OtpChallengeResponse(
                request.purpose(),
                maskMobile(mobile),
                properties.getOtp().getExpirationSeconds(),
                properties.getOtp().getResendCooldownSeconds(),
                delivery.dispatched(),
                delivery.deliveryStatus(),
                delivery.message(),
                demoOtp
        );
    }

    @Override
    @Transactional
    public OtpVerificationResponse verifyOtp(OtpVerifyRequest request, AuthRequestMetadata metadata) {
        String mobile = AuthInputHelper.normalizeMobileNumber(request.mobileNumber());
        if (!AuthInputHelper.isValidIndianMobile(mobile)) {
            throw new InvalidOtpException("Enter a valid 10-digit Indian mobile number");
        }

        UserOtp otpEntity = otpRepository.findTopByMobileNumberAndPurposeOrderByCreatedAtDesc(
                        mobile,
                        request.purpose()
                )
                .orElseThrow(() -> new InvalidOtpException("Invalid or expired OTP"));

        if (otpEntity.isUsed()) {
            throw new InvalidOtpException("OTP has already been used or invalidated");
        }

        LocalDateTime now = LocalDateTime.now();
        if (!otpEntity.getExpiresAt().isAfter(now)) {
            throw new OtpExpiredException("OTP has expired");
        }

        short maxAttempts = properties.getOtp().getMaxAttempts();
        if (otpEntity.getAttempts() >= maxAttempts) {
            throw new OtpAttemptLimitExceededException("Maximum OTP verification attempts exceeded");
        }

        if (!passwordEncoder.matches(request.otp(), otpEntity.getOtpHash())) {
            boolean maxReached = (otpEntity.getAttempts() + 1) >= maxAttempts;
            auditService.recordOtpFailedAttempt(otpEntity.getOtpId(), maxReached);
            auditService.recordSecurityEvent(
                    otpEntity.getUser() != null ? otpEntity.getUser().getUserId() : null,
                    SecurityActionType.OTHER,
                    "USER_OTP",
                    otpEntity.getOtpId(),
                    "OTP verification failed for purpose " + request.purpose(),
                    SecurityActionStatus.FAILED,
                    metadata
            );
            if (maxReached) {
                throw new OtpAttemptLimitExceededException("Maximum OTP verification attempts exceeded");
            }
            throw new InvalidOtpException("Invalid OTP code");
        }

        int consumed = otpRepository.consumeOtpAtomically(otpEntity.getOtpId(), now);
        if (consumed != 1) {
            throw new InvalidOtpException("OTP has already been used or expired");
        }

        Long userId = otpEntity.getUser() != null
                ? otpEntity.getUser().getUserId()
                : userRepository.findByMobileNumber(mobile).map(User::getUserId).orElse(null);

        if (request.purpose() == OtpPurpose.MOBILE_VERIFICATION || request.purpose() == OtpPurpose.REGISTRATION) {
            if (userId != null) {
                userAuthIntegrationService.markMobileVerified(userId);
            }
            return new OtpVerificationResponse(
                    true,
                    request.purpose(),
                    "Mobile number verified successfully",
                    null,
                    null
            );
        }

        if (request.purpose() == OtpPurpose.PASSWORD_RESET) {
            if (userId == null) {
                throw new InvalidOtpException("No eligible account found for password reset");
            }
            AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(userId)
                    .orElseThrow(() -> new InvalidOtpException("Account not found"));
            if (snapshot.accountStatus() == UserStatus.BLOCKED) {
                throw new AccountNotActiveException("Account is blocked");
            }
            String resetToken = jwtTokenService.generatePasswordResetToken(userId, snapshot.mobileNumber());
            return new OtpVerificationResponse(
                    true,
                    request.purpose(),
                    "OTP verified. Use reset token to complete password reset.",
                    resetToken,
                    null
            );
        }

        // Purpose == LOGIN
        if (userId == null) {
            throw new InvalidOtpException("Account not eligible for OTP login");
        }
        AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(userId)
                .orElseThrow(() -> new InvalidOtpException("Account not eligible for OTP login"));

        if (snapshot.accountStatus() == UserStatus.BLOCKED) {
            auditService.recordLoginAttempt(userId, mobile, AuthenticationMethod.OTP, LoginStatus.BLOCKED, "Account blocked", metadata);
            throw new AccountNotActiveException("Account is blocked");
        }
        if (snapshot.accountStatus() == UserStatus.INACTIVE) {
            auditService.recordLoginAttempt(userId, mobile, AuthenticationMethod.OTP, LoginStatus.FAILED, "Account inactive", metadata);
            throw new AccountNotActiveException("Account is inactive");
        }
        if (snapshot.accountStatus() == UserStatus.PENDING_VERIFICATION) {
            userAuthIntegrationService.markMobileVerified(userId);
            snapshot = userAuthIntegrationService.findByUserId(userId).orElse(snapshot);
        }

        auditService.recordLoginAttempt(userId, mobile, AuthenticationMethod.OTP, LoginStatus.SUCCESS, null, metadata);
        TokenResponse tokens = sessionService.createSessionAndIssueTokens(snapshot, metadata);
        AuthenticatedUserResponse userResp = authMapper.toAuthenticatedUserResponse(snapshot, tokens.sessionId());
        return new OtpVerificationResponse(
                true,
                request.purpose(),
                "OTP login successful",
                null,
                new LoginResponse(userResp, tokens)
        );
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 4) {
            return "****";
        }
        return "******" + mobile.substring(mobile.length() - 4);
    }
}
