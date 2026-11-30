package com.goldenlife.backend.modules.auth.dto.request;

import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Email or mobile number is required")
        @Size(max = 150, message = "Identifier cannot exceed 150 characters")
        String identifier,

        @NotBlank(message = "Password is required")
        @Size(min = 1, max = 72, message = "Password cannot exceed 72 characters")
        String password,

        @Size(max = 150, message = "Device name cannot exceed 150 characters")
        String deviceName,

        DeviceType deviceType,

        @Size(max = 100, message = "Operating system cannot exceed 100 characters")
        String operatingSystem,

        @Size(max = 100, message = "Browser name cannot exceed 100 characters")
        String browserName,

        @Size(max = 200, message = "Device identifier cannot exceed 200 characters")
        String deviceIdentifier,

        LoginSource loginSource
) {
}
