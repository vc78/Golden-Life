package com.goldenlife.backend.modules.auth.entity;

import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_devices", uniqueConstraints = {
        @UniqueConstraint(name = "uq_user_device_identifier", columnNames = {"user_id", "device_identifier_hash"})
})
public class UserDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_device_id")
    private Long userDeviceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "device_identifier_hash", nullable = false, length = 128)
    private String deviceIdentifierHash;

    @Column(name = "device_name", length = 150)
    private String deviceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false)
    private DeviceType deviceType = DeviceType.OTHER;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Column(name = "browser_name", length = 100)
    private String browserName;

    @Column(name = "device_token_hash", length = 128)
    private String deviceTokenHash;

    @Column(name = "is_trusted", nullable = false)
    private boolean trusted = false;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "first_registered_at", nullable = false)
    private LocalDateTime firstRegisteredAt;

    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;

    @Column(name = "trusted_at")
    private LocalDateTime trustedAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public UserDevice() {
    }

    public Long getUserDeviceId() {
        return userDeviceId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getDeviceIdentifierHash() {
        return deviceIdentifierHash;
    }

    public void setDeviceIdentifierHash(String deviceIdentifierHash) {
        this.deviceIdentifierHash = deviceIdentifierHash;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getDeviceTokenHash() {
        return deviceTokenHash;
    }

    public void setDeviceTokenHash(String deviceTokenHash) {
        this.deviceTokenHash = deviceTokenHash;
    }

    public boolean isTrusted() {
        return trusted;
    }

    public void setTrusted(boolean trusted) {
        this.trusted = trusted;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getFirstRegisteredAt() {
        return firstRegisteredAt;
    }

    public void setFirstRegisteredAt(LocalDateTime firstRegisteredAt) {
        this.firstRegisteredAt = firstRegisteredAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }

    public LocalDateTime getTrustedAt() {
        return trustedAt;
    }

    public void setTrustedAt(LocalDateTime trustedAt) {
        this.trustedAt = trustedAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
