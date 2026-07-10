package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class AuditLogDynamo {
    private Long id;
    private Long documentId;
    private String action;
    private String details;
    private String performedByEmail;
    private String createdAt;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("DocumentId")
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    @DynamoDbAttribute("Action")
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    @DynamoDbAttribute("Details")
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    @DynamoDbAttribute("PerformedByEmail")
    public String getPerformedByEmail() { return performedByEmail; }
    public void setPerformedByEmail(String performedByEmail) { this.performedByEmail = performedByEmail; }

    @DynamoDbAttribute("CreatedAt")
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
