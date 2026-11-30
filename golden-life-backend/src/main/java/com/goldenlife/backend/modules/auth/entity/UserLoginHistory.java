package com.goldenlife.backend.modules.auth.entity;

import com.goldenlife.backend.modules.auth.enums.AuthenticationMethod;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import com.goldenlife.backend.modules.auth.enums.LoginStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_login_history")
public class UserLoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "login_history_id")
    private Long loginHistoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "login_identifier_hash", length = 128)
    private String loginIdentifierHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "authentication_method", nullable = false)
    private AuthenticationMethod authenticationMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_source", nullable = false)
    private LoginSource loginSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_status", nullable = false)
    private LoginStatus loginStatus;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "ip_address_hash", length = 128)
    private String ipAddressHash;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "browser_name", length = 100)
    private String browserName;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "login_at", nullable = false)
    private LocalDateTime loginAt;

    @Column(name = "logout_at")
    private LocalDateTime logoutAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public UserLoginHistory() {
    }

    public Long getLoginHistoryId() {
        return loginHistoryId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getLoginIdentifierHash() {
        return loginIdentifierHash;
    }

    public void setLoginIdentifierHash(String loginIdentifierHash) {
        this.loginIdentifierHash = loginIdentifierHash;
    }

    public AuthenticationMethod getAuthenticationMethod() {
        return authenticationMethod;
    }

    public void setAuthenticationMethod(AuthenticationMethod authenticationMethod) {
        this.authenticationMethod = authenticationMethod;
    }

    public LoginSource getLoginSource() {
        return loginSource;
    }

    public void setLoginSource(LoginSource loginSource) {
        this.loginSource = loginSource;
    }

    public LoginStatus getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(LoginStatus loginStatus) {
        this.loginStatus = loginStatus;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getIpAddressHash() {
        return ipAddressHash;
    }

    public void setIpAddressHash(String ipAddressHash) {
        this.ipAddressHash = ipAddressHash;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getLoginAt() {
        return loginAt;
    }

    public void setLoginAt(LocalDateTime loginAt) {
        this.loginAt = loginAt;
    }

    public LocalDateTime getLogoutAt() {
        return logoutAt;
    }

    public void setLogoutAt(LocalDateTime logoutAt) {
        this.logoutAt = logoutAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
