package com.enterprise.workflow.model;

import jakarta.persistence.*;

@Entity
@Table(name = "document_metadata")
public class Metadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(name = "meta_key", nullable = false)
    private String metaKey;

    @Column(name = "meta_value", nullable = false, length = 1000)
    private String metaValue;

    public Metadata() {}

    public Metadata(Document document, String metaKey, String metaValue) {
        this.document = document;
        this.metaKey = metaKey;
        this.metaValue = metaValue;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public String getMetaKey() {
        return metaKey;
    }

    public void setMetaKey(String metaKey) {
        this.metaKey = metaKey;
    }

    public String getMetaValue() {
        return metaValue;
    }

    public void setMetaValue(String metaValue) {
        this.metaValue = metaValue;
    }
}
