package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Metadata;
import com.enterprise.workflow.model.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"local", "default"})
public class LocalMetadataRepositoryImpl implements MetadataRepository {

    private final JpaMetadataRepository jpaMetadataRepository;

    public LocalMetadataRepositoryImpl(JpaMetadataRepository jpaMetadataRepository) {
        this.jpaMetadataRepository = jpaMetadataRepository;
    }

    @Override
    public List<Metadata> findByDocument(Document document) {
        return jpaMetadataRepository.findByDocument(document);
    }

    @Override
    public List<Metadata> saveAll(List<Metadata> metadataList) {
        return jpaMetadataRepository.saveAll(metadataList);
    }
}
