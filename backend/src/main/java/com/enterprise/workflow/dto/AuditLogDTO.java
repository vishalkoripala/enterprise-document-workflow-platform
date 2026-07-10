package com.enterprise.workflow.dto;

import java.time.LocalDateTime;

public class AuditLogDTO {
    private String action;
    private String details;
    private String performedBy;
    private LocalDateTime createdAt;

    public AuditLogDTO() {}

    public AuditLogDTO(String action, String details, String performedBy, LocalDateTime createdAt) {
        this.action = action;
        this.details = details;
        this.performedBy = performedBy;
        this.createdAt = createdAt;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
