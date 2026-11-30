package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_satisfaction_surveys")
public class SupportSatisfactionSurvey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_survey_id")
    private Long supportSurveyId;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false, unique = true)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "overall_rating", nullable = false)
    private Byte overallRating;
    @Column(name = "agent_satisfaction_rating")
    private Byte agentSatisfactionRating;
    @Column(name = "resolution_satisfaction_rating")
    private Byte resolutionSatisfactionRating;
    @Column(name = "response_time_rating")
    private Byte responseTimeRating;
    @Column(name = "customer_feedback", columnDefinition = "text")
    private String customerFeedback;
    @Column(name = "would_recommend")
    private Boolean wouldRecommend;
    @Column(name = "survey_status", nullable = false)
    private String surveyStatus = "SUBMITTED";
    @Column(name = "submitted_at", insertable = false, updatable = false)
    private LocalDateTime submittedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public Byte getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Byte v) {
        overallRating = v;
    }

    public Byte getAgentSatisfactionRating() {
        return agentSatisfactionRating;
    }

    public void setAgentSatisfactionRating(Byte v) {
        agentSatisfactionRating = v;
    }

    public Byte getResolutionSatisfactionRating() {
        return resolutionSatisfactionRating;
    }

    public void setResolutionSatisfactionRating(Byte v) {
        resolutionSatisfactionRating = v;
    }

    public Byte getResponseTimeRating() {
        return responseTimeRating;
    }

    public void setResponseTimeRating(Byte v) {
        responseTimeRating = v;
    }

    public String getCustomerFeedback() {
        return customerFeedback;
    }

    public void setCustomerFeedback(String v) {
        customerFeedback = v;
    }

    public Boolean getWouldRecommend() {
        return wouldRecommend;
    }

    public void setWouldRecommend(Boolean v) {
        wouldRecommend = v;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Long getSupportSurveyId() {
        return supportSurveyId;
    }
}
