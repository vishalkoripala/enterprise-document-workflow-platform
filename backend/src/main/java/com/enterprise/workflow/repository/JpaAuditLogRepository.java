package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.AuditLog;
import com.enterprise.workflow.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaAuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByDocumentOrderByCreatedAtDesc(Document document);
    List<AuditLog> findTop15ByOrderByCreatedAtDesc();
}
