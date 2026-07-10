package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.AuditLog;
import com.enterprise.workflow.model.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"local", "default"})
public class LocalAuditLogRepositoryImpl implements AuditLogRepository {

    private final JpaAuditLogRepository jpaAuditLogRepository;

    public LocalAuditLogRepositoryImpl(JpaAuditLogRepository jpaAuditLogRepository) {
        this.jpaAuditLogRepository = jpaAuditLogRepository;
    }

    @Override
    public List<AuditLog> findByDocumentOrderByCreatedAtDesc(Document document) {
        return jpaAuditLogRepository.findByDocumentOrderByCreatedAtDesc(document);
    }

    @Override
    public List<AuditLog> findTop15ByOrderByCreatedAtDesc() {
        return jpaAuditLogRepository.findTop15ByOrderByCreatedAtDesc();
    }

    @Override
    public AuditLog save(AuditLog auditLog) {
        return jpaAuditLogRepository.save(auditLog);
    }
}
