package com.goldenlife.backend.modules.auth.dto.response;

public record LoginResponse(
        AuthenticatedUserResponse user,
        TokenResponse tokens
) {
}
