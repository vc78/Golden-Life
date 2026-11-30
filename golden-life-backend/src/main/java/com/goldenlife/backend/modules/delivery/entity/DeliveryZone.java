package com.goldenlife.backend.modules.delivery.entity;

import com.goldenlife.backend.modules.delivery.enums.DeliveryZoneStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_zones")
public class DeliveryZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_zone_id")
    private Long deliveryZoneId;

    @Column(name = "zone_code", nullable = false, length = 50, unique = true)
    private String zoneCode;

    @Column(name = "zone_name", nullable = false, length = 150)
    private String zoneName;

    @Column(name = "state_name", nullable = false, length = 100)
    private String stateName;

    @Column(name = "city_name", nullable = false, length = 100)
    private String cityName;

    @Column(name = "postal_codes", columnDefinition = "json")
    private String postalCodes;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_zone_status", nullable = false)
    private DeliveryZoneStatus deliveryZoneStatus = DeliveryZoneStatus.ACTIVE;

    @Column(name = "standard_delivery_days", nullable = false)
    private Short standardDeliveryDays = 3;

    @Column(name = "express_delivery_available", nullable = false)
    private boolean expressDeliveryAvailable = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getDeliveryZoneId() {
        return deliveryZoneId;
    }

    public String getZoneCode() {
        return zoneCode;
    }

    public void setZoneCode(String zoneCode) {
        this.zoneCode = zoneCode;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getPostalCodes() {
        return postalCodes;
    }

    public void setPostalCodes(String postalCodes) {
        this.postalCodes = postalCodes;
    }

    public DeliveryZoneStatus getDeliveryZoneStatus() {
        return deliveryZoneStatus;
    }

    public void setDeliveryZoneStatus(DeliveryZoneStatus deliveryZoneStatus) {
        this.deliveryZoneStatus = deliveryZoneStatus;
    }

    public Short getStandardDeliveryDays() {
        return standardDeliveryDays;
    }

    public void setStandardDeliveryDays(Short standardDeliveryDays) {
        this.standardDeliveryDays = standardDeliveryDays;
    }

    public boolean isExpressDeliveryAvailable() {
        return expressDeliveryAvailable;
    }

    public void setExpressDeliveryAvailable(boolean expressDeliveryAvailable) {
        this.expressDeliveryAvailable = expressDeliveryAvailable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
