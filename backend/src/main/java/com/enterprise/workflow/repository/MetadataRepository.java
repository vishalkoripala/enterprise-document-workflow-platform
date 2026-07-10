package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Metadata;
import com.enterprise.workflow.model.Document;
import java.util.List;

public interface MetadataRepository {
    List<Metadata> findByDocument(Document document);
    List<Metadata> saveAll(List<Metadata> metadataList);
}
