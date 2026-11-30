package com.goldenlife.backend.modules.auth.enums;

public enum SecurityActionType {
    LOGIN,
    LOGOUT,
    ACCESS_DENIED,
    ROLE_CHANGED,
    PERMISSION_CHANGED,
    POLICY_CREATED,
    POLICY_UPDATED,
    POLICY_DELETED,
    ACCOUNT_SUSPENDED,
    SECURITY_CONFIGURATION_CHANGED,
    OTHER
}
