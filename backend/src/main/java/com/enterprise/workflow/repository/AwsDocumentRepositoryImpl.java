package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.DocumentStatus;
import com.enterprise.workflow.model.dynamo.DocumentDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Repository
@Profile("aws")
public class AwsDocumentRepositoryImpl implements DocumentRepository {

    private final DynamoDbTable<DocumentDynamo> table;
    private final UserRepository userRepository;

    public AwsDocumentRepositoryImpl(DynamoDbEnhancedClient enhancedClient, UserRepository userRepository) {
        this.table = enhancedClient.table("Documents", TableSchema.fromBean(DocumentDynamo.class));
        this.userRepository = userRepository;
        try {
            this.table.createTable();
        } catch (Exception e) {
            // Table already exists or cannot be created
        }
    }

    private Document mapToDocument(DocumentDynamo dynamo) {
        if (dynamo == null) return null;
        Document doc = new Document();
        doc.setId(dynamo.getId());
        doc.setTitle(dynamo.getTitle());
        doc.setFilePath(dynamo.getFilePath());
        doc.setFileType(dynamo.getFileType());
        doc.setFileSize(dynamo.getFileSize());
        doc.setStatus(DocumentStatus.valueOf(dynamo.getStatus()));
        doc.setExtractedText(dynamo.getExtractedText());
        doc.setAiSummary(dynamo.getAiSummary());
        doc.setAiAnalysisJson(dynamo.getAiAnalysisJson());
        if (dynamo.getCreatedAt() != null) {
            doc.setCreatedAt(LocalDateTime.parse(dynamo.getCreatedAt()));
        }
        if (dynamo.getUpdatedAt() != null) {
            doc.setUpdatedAt(LocalDateTime.parse(dynamo.getUpdatedAt()));
        }
        if (dynamo.getUploadedByEmail() != null) {
            userRepository.findByEmail(dynamo.getUploadedByEmail()).ifPresent(doc::setUploadedBy);
        }
        if (dynamo.getAssignedReviewerEmail() != null) {
            userRepository.findByEmail(dynamo.getAssignedReviewerEmail()).ifPresent(doc::setAssignedReviewer);
        }
        return doc;
    }

    private DocumentDynamo mapToDynamo(Document doc) {
        if (doc == null) return null;
        DocumentDynamo dynamo = new DocumentDynamo();
        dynamo.setId(doc.getId());
        dynamo.setTitle(doc.getTitle());
        dynamo.setFilePath(doc.getFilePath());
        dynamo.setFileType(doc.getFileType());
        dynamo.setFileSize(doc.getFileSize());
        dynamo.setStatus(doc.getStatus().name());
        dynamo.setExtractedText(doc.getExtractedText());
        dynamo.setAiSummary(doc.getAiSummary());
        dynamo.setAiAnalysisJson(doc.getAiAnalysisJson());
        if (doc.getCreatedAt() != null) {
            dynamo.setCreatedAt(doc.getCreatedAt().toString());
        }
        if (doc.getUpdatedAt() != null) {
            dynamo.setUpdatedAt(doc.getUpdatedAt().toString());
        }
        if (doc.getUploadedBy() != null) {
            dynamo.setUploadedByEmail(doc.getUploadedBy().getEmail());
        }
        if (doc.getAssignedReviewer() != null) {
            dynamo.setAssignedReviewerEmail(doc.getAssignedReviewer().getEmail());
        }
        return dynamo;
    }

    @Override
    public List<Document> findByUploadedBy(User user) {
        List<Document> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (user.getEmail().equals(item.getUploadedByEmail())) {
                    list.add(mapToDocument(item));
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing documents by uploaded user from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Document> findByAssignedReviewer(User reviewer) {
        List<Document> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (reviewer.getEmail().equals(item.getAssignedReviewerEmail())) {
                    list.add(mapToDocument(item));
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing documents by reviewer from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Document> findByStatus(DocumentStatus status) {
        List<Document> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (status.name().equals(item.getStatus())) {
                    list.add(mapToDocument(item));
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing documents by status from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Document> findAll() {
        List<Document> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> list.add(mapToDocument(item)));
        } catch (Exception e) {
            System.err.println("Error scanning all documents from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    // @Override
    // public Optional<Document> findById(Long id) {
    //     try {
    //         DocumentDynamo dynamo = table.getItem(Key.builder().partitionValue(id).build());
    //         return Optional.ofNullable(mapToDocument(dynamo));
    //     } catch (Exception e) {
    //         System.err.println("Error finding document by id from DynamoDB: " + e.getMessage());
    //         return Optional.empty();
    //     }
    // }
    @Override
public Optional<Document> findById(Long id) {

    try {

        System.out.println("Searching ID = " + id);

        System.out.println("========= SCANNING TABLE =========");

        table.scan().items().forEach(item -> {
            System.out.println(
                    "ID = " + item.getId() +
                    " | TITLE = " + item.getTitle()
            );
        });

        System.out.println("========= GET ITEM =========");

        DocumentDynamo dynamo =
                table.getItem(Key.builder()
                        .partitionValue(id)
                        .build());

        System.out.println("Result = " + dynamo);

        return Optional.ofNullable(mapToDocument(dynamo));

    } catch (Exception e) {
        e.printStackTrace();   // Print the full exception
        return Optional.empty();
    }
}

    @Override
    public Document save(Document document) {
        if (document.getId() == null) {
            document.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            document.setCreatedAt(LocalDateTime.now());
        }
        document.setUpdatedAt(LocalDateTime.now());
        DocumentDynamo dynamo = mapToDynamo(document);
        try {
            System.out.println("BEFORE SAVE ID = " + document.getId());
            table.putItem(dynamo);
            System.out.println("SAVING ID = " + dynamo.getId());

        } catch (Exception e) {
            System.err.println("Error saving document to DynamoDB: " + e.getMessage());
        }
        System.out.println("AFTER SAVE ID = " + document.getId());
        return document;
    }
}
