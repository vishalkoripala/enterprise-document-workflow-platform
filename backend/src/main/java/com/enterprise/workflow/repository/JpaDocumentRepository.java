package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaDocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByUploadedBy(User user);
    List<Document> findByAssignedReviewer(User reviewer);
    List<Document> findByStatus(DocumentStatus status);
}
