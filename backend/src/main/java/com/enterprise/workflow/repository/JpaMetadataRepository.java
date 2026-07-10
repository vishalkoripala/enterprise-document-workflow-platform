package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Metadata;
import com.enterprise.workflow.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaMetadataRepository extends JpaRepository<Metadata, Long> {
    List<Metadata> findByDocument(Document document);
}
