package com.goldenlife.backend.modules.auth.entity;

import com.goldenlife.backend.modules.auth.enums.SecurityLevel;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_security_settings")
public class UserSecuritySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_security_setting_id")
    private Long userSecuritySettingId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "two_factor_enabled", nullable = false)
    private boolean twoFactorEnabled = false;

    @Column(name = "login_notifications_enabled", nullable = false)
    private boolean loginNotificationsEnabled = true;

    @Column(name = "security_alerts_enabled", nullable = false)
    private boolean securityAlertsEnabled = true;

    @Column(name = "trusted_device_enabled", nullable = false)
    private boolean trustedDeviceEnabled = false;

    @Column(name = "password_change_required", nullable = false)
    private boolean passwordChangeRequired = false;

    @Column(name = "last_password_changed_at")
    private LocalDateTime lastPasswordChangedAt;

    @Column(name = "last_security_review_at")
    private LocalDateTime lastSecurityReviewAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_security_level", nullable = false)
    private SecurityLevel accountSecurityLevel = SecurityLevel.STANDARD;

    @Column(name = "settings_updated_at", insertable = false, updatable = false)
    private LocalDateTime settingsUpdatedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public UserSecuritySetting() {
    }

    public UserSecuritySetting(User user) {
        this.user = user;
    }

    public Long getUserSecuritySettingId() {
        return userSecuritySettingId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public void setTwoFactorEnabled(boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public boolean isLoginNotificationsEnabled() {
        return loginNotificationsEnabled;
    }

    public void setLoginNotificationsEnabled(boolean loginNotificationsEnabled) {
        this.loginNotificationsEnabled = loginNotificationsEnabled;
    }

    public boolean isSecurityAlertsEnabled() {
        return securityAlertsEnabled;
    }

    public void setSecurityAlertsEnabled(boolean securityAlertsEnabled) {
        this.securityAlertsEnabled = securityAlertsEnabled;
    }

    public boolean isTrustedDeviceEnabled() {
        return trustedDeviceEnabled;
    }

    public void setTrustedDeviceEnabled(boolean trustedDeviceEnabled) {
        this.trustedDeviceEnabled = trustedDeviceEnabled;
    }

    public boolean isPasswordChangeRequired() {
        return passwordChangeRequired;
    }

    public void setPasswordChangeRequired(boolean passwordChangeRequired) {
        this.passwordChangeRequired = passwordChangeRequired;
    }

    public LocalDateTime getLastPasswordChangedAt() {
        return lastPasswordChangedAt;
    }

    public void setLastPasswordChangedAt(LocalDateTime lastPasswordChangedAt) {
        this.lastPasswordChangedAt = lastPasswordChangedAt;
    }

    public LocalDateTime getLastSecurityReviewAt() {
        return lastSecurityReviewAt;
    }

    public void setLastSecurityReviewAt(LocalDateTime lastSecurityReviewAt) {
        this.lastSecurityReviewAt = lastSecurityReviewAt;
    }

    public SecurityLevel getAccountSecurityLevel() {
        return accountSecurityLevel;
    }

    public void setAccountSecurityLevel(SecurityLevel accountSecurityLevel) {
        this.accountSecurityLevel = accountSecurityLevel;
    }

    public LocalDateTime getSettingsUpdatedAt() {
        return settingsUpdatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
