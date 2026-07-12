package com.enterprise.workflow.dto;

import java.time.LocalDateTime;

public class JobApplicationResponse {
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
    private Long id;
    
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
    private Long jobId;
    
    private String jobTitle;
    private String candidateName;
    private DocumentResponse resume;
    private String status;
    private Double matchScore;
    private Double candidateScore;
    private String aiAnalysisJson;
    
    private String recruiterComments;
    private String hrDecision;
    private String assignedRecruiterUsername;

    private String interviewDate;
    private String interviewTime;
    private String interviewLink;
    private String interviewFeedback;
    private String interviewerUsername;
    private String offerDetails;
    private String hrContactNumber;
    private String hrEmail;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    private String jobHrContactNumber;
    private String jobHrEmail;
    private String jobInterviewTime;

    public JobApplicationResponse() {}

    public String getJobHrContactNumber() { return jobHrContactNumber; }
    public void setJobHrContactNumber(String jobHrContactNumber) { this.jobHrContactNumber = jobHrContactNumber; }

    public String getJobHrEmail() { return jobHrEmail; }
    public void setJobHrEmail(String jobHrEmail) { this.jobHrEmail = jobHrEmail; }

    public String getJobInterviewTime() { return jobInterviewTime; }
    public void setJobInterviewTime(String jobInterviewTime) { this.jobInterviewTime = jobInterviewTime; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public DocumentResponse getResume() { return resume; }
    public void setResume(DocumentResponse resume) { this.resume = resume; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }

    public Double getCandidateScore() { return candidateScore; }
    public void setCandidateScore(Double candidateScore) { this.candidateScore = candidateScore; }

    public String getAiAnalysisJson() { return aiAnalysisJson; }
    public void setAiAnalysisJson(String aiAnalysisJson) { this.aiAnalysisJson = aiAnalysisJson; }

    public String getRecruiterComments() { return recruiterComments; }
    public void setRecruiterComments(String recruiterComments) { this.recruiterComments = recruiterComments; }

    public String getHrDecision() { return hrDecision; }
    public void setHrDecision(String hrDecision) { this.hrDecision = hrDecision; }

    public String getAssignedRecruiterUsername() { return assignedRecruiterUsername; }
    public void setAssignedRecruiterUsername(String assignedRecruiterUsername) { this.assignedRecruiterUsername = assignedRecruiterUsername; }

    public String getInterviewDate() { return interviewDate; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }

    public String getInterviewTime() { return interviewTime; }
    public void setInterviewTime(String interviewTime) { this.interviewTime = interviewTime; }

    public String getInterviewLink() { return interviewLink; }
    public void setInterviewLink(String interviewLink) { this.interviewLink = interviewLink; }

    public String getInterviewFeedback() { return interviewFeedback; }
    public void setInterviewFeedback(String interviewFeedback) { this.interviewFeedback = interviewFeedback; }

    public String getInterviewerUsername() { return interviewerUsername; }
    public void setInterviewerUsername(String interviewerUsername) { this.interviewerUsername = interviewerUsername; }

    public String getOfferDetails() { return offerDetails; }
    public void setOfferDetails(String offerDetails) { this.offerDetails = offerDetails; }

    public String getHrContactNumber() { return hrContactNumber; }
    public void setHrContactNumber(String hrContactNumber) { this.hrContactNumber = hrContactNumber; }

    public String getHrEmail() { return hrEmail; }
    public void setHrEmail(String hrEmail) { this.hrEmail = hrEmail; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
