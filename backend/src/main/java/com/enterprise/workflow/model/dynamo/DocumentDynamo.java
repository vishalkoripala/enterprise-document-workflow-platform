package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class DocumentDynamo {
    private Long id;
    private String title;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String status;
    private String extractedText;
    private String aiSummary;
    private String aiAnalysisJson;
    private String uploadedByEmail;
    private String assignedReviewerEmail;
    private String createdAt;
    private String updatedAt;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("Title")
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @DynamoDbAttribute("FilePath")
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    @DynamoDbAttribute("FileType")
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    @DynamoDbAttribute("FileSize")
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    @DynamoDbAttribute("Status")
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @DynamoDbAttribute("ExtractedText")
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }

    @DynamoDbAttribute("AiSummary")
    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

    @DynamoDbAttribute("AiAnalysisJson")
    public String getAiAnalysisJson() { return aiAnalysisJson; }
    public void setAiAnalysisJson(String aiAnalysisJson) { this.aiAnalysisJson = aiAnalysisJson; }

    @DynamoDbAttribute("UploadedByEmail")
    public String getUploadedByEmail() { return uploadedByEmail; }
    public void setUploadedByEmail(String uploadedByEmail) { this.uploadedByEmail = uploadedByEmail; }

    @DynamoDbAttribute("AssignedReviewerEmail")
    public String getAssignedReviewerEmail() { return assignedReviewerEmail; }
    public void setAssignedReviewerEmail(String assignedReviewerEmail) { this.assignedReviewerEmail = assignedReviewerEmail; }

    @DynamoDbAttribute("CreatedAt")
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @DynamoDbAttribute("UpdatedAt")
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
