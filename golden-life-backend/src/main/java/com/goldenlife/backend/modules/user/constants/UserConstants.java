package com.goldenlife.backend.modules.user.constants;

public final class UserConstants {

    private UserConstants() {
    }

    public static final String DEFAULT_CUSTOMER_ROLE = "CUSTOMER";
    public static final String DEFAULT_LANGUAGE = "English";
    public static final String DEFAULT_COUNTRY = "India";
    public static final int MAX_ADDRESSES_PER_CUSTOMER = 20;

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_CUSTOMER_SUPPORT = "CUSTOMER_SUPPORT";
    public static final String ROLE_AUDITOR = "AUDITOR";

    public static final String PERMISSION_USER_VIEW = "USER_VIEW";
    public static final String PERMISSION_USER_UPDATE = "USER_UPDATE";
    public static final String PERMISSION_USER_BLOCK = "USER_BLOCK";

    public static final String ACTIVITY_USER_REGISTERED = "USER_REGISTERED";
    public static final String ACTIVITY_PROFILE_UPDATED = "PROFILE_UPDATED";
    public static final String ACTIVITY_ADDRESS_ADDED = "ADDRESS_ADDED";
    public static final String ACTIVITY_ADDRESS_UPDATED = "ADDRESS_UPDATED";
    public static final String ACTIVITY_ADDRESS_DELETED = "ADDRESS_DELETED";
    public static final String ACTIVITY_DEFAULT_ADDRESS_CHANGED = "DEFAULT_ADDRESS_CHANGED";
    public static final String ACTIVITY_ACCOUNT_STATUS_CHANGED = "ACCOUNT_STATUS_CHANGED";
    public static final String ACTIVITY_ACCOUNT_DEACTIVATED = "ACCOUNT_DEACTIVATED";
    public static final String ACTIVITY_CONSENT_RECORDED = "CONSENT_RECORDED";
    public static final String ACTIVITY_CONSENT_WITHDRAWN = "CONSENT_WITHDRAWN";
}
