package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.AuditLog;
import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.dynamo.AuditLogDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Repository
@Profile("aws")
public class AwsAuditLogRepositoryImpl implements AuditLogRepository {

    private final DynamoDbTable<AuditLogDynamo> table;
    private final UserRepository userRepository;

    public AwsAuditLogRepositoryImpl(DynamoDbEnhancedClient enhancedClient, UserRepository userRepository) {
        this.table = enhancedClient.table("AuditLogs", TableSchema.fromBean(AuditLogDynamo.class));
        this.userRepository = userRepository;
        try {
            this.table.createTable();
        } catch (Exception e) {}
    }

    private AuditLog mapToAuditLog(AuditLogDynamo dynamo) {
        if (dynamo == null) return null;
        AuditLog log = new AuditLog();
        log.setId(dynamo.getId());
        log.setAction(dynamo.getAction());
        log.setDetails(dynamo.getDetails());
        if (dynamo.getCreatedAt() != null) {
            log.setCreatedAt(LocalDateTime.parse(dynamo.getCreatedAt()));
        }
        if (dynamo.getDocumentId() != null) {
            Document doc = new Document();
            doc.setId(dynamo.getDocumentId());
            log.setDocument(doc);
        }
        if (dynamo.getPerformedByEmail() != null) {
            userRepository.findByEmail(dynamo.getPerformedByEmail()).ifPresent(log::setPerformedBy);
        }
        return log;
    }

    private AuditLogDynamo mapToDynamo(AuditLog log) {
        if (log == null) return null;
        AuditLogDynamo dynamo = new AuditLogDynamo();
        dynamo.setId(log.getId());
        dynamo.setAction(log.getAction());
        dynamo.setDetails(log.getDetails());
        if (log.getCreatedAt() != null) {
            dynamo.setCreatedAt(log.getCreatedAt().toString());
        }
        if (log.getDocument() != null) {
            dynamo.setDocumentId(log.getDocument().getId());
        }
        if (log.getPerformedBy() != null) {
            dynamo.setPerformedByEmail(log.getPerformedBy().getEmail());
        }
        return dynamo;
    }

    @Override
    public List<AuditLog> findByDocumentOrderByCreatedAtDesc(Document document) {
        List<AuditLog> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (document.getId().equals(item.getDocumentId())) {
                    AuditLog log = mapToAuditLog(item);
                    log.setDocument(document); // set back full document
                    list.add(log);
                }
            });
            list.sort((l1, l2) -> l2.getCreatedAt().compareTo(l1.getCreatedAt()));
        } catch (Exception e) {
            System.err.println("Error listing audit logs by document from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<AuditLog> findTop15ByOrderByCreatedAtDesc() {
        List<AuditLog> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> list.add(mapToAuditLog(item)));
            list.sort((l1, l2) -> l2.getCreatedAt().compareTo(l1.getCreatedAt()));
        } catch (Exception e) {
            System.err.println("Error scanning top 15 audit logs from DynamoDB: " + e.getMessage());
        }
        return list.stream().limit(15).collect(Collectors.toList());
    }

    @Override
    public AuditLog save(AuditLog auditLog) {
        if (auditLog.getId() == null) {
            auditLog.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            auditLog.setCreatedAt(LocalDateTime.now());
        }
        AuditLogDynamo dynamo = mapToDynamo(auditLog);
        try {
            table.putItem(dynamo);
        } catch (Exception e) {
            System.err.println("Error saving audit log to DynamoDB: " + e.getMessage());
        }
        return auditLog;
    }
}
