package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.Metadata;
import com.enterprise.workflow.model.dynamo.MetadataDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Repository
@Profile("aws")
public class AwsMetadataRepositoryImpl implements MetadataRepository {

    private final DynamoDbTable<MetadataDynamo> table;

    public AwsMetadataRepositoryImpl(DynamoDbEnhancedClient enhancedClient) {
        this.table = enhancedClient.table("Metadata", TableSchema.fromBean(MetadataDynamo.class));
    }

    private Metadata mapToMetadata(MetadataDynamo dynamo) {
        if (dynamo == null) return null;
        Metadata metadata = new Metadata();
        metadata.setId(dynamo.getId());
        metadata.setMetaKey(dynamo.getMetaKey());
        metadata.setMetaValue(dynamo.getMetaValue());

        if (dynamo.getDocumentId() != null) {
            Document doc = new Document();
            doc.setId(dynamo.getDocumentId());
            metadata.setDocument(doc);
        }
        return metadata;
    }

    private MetadataDynamo mapToDynamo(Metadata metadata) {
        if (metadata == null) return null;
        MetadataDynamo dynamo = new MetadataDynamo();
        dynamo.setId(metadata.getId());
        dynamo.setMetaKey(metadata.getMetaKey());
        dynamo.setMetaValue(metadata.getMetaValue());
        if (metadata.getDocument() != null) {
            dynamo.setDocumentId(metadata.getDocument().getId());
        }
        return dynamo;
    }

    @Override
    public List<Metadata> findByDocument(Document document) {
        List<Metadata> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (document.getId().equals(item.getDocumentId())) {
                    Metadata metadata = mapToMetadata(item);
                    metadata.setDocument(document); // set back the full document
                    list.add(metadata);
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing metadata by document from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Metadata> saveAll(List<Metadata> metadataList) {
        List<Metadata> saved = new ArrayList<>();
        for (Metadata m : metadataList) {
            if (m.getId() == null) {
                m.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            }
            MetadataDynamo dynamo = mapToDynamo(m);
            try {
                table.putItem(dynamo);
                saved.add(m);
            } catch (Exception e) {
                System.err.println("Error saving metadata to DynamoDB: " + e.getMessage());
            }
        }
        return saved;
    }
}
