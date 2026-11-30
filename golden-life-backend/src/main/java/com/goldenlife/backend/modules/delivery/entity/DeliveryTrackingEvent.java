package com.goldenlife.backend.modules.delivery.entity;

import com.goldenlife.backend.modules.delivery.enums.TrackingEventSource;
import com.goldenlife.backend.modules.delivery.enums.TrackingEventType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_tracking_events")
public class DeliveryTrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_event_id")
    private Long trackingEventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_assignment_id", nullable = false)
    private DeliveryAssignment deliveryAssignment;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private TrackingEventType eventType;

    @Column(name = "event_description", length = 1000)
    private String eventDescription;

    @Column(name = "location_description", length = 500)
    private String locationDescription;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_source", nullable = false)
    private TrackingEventSource eventSource = TrackingEventSource.SYSTEM;

    @Column(name = "external_event_reference", length = 150)
    private String externalEventReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getTrackingEventId() { return trackingEventId; }
    public DeliveryAssignment getDeliveryAssignment() { return deliveryAssignment; }
    public void setDeliveryAssignment(DeliveryAssignment deliveryAssignment) { this.deliveryAssignment = deliveryAssignment; }
    public TrackingEventType getEventType() { return eventType; }
    public void setEventType(TrackingEventType eventType) { this.eventType = eventType; }
    public String getEventDescription() { return eventDescription; }
    public void setEventDescription(String eventDescription) { this.eventDescription = eventDescription; }
    public String getLocationDescription() { return locationDescription; }
    public void setLocationDescription(String locationDescription) { this.locationDescription = locationDescription; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public TrackingEventSource getEventSource() { return eventSource; }
    public void setEventSource(TrackingEventSource eventSource) { this.eventSource = eventSource; }
    public String getExternalEventReference() { return externalEventReference; }
    public void setExternalEventReference(String externalEventReference) { this.externalEventReference = externalEventReference; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
