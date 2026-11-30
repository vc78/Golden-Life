package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.TicketPriority;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_categories")
public class SupportCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_category_id")
    private Long supportCategoryId;
    @Column(name = "category_name", nullable = false, length = 150)
    private String categoryName;
    @Column(name = "category_code", nullable = false, length = 60)
    private String categoryCode;
    @Column(name = "category_description", length = 1000)
    private String categoryDescription;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private SupportCategory parent;
    @Enumerated(EnumType.STRING)
    @Column(name = "default_priority", nullable = false)
    private TicketPriority defaultPriority = TicketPriority.MEDIUM;
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getSupportCategoryId() {
        return supportCategoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public TicketPriority getDefaultPriority() {
        return defaultPriority;
    }

    public boolean isActive() {
        return active;
    }

    public void setSupportCategoryId(Long id) {
        this.supportCategoryId = id;
    }

    public void setCategoryName(String v) {
        categoryName = v;
    }

    public void setCategoryCode(String v) {
        categoryCode = v;
    }

    public void setDefaultPriority(TicketPriority v) {
        defaultPriority = v;
    }

    public void setActive(boolean v) {
        active = v;
    }
}
