package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.DocumentStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile({"local", "default"})
public class LocalDocumentRepositoryImpl implements DocumentRepository {

    private final JpaDocumentRepository jpaDocumentRepository;

    public LocalDocumentRepositoryImpl(JpaDocumentRepository jpaDocumentRepository) {
        this.jpaDocumentRepository = jpaDocumentRepository;
    }

    @Override
    public List<Document> findByUploadedBy(User user) {
        return jpaDocumentRepository.findByUploadedBy(user);
    }

    @Override
    public List<Document> findByAssignedReviewer(User reviewer) {
        return jpaDocumentRepository.findByAssignedReviewer(reviewer);
    }

    @Override
    public List<Document> findByStatus(DocumentStatus status) {
        return jpaDocumentRepository.findByStatus(status);
    }

    @Override
    public List<Document> findAll() {
        return jpaDocumentRepository.findAll();
    }

    @Override
    public Optional<Document> findById(Long id) {
        return jpaDocumentRepository.findById(id);
    }

    @Override
    public Document save(Document document) {
        return jpaDocumentRepository.save(document);
    }
}
