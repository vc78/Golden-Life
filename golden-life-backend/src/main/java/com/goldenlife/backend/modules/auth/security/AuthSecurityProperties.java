package com.goldenlife.backend.modules.auth.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "goldenlife.auth")
public class AuthSecurityProperties {

    private Jwt jwt = new Jwt();
    private Otp otp = new Otp();
    private Lockout lockout = new Lockout();

    public Jwt getJwt() {
        return jwt;
    }

    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }

    public Otp getOtp() {
        return otp;
    }

    public void setOtp(Otp otp) {
        this.otp = otp;
    }

    public Lockout getLockout() {
        return lockout;
    }

    public void setLockout(Lockout lockout) {
        this.lockout = lockout;
    }

    public static class Jwt {
        private String secret;
        private String issuer = "golden-life-backend";
        private String audience = "golden-life-clients";
        private long accessTokenExpirationSeconds = 900; // 15 minutes
        private long refreshTokenExpirationSeconds = 2592000; // 30 days
        private long passwordResetTokenExpirationSeconds = 600; // 10 minutes
        private long emailVerificationTokenExpirationSeconds = 86400; // 24 hours
        private boolean requireConfiguredSecret = false;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getAudience() {
            return audience;
        }

        public void setAudience(String audience) {
            this.audience = audience;
        }

        public long getAccessTokenExpirationSeconds() {
            return accessTokenExpirationSeconds;
        }

        public void setAccessTokenExpirationSeconds(long accessTokenExpirationSeconds) {
            this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
        }

        public long getRefreshTokenExpirationSeconds() {
            return refreshTokenExpirationSeconds;
        }

        public void setRefreshTokenExpirationSeconds(long refreshTokenExpirationSeconds) {
            this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
        }

        public long getPasswordResetTokenExpirationSeconds() {
            return passwordResetTokenExpirationSeconds;
        }

        public void setPasswordResetTokenExpirationSeconds(long passwordResetTokenExpirationSeconds) {
            this.passwordResetTokenExpirationSeconds = passwordResetTokenExpirationSeconds;
        }

        public long getEmailVerificationTokenExpirationSeconds() {
            return emailVerificationTokenExpirationSeconds;
        }

        public void setEmailVerificationTokenExpirationSeconds(long emailVerificationTokenExpirationSeconds) {
            this.emailVerificationTokenExpirationSeconds = emailVerificationTokenExpirationSeconds;
        }

        public boolean isRequireConfiguredSecret() {
            return requireConfiguredSecret;
        }

        public void setRequireConfiguredSecret(boolean requireConfiguredSecret) {
            this.requireConfiguredSecret = requireConfiguredSecret;
        }
    }

    public static class Otp {
        private long expirationSeconds = 300; // 5 minutes
        private short maxAttempts = 5;
        private long resendCooldownSeconds = 60;
        private int maxRequestsPerWindow = 5;
        private long requestWindowMinutes = 15;

        public long getExpirationSeconds() {
            return expirationSeconds;
        }

        public void setExpirationSeconds(long expirationSeconds) {
            this.expirationSeconds = expirationSeconds;
        }

        public short getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(short maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public long getResendCooldownSeconds() {
            return resendCooldownSeconds;
        }

        public void setResendCooldownSeconds(long resendCooldownSeconds) {
            this.resendCooldownSeconds = resendCooldownSeconds;
        }

        public int getMaxRequestsPerWindow() {
            return maxRequestsPerWindow;
        }

        public void setMaxRequestsPerWindow(int maxRequestsPerWindow) {
            this.maxRequestsPerWindow = maxRequestsPerWindow;
        }

        public long getRequestWindowMinutes() {
            return requestWindowMinutes;
        }

        public void setRequestWindowMinutes(long requestWindowMinutes) {
            this.requestWindowMinutes = requestWindowMinutes;
        }
    }

    public static class Lockout {
        private int maxFailedAttempts = 5;
        private long lockoutWindowMinutes = 15;

        public int getMaxFailedAttempts() {
            return maxFailedAttempts;
        }

        public void setMaxFailedAttempts(int maxFailedAttempts) {
            this.maxFailedAttempts = maxFailedAttempts;
        }

        public long getLockoutWindowMinutes() {
            return lockoutWindowMinutes;
        }

        public void setLockoutWindowMinutes(long lockoutWindowMinutes) {
            this.lockoutWindowMinutes = lockoutWindowMinutes;
        }
    }
}
