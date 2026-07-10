package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.DocumentStatus;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository {
    List<Document> findByUploadedBy(User user);
    List<Document> findByAssignedReviewer(User reviewer);
    List<Document> findByStatus(DocumentStatus status);
    List<Document> findAll();
    Optional<Document> findById(Long id);
    Document save(Document document);
}
