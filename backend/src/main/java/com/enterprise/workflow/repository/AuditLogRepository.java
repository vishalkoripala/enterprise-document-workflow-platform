package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.AuditLog;
import com.enterprise.workflow.model.Document;
import java.util.List;

public interface AuditLogRepository {
    List<AuditLog> findByDocumentOrderByCreatedAtDesc(Document document);
    List<AuditLog> findTop15ByOrderByCreatedAtDesc();
    AuditLog save(AuditLog auditLog);
}
