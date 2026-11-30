package com.goldenlife.backend.modules.auth.service;

import com.goldenlife.backend.modules.auth.dto.request.ForgotPasswordRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordChangeRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordResetRequest;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;

public interface PasswordManagementService {

    void changePassword(Long userId, PasswordChangeRequest request, AuthRequestMetadata metadata);

    OtpChallengeResponse forgotPassword(ForgotPasswordRequest request, AuthRequestMetadata metadata);

    void resetPassword(PasswordResetRequest request, AuthRequestMetadata metadata);
}
