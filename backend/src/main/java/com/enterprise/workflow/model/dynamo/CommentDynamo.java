package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class CommentDynamo {
    private Long id;
    private Long documentId;
    private String email;
    private String comment;
    private String statusAtComment;
    private String createdAt;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("DocumentId")
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    @DynamoDbAttribute("Email")
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @DynamoDbAttribute("Comment")
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    @DynamoDbAttribute("StatusAtComment")
    public String getStatusAtComment() { return statusAtComment; }
    public void setStatusAtComment(String statusAtComment) { this.statusAtComment = statusAtComment; }

    @DynamoDbAttribute("CreatedAt")
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
