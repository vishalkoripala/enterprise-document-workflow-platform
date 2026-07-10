package com.enterprise.workflow.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class WorkflowTaskResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;
    
    private String type;
    private String status;
    private String assignedToName;
    
    private JobApplicationResponse jobApplication;
    
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedToName() { return assignedToName; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    public JobApplicationResponse getJobApplication() { return jobApplication; }
    public void setJobApplication(JobApplicationResponse jobApplication) { this.jobApplication = jobApplication; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
