package com.goldenlife.backend.modules.auth.dto.request;

public record LogoutRequest(
        String refreshToken
) {
}
