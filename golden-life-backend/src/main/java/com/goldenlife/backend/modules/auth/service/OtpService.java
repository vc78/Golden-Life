package com.goldenlife.backend.modules.auth.service;

import com.goldenlife.backend.modules.auth.dto.request.OtpSendRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpVerifyRequest;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;

public interface OtpService {

    OtpChallengeResponse sendOtp(OtpSendRequest request, AuthRequestMetadata metadata);

    OtpVerificationResponse verifyOtp(OtpVerifyRequest request, AuthRequestMetadata metadata);
}
