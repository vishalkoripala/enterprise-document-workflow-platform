package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class MetadataDynamo {
    private Long id;
    private Long documentId;
    private String metaKey;
    private String metaValue;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("DocumentId")
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    @DynamoDbAttribute("MetaKey")
    public String getMetaKey() { return metaKey; }
    public void setMetaKey(String metaKey) { this.metaKey = metaKey; }

    @DynamoDbAttribute("MetaValue")
    public String getMetaValue() { return metaValue; }
    public void setMetaValue(String metaValue) { this.metaValue = metaValue; }
}
