package com.goldenlife.backend.modules.auth.security;

import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;

public record AuthRequestMetadata(
        String ipAddress,
        String userAgent,
        String deviceName,
        DeviceType deviceType,
        String operatingSystem,
        String browserName,
        String deviceIdentifier,
        LoginSource loginSource
) {
}
