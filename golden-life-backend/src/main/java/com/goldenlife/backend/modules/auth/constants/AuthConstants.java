package com.goldenlife.backend.modules.auth.constants;

public final class AuthConstants {

    private AuthConstants() {
    }

    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String CLAIM_TOKEN_USE = "token_use";
    public static final String CLAIM_SESSION_ID = "sid";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_PERMISSIONS = "permissions";
    public static final String CLAIM_EMAIL = "email";

    public static final String TOKEN_USE_ACCESS = "ACCESS";
    public static final String TOKEN_USE_PASSWORD_RESET = "PASSWORD_RESET";
    public static final String TOKEN_USE_EMAIL_VERIFICATION = "EMAIL_VERIFICATION";

    public static final int OTP_LENGTH = 6;
    public static final int MIN_HMAC_KEY_BYTES = 32;
}
