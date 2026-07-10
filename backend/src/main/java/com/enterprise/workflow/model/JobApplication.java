package com.enterprise.workflow.model;

import java.time.LocalDateTime;

public class JobApplication {
    private Long id;
    private Long jobId;
    private User candidate;
    private Document resume;
    private JobApplicationStatus status;
    private Double matchScore;
    private Double candidateScore;
    private String aiAnalysisJson;
    
    private String recruiterComments;
    private String hrDecision;
    
    private User assignedRecruiter;

    private String interviewDate;
    private String interviewTime;
    private String interviewLink;
    private String interviewFeedback;
    private User interviewer;
    private String offerDetails;
    private String hrContactNumber;
    private String hrEmail;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    public JobApplication() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public User getCandidate() { return candidate; }
    public void setCandidate(User candidate) { this.candidate = candidate; }

    public Document getResume() { return resume; }
    public void setResume(Document resume) { this.resume = resume; }

    public JobApplicationStatus getStatus() { return status; }
    public void setStatus(JobApplicationStatus status) { this.status = status; }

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

    public User getAssignedRecruiter() { return assignedRecruiter; }
    public void setAssignedRecruiter(User assignedRecruiter) { this.assignedRecruiter = assignedRecruiter; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getInterviewDate() { return interviewDate; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }

    public String getInterviewTime() { return interviewTime; }
    public void setInterviewTime(String interviewTime) { this.interviewTime = interviewTime; }

    public String getInterviewLink() { return interviewLink; }
    public void setInterviewLink(String interviewLink) { this.interviewLink = interviewLink; }

    public String getInterviewFeedback() { return interviewFeedback; }
    public void setInterviewFeedback(String interviewFeedback) { this.interviewFeedback = interviewFeedback; }

    public User getInterviewer() { return interviewer; }
    public void setInterviewer(User interviewer) { this.interviewer = interviewer; }

    public String getOfferDetails() { return offerDetails; }
    public void setOfferDetails(String offerDetails) { this.offerDetails = offerDetails; }

    public String getHrContactNumber() { return hrContactNumber; }
    public void setHrContactNumber(String hrContactNumber) { this.hrContactNumber = hrContactNumber; }

    public String getHrEmail() { return hrEmail; }
    public void setHrEmail(String hrEmail) { this.hrEmail = hrEmail; }
}
