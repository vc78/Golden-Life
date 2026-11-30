package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.support.enums.*;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_ticket_id")
    private Long supportTicketId;
    @Column(name = "ticket_number", nullable = false, length = 60)
    private String ticketNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_category_id", nullable = false)
    private SupportCategory category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderEntity order;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membership_id")
    private CustomerMembership membership;
    @Column(name = "ticket_subject", nullable = false, length = 255)
    private String subject;
    @Column(name = "ticket_description", nullable = false, columnDefinition = "text")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_status", nullable = false)
    private TicketStatus status = TicketStatus.OPEN;
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_priority", nullable = false)
    private TicketPriority priority = TicketPriority.MEDIUM;
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private TicketSource source = TicketSource.WEBSITE;
    @Column(name = "customer_email", length = 255)
    private String customerEmail;
    @Column(name = "customer_phone", length = 20)
    private String customerPhone;
    @Column(name = "first_response_at")
    private LocalDateTime firstResponseAt;
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    @Column(name = "closed_at")
    private LocalDateTime closedAt;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    @Version
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime version;

    public Long getSupportTicketId() {
        return supportTicketId;
    }

    public void setSupportTicketId(Long v) {
        supportTicketId = v;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String v) {
        ticketNumber = v;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public SupportCategory getCategory() {
        return category;
    }

    public void setCategory(SupportCategory v) {
        category = v;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public void setOrder(OrderEntity v) {
        order = v;
    }

    public CustomerMembership getMembership() {
        return membership;
    }

    public void setMembership(CustomerMembership v) {
        membership = v;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String v) {
        subject = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus v) {
        status = v;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority v) {
        priority = v;
    }

    public TicketSource getSource() {
        return source;
    }

    public void setSource(TicketSource v) {
        source = v;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String v) {
        customerEmail = v;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String v) {
        customerPhone = v;
    }

    public LocalDateTime getFirstResponseAt() {
        return firstResponseAt;
    }

    public void setFirstResponseAt(LocalDateTime v) {
        firstResponseAt = v;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime v) {
        resolvedAt = v;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime v) {
        closedAt = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
