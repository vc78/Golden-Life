package com.goldenlife.backend.modules.auth.dto.request;

import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import jakarta.validation.constraints.NotBlank;

public record GoogleLoginRequest(
        @NotBlank(message = "Google ID token is required")
        String idToken,
        String deviceName,
        DeviceType deviceType,
        String operatingSystem,
        String browserName,
        String deviceIdentifier,
        LoginSource loginSource
) {
}
