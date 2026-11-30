package com.goldenlife.backend.modules.security.constants;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_AUDITOR = "AUDITOR";

    public static final String PERMISSION_USER_VIEW = "USER_VIEW";
    public static final String PERMISSION_USER_UPDATE = "USER_UPDATE";
    public static final String PERMISSION_USER_BLOCK = "USER_BLOCK";

    public static final long PERMISSION_CACHE_TTL_SECONDS = 60L;
    public static final int MAX_PAGE_SIZE = 100;
}
