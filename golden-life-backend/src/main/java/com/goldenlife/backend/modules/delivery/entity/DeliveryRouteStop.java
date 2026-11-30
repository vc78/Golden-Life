package com.goldenlife.backend.modules.delivery.entity;

import com.goldenlife.backend.modules.delivery.enums.RouteStopStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_route_stops")
public class DeliveryRouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_route_stop_id")
    private Long deliveryRouteStopId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_route_id", nullable = false)
    private DeliveryRoute deliveryRoute;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_assignment_id", nullable = false)
    private DeliveryAssignment deliveryAssignment;

    @Column(name = "stop_sequence", nullable = false)
    private Short stopSequence;

    @Enumerated(EnumType.STRING)
    @Column(name = "stop_status", nullable = false)
    private RouteStopStatus stopStatus = RouteStopStatus.PENDING;

    @Column(name = "planned_arrival_at")
    private LocalDateTime plannedArrivalAt;

    @Column(name = "actual_arrival_at")
    private LocalDateTime actualArrivalAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "stop_notes", length = 1000)
    private String stopNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getDeliveryRouteStopId() {
        return deliveryRouteStopId;
    }

    public DeliveryRoute getDeliveryRoute() {
        return deliveryRoute;
    }

    public void setDeliveryRoute(DeliveryRoute deliveryRoute) {
        this.deliveryRoute = deliveryRoute;
    }

    public DeliveryAssignment getDeliveryAssignment() {
        return deliveryAssignment;
    }

    public void setDeliveryAssignment(DeliveryAssignment deliveryAssignment) {
        this.deliveryAssignment = deliveryAssignment;
    }

    public Short getStopSequence() {
        return stopSequence;
    }

    public void setStopSequence(Short stopSequence) {
        this.stopSequence = stopSequence;
    }

    public RouteStopStatus getStopStatus() {
        return stopStatus;
    }

    public void setStopStatus(RouteStopStatus stopStatus) {
        this.stopStatus = stopStatus;
    }

    public LocalDateTime getPlannedArrivalAt() {
        return plannedArrivalAt;
    }

    public void setPlannedArrivalAt(LocalDateTime plannedArrivalAt) {
        this.plannedArrivalAt = plannedArrivalAt;
    }

    public LocalDateTime getActualArrivalAt() {
        return actualArrivalAt;
    }

    public void setActualArrivalAt(LocalDateTime actualArrivalAt) {
        this.actualArrivalAt = actualArrivalAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getStopNotes() {
        return stopNotes;
    }

    public void setStopNotes(String stopNotes) {
        this.stopNotes = stopNotes;
    }
}
