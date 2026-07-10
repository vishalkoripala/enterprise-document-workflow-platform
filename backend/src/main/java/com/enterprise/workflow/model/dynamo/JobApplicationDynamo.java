package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;

@DynamoDbBean
public class JobApplicationDynamo {
    private Long id;
    private Long jobId;
    private String candidateEmail;
    private Long resumeDocumentId;
    private String status;
    private Double matchScore;
    private Double candidateScore;
    private String aiAnalysisJson;
    
    private String recruiterComments;
    private String hrDecision;
    private String assignedRecruiterEmail;
    
    private String interviewDate;
    private String interviewTime;
    private String interviewLink;
    private String interviewFeedback;
    private String interviewerEmail;
    private String offerDetails;
    private String hrContactNumber;
    private String hrEmail;
    
    private String appliedAt;
    private String updatedAt;

    public JobApplicationDynamo() {}

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getCandidateEmail() { return candidateEmail; }
    public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }

    public Long getResumeDocumentId() { return resumeDocumentId; }
    public void setResumeDocumentId(Long resumeDocumentId) { this.resumeDocumentId = resumeDocumentId; }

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

    public String getAssignedRecruiterEmail() { return assignedRecruiterEmail; }
    public void setAssignedRecruiterEmail(String assignedRecruiterEmail) { this.assignedRecruiterEmail = assignedRecruiterEmail; }

    public String getAppliedAt() { return appliedAt; }
    public void setAppliedAt(String appliedAt) { this.appliedAt = appliedAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getInterviewDate() { return interviewDate; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }

    public String getInterviewTime() { return interviewTime; }
    public void setInterviewTime(String interviewTime) { this.interviewTime = interviewTime; }

    public String getInterviewLink() { return interviewLink; }
    public void setInterviewLink(String interviewLink) { this.interviewLink = interviewLink; }

    public String getInterviewFeedback() { return interviewFeedback; }
    public void setInterviewFeedback(String interviewFeedback) { this.interviewFeedback = interviewFeedback; }

    public String getInterviewerEmail() { return interviewerEmail; }
    public void setInterviewerEmail(String interviewerEmail) { this.interviewerEmail = interviewerEmail; }

    public String getOfferDetails() { return offerDetails; }
    public void setOfferDetails(String offerDetails) { this.offerDetails = offerDetails; }

    public String getHrContactNumber() { return hrContactNumber; }
    public void setHrContactNumber(String hrContactNumber) { this.hrContactNumber = hrContactNumber; }

    public String getHrEmail() { return hrEmail; }
    public void setHrEmail(String hrEmail) { this.hrEmail = hrEmail; }
}
